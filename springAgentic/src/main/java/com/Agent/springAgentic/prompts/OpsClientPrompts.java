package com.Agent.springAgentic.prompts;

import java.util.List;

public class OpsClientPrompts {

    public static final List<String> DEV_PIPLINE_STEPS = List.of(
            "Checkout the code from repository",
            "Build and package the application",
            "Create Docker imgae",
            "Deploy Docker image to test environment",
            "Run integration tests and return result"
    );

    public static final String NON_PROD_DEPLOYMENT_PROMPT =
            "Validate rules and deploy image to environment";

    public  static final List<String> EXECUTE_TEST_ON_DEPLOYED_ENV_STEPS = List.of(
            "Deploy application",
            "Execute environment specific tests"
    );

    private OpsClientPrompts() {}
}
