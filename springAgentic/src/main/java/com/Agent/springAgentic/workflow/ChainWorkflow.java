package com.Agent.springAgentic.workflow;

import com.Agent.springAgentic.client.OpsClient;
import com.Agent.springAgentic.client.OpsRouterClient;
import com.Agent.springAgentic.prompts.OpsClientPrompts;
import org.springframework.stereotype.Component;

@Component
public class ChainWorkflow {

    private final OpsClient opsClient;

    public ChainWorkflow(OpsClient opsClient) {
        this.opsClient = opsClient;
    }

    public String opsPipeline(String input) {
        String response = input;

        for (String step : OpsClientPrompts.DEV_PIPLINE_STEPS) {
            String request = step + "\nInput: " + response;

            response = opsClient.call(request);

            if (response.startsWith("ERROR")) {
                break;
            }
        }
        return response;
    }
}
