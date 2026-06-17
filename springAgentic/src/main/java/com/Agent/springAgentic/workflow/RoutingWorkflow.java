package com.Agent.springAgentic.workflow;

import com.Agent.springAgentic.client.OpsRouterClient;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RoutingWorkflow {

    private final OpsRouterClient routerClient;
    private final ChainWorkflow chainWorkflow;
    private final ParallelizationWorkflow parallelWorkflow;

    public RoutingWorkflow(
            OpsRouterClient routerClient,
            ChainWorkflow chainWorkflow,
            ParallelizationWorkflow parallelWorkflow) {

        this.routerClient = routerClient;
        this.chainWorkflow = chainWorkflow;
        this.parallelWorkflow = parallelWorkflow;
    }

    public String route(String input) {

        String decision = routerClient.call("Classify request: " + input);

        if (decision.contains("pipeline")) {
            return chainWorkflow.opsPipeline(input);
        }

        return parallelWorkflow.opsDeployments(
                "app:latest",
                List.of("dev", "test"),
                2).toString();
    }
}
