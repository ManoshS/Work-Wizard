package com.workWizard.backend.ai;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.workWizard.backend.domain.User;
import io.modelcontextprotocol.server.McpServerFeatures.SyncToolSpecification;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.Tool;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

// Advertises the same AgentTool set over the spec-compliant MCP server. The tool list is built
// once at startup (all tools), but every call resolves the acting User from AgentContext (set by
// JwtAuthFilter from the request JWT) and enforces allowedFor + the service RBAC — so a DEVELOPER
// token invoking an ADMIN-only tool is rejected. This sidesteps the known Spring AI MCP
// security-context propagation gap (the ThreadLocal is populated on the servlet request thread).
@Configuration
public class McpToolConfig {

    // Spring Boot 4 defaults to Jackson 3 (tools.jackson), so no classic Jackson-2 ObjectMapper
    // bean exists. The agent/MCP code uses Jackson 2 (JsonNode tool args); provide one here.
    // JavaTimeModule so DTO Instant fields (e.g. dateCreated) serialize as ISO strings.
    @Bean
    public ObjectMapper agentObjectMapper() {
        return new ObjectMapper().registerModule(new JavaTimeModule());
    }

    @Bean
    public List<SyncToolSpecification> dtsMcpTools(ToolRegistry registry, ObjectMapper om) {
        return registry.all().stream().map(t -> toSpec(t, om)).toList();
    }

    private SyncToolSpecification toSpec(AgentTool t, ObjectMapper om) {
        Map<String, Object> schema = om.convertValue(t.parametersSchema(),
                new TypeReference<Map<String, Object>>() {});
        Tool tool = Tool.builder()
                .name(t.name())
                .description(t.description())
                .inputSchema(schema)
                .build();

        return SyncToolSpecification.builder()
                .tool(tool)
                .callHandler((exchange, request) -> {
                    User caller = AgentContext.user();
                    if (caller == null)
                        return err("not authenticated");
                    if (!t.allowedFor(caller))
                        return err("tool '" + t.name() + "' is not available to your role");
                    try {
                        JsonNode args = om.valueToTree(
                                request.arguments() == null ? Map.of() : request.arguments());
                        Object out = t.handler().apply(caller, args);
                        return CallToolResult.builder()
                                .addTextContent(om.writeValueAsString(out))
                                .isError(false)
                                .build();
                    } catch (Exception e) {
                        String msg = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
                        return err(msg);
                    }
                })
                .build();
    }

    private CallToolResult err(String msg) {
        return CallToolResult.builder().addTextContent(msg).isError(true).build();
    }
}
