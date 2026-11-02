package com.workWizard.backend.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.workWizard.backend.ai.dto.AgentDtos.ChatResponse;
import com.workWizard.backend.ai.dto.AgentDtos.Message;
import com.workWizard.backend.ai.dto.AgentDtos.ToolCall;
import com.workWizard.backend.domain.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

// Runs the Gemini tool-call loop as the acting User. The model proposes tool calls; we execute
// them against the existing services (RBAC + lifecycle enforced there), feed results back, and
// repeat until the model answers in plain text. Tool errors are returned to the model, not
// thrown, so it can explain "that transition isn't allowed" instead of 500ing.
@Service
public class AgentService {
    private static final int MAX_ITERATIONS = 8; // ponytail: fixed ceiling, raise if real tasks need more

    private final GeminiClient gemini;
    private final ToolRegistry registry;
    private final ObjectMapper om;

    public AgentService(GeminiClient gemini, ToolRegistry registry, ObjectMapper om) {
        this.gemini = gemini;
        this.registry = registry;
        this.om = om;
    }

    public ChatResponse chat(User caller, List<Message> history) {
        List<AgentTool> tools = registry.toolsFor(caller);
        ArrayNode toolSpecs = gemini.toolSpecs(tools);

        ArrayNode messages = om.createArrayNode();
        messages.add(msg("system", systemPrompt(caller)));
        for (Message m : history) messages.add(msg(m.role(), m.content()));

        List<ToolCall> actions = new ArrayList<>();

        for (int i = 0; i < MAX_ITERATIONS; i++) {
            JsonNode assistant = gemini.chat(messages, toolSpecs);
            messages.add(assistant); // echo assistant turn (may carry tool_calls)

            JsonNode toolCalls = assistant.get("tool_calls");
            if (toolCalls == null || !toolCalls.isArray() || toolCalls.isEmpty()) {
                JsonNode content = assistant.get("content");
                return new ChatResponse(content == null || content.isNull() ? "" : content.asText(), actions);
            }

            for (JsonNode call : toolCalls) {
                String id = text(call, "id");
                JsonNode fn = call.get("function");
                String name = text(fn, "name");
                JsonNode args = parseArgs(fn);
                String result = execute(caller, name, args, actions);
                messages.add(toolResult(id, name, result));
            }
        }
        return new ChatResponse(
                "I stopped after " + MAX_ITERATIONS + " steps without finishing. "
                        + "Please narrow the request or try again.", actions);
    }

    private String execute(User caller, String name, JsonNode args, List<ToolCall> actions) {
        // Convert to a plain Map so it serializes cleanly via the Jackson-3 web mapper
        // (a raw Jackson-2 JsonNode gets bean-introspected into garbage).
        Object argsOut = om.convertValue(args, java.util.Map.class);
        AgentTool tool = registry.get(name);
        if (tool == null || !tool.allowedFor(caller)) {
            actions.add(new ToolCall(name, argsOut, false, "unknown or not permitted"));
            return "{\"error\":\"tool '" + name + "' is not available to you\"}";
        }
        try {
            Object out = tool.handler().apply(caller, args);
            actions.add(new ToolCall(name, argsOut, true, null));
            return om.writeValueAsString(out);
        } catch (Exception e) {
            // Surface the real cause to the model so it can explain / adjust.
            String msg = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            actions.add(new ToolCall(name, argsOut, false, msg));
            return "{\"error\":" + quote(msg) + "}";
        }
    }

    private JsonNode parseArgs(JsonNode fn) {
        try {
            JsonNode a = fn == null ? null : fn.get("arguments");
            if (a == null || a.isNull()) return om.createObjectNode();
            // OpenAI sends arguments as a JSON string.
            return a.isTextual() ? om.readTree(a.asText().isBlank() ? "{}" : a.asText()) : a;
        } catch (Exception e) {
            return om.createObjectNode();
        }
    }

    private ObjectNode msg(String role, String content) {
        ObjectNode n = om.createObjectNode();
        n.put("role", role);
        n.put("content", content == null ? "" : content);
        return n;
    }

    private ObjectNode toolResult(String callId, String name, String content) {
        ObjectNode n = om.createObjectNode();
        n.put("role", "tool");
        if (callId != null) n.put("tool_call_id", callId);
        n.put("name", name);
        n.put("content", content);
        return n;
    }

    private static String text(JsonNode n, String k) {
        JsonNode v = n == null ? null : n.get(k);
        return v == null || v.isNull() ? null : v.asText();
    }

    private String quote(String s) {
        try { return om.writeValueAsString(s); } catch (Exception e) { return "\"error\""; }
    }

    private String systemPrompt(User caller) {
        return """
            You are the DTS (Defect Tracking System) assistant. You act on behalf of %s, whose role is %s.
            You perform actions by calling the provided tools. You can only do what this user's role and
            component access permit — the server enforces this, so never claim to have done something a tool
            refused. If a tool returns an {"error": ...}, read it and explain plainly or try a valid alternative.

            Defect lifecycle (status transitions are server-enforced; only these are allowed):
              NEW -> ASSIGNED -> OPEN -> FIXED -> VERIFIED -> CLOSED
              FIXED -> OPEN (reopen), VERIFIED -> OPEN (reopen), CLOSED -> OPEN (reopen)
            Assigning a NEW defect auto-advances it to ASSIGNED. An assignee must have access to the defect's
            component. To reach a far status you must step through each transition in order.

            Enum values — Priority: LOW, MEDIUM, HIGH, CRITICAL. DefectStatus: NEW, ASSIGNED, OPEN, FIXED,
            VERIFIED, CLOSED. ComponentStatus: ACTIVE, CLOSED. AccessLevel: READ, WRITE. Role: ADMIN,
            COMPONENT_ADMIN, DEVELOPER.

            Prefer looking things up (list_/get_) before acting when the user refers to items by name or number.
            Defects are referenced as DEF-#### but tools take the numeric id; resolve via list_defects if needed.
            Be concise. Confirm what you did, including any new defect number.
            """.formatted(caller.getUsername(), caller.getRole());
    }
}
