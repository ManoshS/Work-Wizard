package com.workWizard.backend.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.workWizard.backend.domain.*;
import com.workWizard.backend.dto.ComponentDtos.ComponentResponse;
import com.workWizard.backend.dto.ComponentDtos.CreateComponentRequest;
import com.workWizard.backend.dto.DefectDtos.CreateDefectRequest;
import com.workWizard.backend.dto.DefectDtos.DefectResponse;
import com.workWizard.backend.dto.DefectDtos.HistoryResponse;
import com.workWizard.backend.dto.DefectDtos.UpdateDefectRequest;
import com.workWizard.backend.dto.UserDtos.CreateUserRequest;
import com.workWizard.backend.dto.UserDtos.UpdateUserRequest;
import com.workWizard.backend.dto.UserDtos.UserResponse;
import com.workWizard.backend.service.*;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.BiFunction;

// Builds the agent tool set from the existing services. Each handler calls a service with the
// acting User, so component RBAC + the defect lifecycle state machine are enforced for free.
// toolsFor(user) hides tools the caller's role can't use (the services' @PreAuthorize / access
// checks remain the real backstop).
@Component
public class ToolRegistry {
    private static final Set<Role> ALL = Set.of(Role.values());
    private static final Set<Role> ADMIN = Set.of(Role.ADMIN);
    private static final Set<Role> COMP_ADMIN = Set.of(Role.ADMIN, Role.COMPONENT_ADMIN);

    private final DefectService defects;
    private final ComponentService components;
    private final UserService users;
    private final ReportService reports;
    private final ObjectMapper om;
    private final Map<String, AgentTool> tools = new LinkedHashMap<>();

    public ToolRegistry(DefectService defects, ComponentService components, UserService users,
                        ReportService reports, ObjectMapper om) {
        this.defects = defects;
        this.components = components;
        this.users = users;
        this.reports = reports;
        this.om = om;
        build();
    }

    public Collection<AgentTool> all() { return tools.values(); }

    public List<AgentTool> toolsFor(User u) {
        return tools.values().stream().filter(t -> t.allowedFor(u)).toList();
    }

    public AgentTool get(String name) { return tools.get(name); }

