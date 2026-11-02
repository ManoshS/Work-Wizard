package com.workWizard.backend.ai;

import com.workWizard.backend.domain.User;

// Holds the acting User for the current request thread. Populated by JwtAuthFilter and read by
// MCP tool callbacks, which don't reliably see Spring Security's thread-local (known Spring AI
// MCP security-context propagation gap). Cleared at the end of each request.
// ponytail: ThreadLocal, fine for the servlet (thread-per-request) MCP transport; revisit only
// if a reactive/async transport is introduced.
public final class AgentContext {
    private static final ThreadLocal<User> CURRENT = new ThreadLocal<>();

    private AgentContext() {}

    public static void set(User u) { CURRENT.set(u); }
    public static User user() { return CURRENT.get(); }
    public static void clear() { CURRENT.remove(); }
}
