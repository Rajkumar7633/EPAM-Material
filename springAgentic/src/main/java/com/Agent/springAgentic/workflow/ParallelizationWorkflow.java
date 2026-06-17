package com.Agent.springAgentic.workflow;

import com.Agent.springAgentic.client.OpsClient;
import com.Agent.springAgentic.prompts.OpsClientPrompts;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
public class ParallelizationWorkflow {
        private final OpsClient opsClient;

        public ParallelizationWorkflow(OpsClient opsClient) {
                this.opsClient = opsClient;
        }

        public List<String> opsDeployments(
                        String image,
                        List<String> environments,
                        int maxWorkers) {

                ExecutorService executor = Executors.newFixedThreadPool(maxWorkers);
                try {
                        List<CompletableFuture<String>> tasks = environments.stream()
                                        .map(env -> CompletableFuture.supplyAsync(() -> {
                                                String request = OpsClientPrompts.NON_PROD_DEPLOYMENT_PROMPT +
                                                                "\nImage: " + image +
                                                                "\nEnvironment: " + env;

                                                return opsClient.call(request);
                                        }, executor))
                                        .toList();

                        return tasks.stream()
                                        .map(CompletableFuture::join)
                                        .toList();
                } finally {
                        executor.shutdown();
                }

        }

}
