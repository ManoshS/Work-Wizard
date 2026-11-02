package com.workWizard.backend.web;

import com.workWizard.backend.ai.AgentService;
import com.workWizard.backend.ai.dto.AgentDtos.ChatRequest;
import com.workWizard.backend.ai.dto.AgentDtos.ChatResponse;
import com.workWizard.backend.security.CurrentUser;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agent")
public class AgentController {
    private final AgentService agent;
    private final CurrentUser currentUser;

    public AgentController(AgentService agent, CurrentUser currentUser) {
        this.agent = agent;
        this.currentUser = currentUser;
    }

    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest req) {
        return agent.chat(currentUser.get(),
                req.messages() == null ? List.of() : req.messages());
    }
}
