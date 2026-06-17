package com.epam.edp.demo.testsupport;

import org.springframework.test.web.servlet.setup.DefaultMockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.web.servlet.setup.StandaloneMockMvcBuilder;

/**
 * Builds MockMvc instances that automatically document API calls in Allure reports.
 */
public final class MockMvcTestSupport {

    private static final AllureRequestCaptureFilter REQUEST_CAPTURE_FILTER = new AllureRequestCaptureFilter();

    private MockMvcTestSupport() {
    }

    public static StandaloneMockMvcBuilder standaloneSetup(Object... controllers) {
        return MockMvcBuilders.standaloneSetup(controllers)
                .addFilter(REQUEST_CAPTURE_FILTER)
                .alwaysDo(AllureApiResultHandler.document());
    }

    public static DefaultMockMvcBuilder webAppContextSetup(Object context) {
        return MockMvcBuilders.webAppContextSetup((org.springframework.web.context.WebApplicationContext) context)
                .addFilter(REQUEST_CAPTURE_FILTER)
                .alwaysDo(AllureApiResultHandler.document());
    }
}
