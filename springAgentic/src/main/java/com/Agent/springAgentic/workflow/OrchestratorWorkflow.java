package com.Agent.springAgentic.workflow;

import com.Agent.springAgentic.client.OpsRouterClient;
import org.springframework.stereotype.Component;

@Component
public class OrchestratorWorkflow {

    private final OpsRouterClient orchestratorClient;
    private final ChainWorkflow worker;

    public OrchestratorWorkflow(
            OpsRouterClient orchestratorClient,
            ChainWorkflow worker) {

        this.orchestratorClient = orchestratorClient;
        this.worker = worker;
    }

    public String execute(String prUrl) {

        String responseContent = orchestratorClient
                .call("Analyze PR and list environments as comma-separated values: " + prUrl);

        String[] environments = responseContent.split(",");
        StringBuilder response = new StringBuilder();

        for (String env : environments) {
            String trimmedEnv = env.trim();
            if (!trimmedEnv.isEmpty()) {
                response.append(
                        worker.opsPipeline(prUrl + " on " + trimmedEnv)).append("\n");
            }
        }
        return response.toString();
    }
}
