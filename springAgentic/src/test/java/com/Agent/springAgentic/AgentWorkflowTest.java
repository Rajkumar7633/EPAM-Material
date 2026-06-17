package com.Agent.springAgentic;

import com.Agent.springAgentic.controller.AgentController;
import com.Agent.springAgentic.workflow.ChainWorkflow;
import com.Agent.springAgentic.workflow.ParallelizationWorkflow;
import com.Agent.springAgentic.workflow.RoutingWorkflow;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.ai.openai.api-key=test-key"
})
class AgentWorkflowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AgentController agentController;

    @Autowired
    private RoutingWorkflow routingWorkflow;

    @Autowired
    private ChainWorkflow chainWorkflow;

    @Autowired
    private ParallelizationWorkflow parallelizationWorkflow;

    @Test
    void contextLoads() {
        // Test that all beans are properly configured
        assert agentController != null;
        assert routingWorkflow != null;
        assert chainWorkflow != null;
        assert parallelizationWorkflow != null;
    }

    @Test
    void testAgentEndpointExists() throws Exception {
        mockMvc.perform(post("/agent")
                .contentType(MediaType.TEXT_PLAIN)
                .content("test input"))
                .andExpect(status().isOk());
    }

    @Test
    void testPipelineRequest() throws Exception {
        String pipelineRequest = "Build and deploy pipeline for my application";

        mockMvc.perform(post("/agent")
                .contentType(MediaType.TEXT_PLAIN)
                .content(pipelineRequest))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN));
    }

    @Test
    void testDeploymentRequest() throws Exception {
        String deploymentRequest = "Deploy application to multiple environments";

        mockMvc.perform(post("/agent")
                .contentType(MediaType.TEXT_PLAIN)
                .content(deploymentRequest))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN));
    }
}