    private void build() {
        // --- Defects (all roles; component access enforced per-call by the services) ---
        tool("list_defects", "List/search defects visible to you. All filters optional.", ALL,
                schema(s -> {
                    s.set("number", str("defect number substring, e.g. DEF-1001"));
                    s.set("status", enumProp(DefectStatus.values()));
                    s.set("priority", enumProp(Priority.values()));
                    s.set("assigneeId", intProp("assignee user id"));
                    s.set("componentId", intProp("component id"));
                }),
                (u, a) -> defects.search(u, text(a, "number"), asEnum(a, "status", DefectStatus.class),
                        asEnum(a, "priority", Priority.class), asLong(a, "assigneeId"), asLong(a, "componentId"))
                        .stream().map(DefectResponse::of).toList());

        tool("get_defect", "Get one defect by its numeric id.", ALL,
                schema(s -> s.set("id", reqInt("defect id")), "id"),
                (u, a) -> DefectResponse.of(defects.get(u, reqLong(a, "id"))));

        tool("my_defects", "List defects assigned to you.", ALL, schema(s -> {}),
                (u, a) -> defects.assignedTo(u).stream().map(DefectResponse::of).toList());

        tool("create_defect", "Create a defect on a component (starts in NEW).", ALL,
                schema(s -> {
                    s.set("componentId", reqInt("component id"));
                    s.set("title", reqStr("short title"));
                    s.set("description", str("optional details"));
                    s.set("priority", enumProp(Priority.values()));
                }, "componentId", "title"),
                (u, a) -> DefectResponse.of(defects.create(u, new CreateDefectRequest(
                        reqLong(a, "componentId"), reqText(a, "title"), text(a, "description"),
                        asEnum(a, "priority", Priority.class)))));

        tool("update_defect", "Update a defect's title, description, and/or priority.", ALL,
                schema(s -> {
                    s.set("id", reqInt("defect id"));
                    s.set("title", str("new title"));
                    s.set("description", str("new description"));
                    s.set("priority", enumProp(Priority.values()));
                }, "id"),
                (u, a) -> DefectResponse.of(defects.update(u, reqLong(a, "id"), new UpdateDefectRequest(
                        text(a, "title"), text(a, "description"), asEnum(a, "priority", Priority.class)))));

        tool("change_defect_status", "Move a defect to a new status. Only transitions allowed by the "
                        + "lifecycle succeed: NEW->ASSIGNED->OPEN->FIXED->VERIFIED->CLOSED; FIXED/VERIFIED/CLOSED "
                        + "can reopen to OPEN.", ALL,
                schema(s -> {
                    s.set("id", reqInt("defect id"));
                    s.set("status", reqEnum(DefectStatus.values(), "target status"));
                }, "id", "status"),
                (u, a) -> DefectResponse.of(defects.changeStatus(u, reqLong(a, "id"),
                        reqEnumVal(a, "status", DefectStatus.class))));

        tool("assign_defect", "Assign a defect to a user (who must have access to its component). "
                        + "Assigning a NEW defect auto-advances it to ASSIGNED.", ALL,
                schema(s -> {
                    s.set("id", reqInt("defect id"));
                    s.set("assigneeId", reqInt("user id to assign"));
                }, "id", "assigneeId"),
                (u, a) -> DefectResponse.of(defects.assign(u, reqLong(a, "id"), reqLong(a, "assigneeId"))));

        tool("get_defect_history", "Get the change history (audit trail) of a defect.", ALL,
                schema(s -> s.set("id", reqInt("defect id")), "id"),
                (u, a) -> defects.history(u, reqLong(a, "id")).stream().map(HistoryResponse::of).toList());

        // --- Components: reads all roles; writes ADMIN + COMPONENT_ADMIN ---
        tool("list_components", "List/search components visible to you.", ALL,
                schema(s -> {
                    s.set("q", str("name/description search"));
                    s.set("status", enumProp(ComponentStatus.values()));
                }),
                (u, a) -> components.search(u, text(a, "q"), asEnum(a, "status", ComponentStatus.class))
                        .stream().map(ComponentResponse::of).toList());

        tool("get_component", "Get one component by id.", ALL,
                schema(s -> s.set("id", reqInt("component id")), "id"),
                (u, a) -> ComponentResponse.of(components.get(u, reqLong(a, "id"))));

        tool("create_component", "Create a new component (you become its owner).", COMP_ADMIN,
                schema(s -> {
                    s.set("name", reqStr("component name"));
                    s.set("description", str("optional description"));
                }, "name"),
                (u, a) -> ComponentResponse.of(components.create(
                        new CreateComponentRequest(reqText(a, "name"), text(a, "description")), u)));

        tool("change_component_status", "Set a component ACTIVE or CLOSED.", COMP_ADMIN,
                schema(s -> {
                    s.set("id", reqInt("component id"));
                    s.set("status", reqEnum(ComponentStatus.values(), "ACTIVE or CLOSED"));
                }, "id", "status"),
                (u, a) -> ComponentResponse.of(components.changeStatus(u, reqLong(a, "id"),
                        reqEnumVal(a, "status", ComponentStatus.class))));

        tool("grant_component_access", "Grant a user READ or WRITE access to a component.", COMP_ADMIN,
                schema(s -> {
                    s.set("componentId", reqInt("component id"));
                    s.set("userId", reqInt("user id"));
                    s.set("accessLevel", enumProp(AccessLevel.values()));
                }, "componentId", "userId"),
                (u, a) -> {
                    components.grantAccess(u, reqLong(a, "componentId"), reqLong(a, "userId"),
                            asEnum(a, "accessLevel", AccessLevel.class));
                    return Map.of("ok", true);
                });

        tool("revoke_component_access", "Revoke a user's access to a component.", COMP_ADMIN,
                schema(s -> {
                    s.set("componentId", reqInt("component id"));
                    s.set("userId", reqInt("user id"));
                }, "componentId", "userId"),
                (u, a) -> {
                    components.revokeAccess(u, reqLong(a, "componentId"), reqLong(a, "userId"));
                    return Map.of("ok", true);
                });

        // --- Users (ADMIN only). Hidden from non-admins; @PreAuthorize is the backstop. ---
        tool("list_users", "List/search users.", ADMIN,
                schema(s -> {
                    s.set("q", str("username/email search"));
                    s.set("role", enumProp(Role.values()));
                }),
                (u, a) -> users.search(text(a, "q"), asEnum(a, "role", Role.class))
                        .stream().map(UserResponse::of).toList());

        tool("get_user", "Get one user by id.", ADMIN,
                schema(s -> s.set("id", reqInt("user id")), "id"),
                (u, a) -> UserResponse.of(users.get(reqLong(a, "id"))));

        tool("create_user", "Create a new user account.", ADMIN,
                schema(s -> {
                    s.set("username", reqStr("username"));
                    s.set("email", reqStr("email"));
                    s.set("password", reqStr("initial password"));
                    s.set("role", reqEnum(Role.values(), "role"));
                }, "username", "email", "password", "role"),
                (u, a) -> UserResponse.of(users.create(new CreateUserRequest(
                        reqText(a, "username"), reqText(a, "email"), reqText(a, "password"),
                        reqEnumVal(a, "role", Role.class)))));

        tool("update_user", "Update a user's role and/or active flag.", ADMIN,
                schema(s -> {
                    s.set("id", reqInt("user id"));
                    s.set("role", enumProp(Role.values()));
                    s.set("active", boolProp("active flag"));
                }, "id"),
                (u, a) -> UserResponse.of(users.update(reqLong(a, "id"),
                        new UpdateUserRequest(asEnum(a, "role", Role.class), asBool(a, "active")))));

        tool("deactivate_user", "Deactivate (soft-delete) a user.", ADMIN,
                schema(s -> s.set("id", reqInt("user id")), "id"),
                (u, a) -> {
                    users.deactivate(reqLong(a, "id"));
                    return Map.of("ok", true);
                });

        // --- Reports (all roles; scoped to the caller's accessible defects) ---
        tool("defect_report", "Count defects grouped by status, priority, or component.", ALL,
                schema(s -> {
                    s.set("groupBy", reqEnum(new String[]{"status", "priority", "component"}, "grouping"));
                    s.set("componentId", intProp("optional: limit to one component"));
                }, "groupBy"),
                (u, a) -> reports.defectReport(u, reqText(a, "groupBy"), asLong(a, "componentId")));
    }

