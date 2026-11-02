package com.workWizard.backend.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

// Thin wrapper over Gemini's OpenAI-compatible chat/completions endpoint. Synchronous, no
// streaming. Sends {model, messages, tools, tool_choice:auto}; returns the assistant message
// node (content and/or tool_calls) for the agent loop to interpret.
// ponytail: direct HttpClient call — no Spring AI chat-model starter (google-genai starter has a
// known auth bug, #5250). Add streaming only if the chat UX needs it.
@Component
public class GeminiClient {
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10)).build();
    private final ObjectMapper om;
    private final String apiKey;
    private final String model;
    private final String baseUrl;

    public GeminiClient(ObjectMapper om,
                        @Value("${app.ai.gemini.api-key:}") String apiKey,
                        @Value("${app.ai.gemini.model:gemini-2.5-flash}") String model,
                        @Value("${app.ai.gemini.base-url:https://generativelanguage.googleapis.com/v1beta/openai}") String baseUrl) {
        this.om = om;
        this.apiKey = apiKey;
        this.model = model;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    public boolean configured() { return apiKey != null && !apiKey.isBlank(); }

    // messages: OpenAI-shaped array. tools: OpenAI function-tool array (may be empty).
    // Returns choices[0].message.
    public JsonNode chat(ArrayNode messages, ArrayNode tools) {
        if (!configured())
            throw new IllegalStateException("Gemini API key not configured (set GEMINI_API_KEY)");

        ObjectNode body = om.createObjectNode();
        body.put("model", model);
        body.set("messages", messages);
        if (tools != null && !tools.isEmpty()) {
            body.set("tools", tools);
            body.put("tool_choice", "auto");
        }

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/chat/completions"))
                    .timeout(Duration.ofSeconds(60))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(om.writeValueAsString(body)))
                    .build();
            HttpResponse<String> res = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() / 100 != 2)
                throw new IllegalStateException("Gemini error " + res.statusCode() + ": " + res.body());
            JsonNode root = om.readTree(res.body());
            JsonNode choices = root.get("choices");
            if (choices == null || !choices.isArray() || choices.isEmpty())
                throw new IllegalStateException("Gemini returned no choices: " + res.body());
            return choices.get(0).get("message");
        } catch (java.io.IOException | InterruptedException e) {
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            throw new IllegalStateException("Gemini request failed: " + e.getMessage(), e);
        }
    }

    // Build the OpenAI "tools" array from the role-filtered AgentTools.
    public ArrayNode toolSpecs(List<AgentTool> tools) {
        ArrayNode arr = om.createArrayNode();
        for (AgentTool t : tools) {
            ObjectNode fn = om.createObjectNode();
            fn.put("name", t.name());
            fn.put("description", t.description());
            fn.set("parameters", t.parametersSchema());
            ObjectNode wrap = om.createObjectNode();
            wrap.put("type", "function");
            wrap.set("function", fn);
            arr.add(wrap);
        }
        return arr;
    }
}
