package com.workWizard.backend.ai.dto;

import java.util.List;

public class AgentDtos {
    public record Message(String role, String content) {}
    public record ChatRequest(List<Message> messages) {}

    // One tool the agent actually ran, surfaced so the UI can show what was done.
    // args is a plain Map (not a Jackson JsonNode) so it serializes cleanly via the web mapper.
    public record ToolCall(String name, Object args, boolean ok, String error) {}

    public record ChatResponse(String reply, List<ToolCall> actions) {}
}