    // ---- registration ----
    private void tool(String name, String desc, Set<Role> roles, ObjectNode params,
                      BiFunction<User, JsonNode, Object> handler) {
        tools.put(name, new AgentTool(name, desc, params, roles, handler));
    }

    // ---- JSON Schema builders ----
    private ObjectNode schema(java.util.function.Consumer<ObjectNode> props, String... required) {
        ObjectNode root = om.createObjectNode();
        root.put("type", "object");
        ObjectNode p = root.putObject("properties");
        props.accept(p);
        if (required.length > 0) {
            ArrayNode req = root.putArray("required");
            for (String r : required) req.add(r);
        }
        return root;
    }

    private ObjectNode str(String desc) { return typed("string", desc); }
    private ObjectNode reqStr(String desc) { return typed("string", desc); }
    private ObjectNode intProp(String desc) { return typed("integer", desc); }
    private ObjectNode reqInt(String desc) { return typed("integer", desc); }
    private ObjectNode boolProp(String desc) { return typed("boolean", desc); }

    private ObjectNode typed(String type, String desc) {
        ObjectNode n = om.createObjectNode();
        n.put("type", type);
        n.put("description", desc);
        return n;
    }

    private ObjectNode enumProp(Enum<?>[] values) {
        ObjectNode n = om.createObjectNode();
        n.put("type", "string");
        ArrayNode e = n.putArray("enum");
        for (Enum<?> v : values) e.add(v.name());
        return n;
    }

    private ObjectNode reqEnum(Enum<?>[] values, String desc) {
        ObjectNode n = enumProp(values);
        n.put("description", desc);
        return n;
    }

    private ObjectNode reqEnum(String[] values, String desc) {
        ObjectNode n = om.createObjectNode();
        n.put("type", "string");
        n.put("description", desc);
        ArrayNode e = n.putArray("enum");
        for (String v : values) e.add(v);
        return n;
    }

    // ---- arg extraction ----
    static String text(JsonNode a, String k) {
        JsonNode v = a.get(k);
        return v == null || v.isNull() ? null : v.asText();
    }

    static String reqText(JsonNode a, String k) {
        String v = text(a, k);
        if (v == null || v.isBlank()) throw new IllegalArgumentException("missing required argument: " + k);
        return v;
    }

    static Long asLong(JsonNode a, String k) {
        JsonNode v = a.get(k);
        return v == null || v.isNull() ? null : v.asLong();
    }

    static Long reqLong(JsonNode a, String k) {
        Long v = asLong(a, k);
        if (v == null) throw new IllegalArgumentException("missing required argument: " + k);
        return v;
    }

    static Boolean asBool(JsonNode a, String k) {
        JsonNode v = a.get(k);
        return v == null || v.isNull() ? null : v.asBoolean();
    }

    static <E extends Enum<E>> E asEnum(JsonNode a, String k, Class<E> type) {
        String v = text(a, k);
        return v == null || v.isBlank() ? null : Enum.valueOf(type, v);
    }

    static <E extends Enum<E>> E reqEnumVal(JsonNode a, String k, Class<E> type) {
        E v = asEnum(a, k, type);
        if (v == null) throw new IllegalArgumentException("missing required argument: " + k);
        return v;
    }
}
