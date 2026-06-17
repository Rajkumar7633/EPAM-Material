package com.epam.edp.demo.testsupport;

import io.qameta.allure.Allure;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Part;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockPart;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultHandler;
import org.springframework.util.StringUtils;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Locale;
import java.util.Properties;

/**
 * Captures MockMvc HTTP request/response and attaches them to the Allure report
 * so managers can see API URL, method, request body, headers, and response body.
 */
public final class AllureApiResultHandler implements ResultHandler {

    private static final String BASE_URL = resolveBaseUrl();

    private AllureApiResultHandler() {
    }

    public static AllureApiResultHandler document() {
        return new AllureApiResultHandler();
    }

    @Override
    public void handle(MvcResult result) throws Exception {
        HttpServletRequest request = result.getRequest();
        MockHttpServletResponse response = result.getResponse();

        String method = request.getMethod();
        String path = request.getRequestURI();
        String query = resolveQuery(request);
        String fullUrl = buildFullUrl(path, query);
        String headers = resolveHeaders(request);
        String requestBody = resolveRequestBody(request);
        String principal = AllureRequestCaptureFilter.principalLine(request);
        String responseBody = response.getContentAsString(StandardCharsets.UTF_8);
        String contentType = response.getContentType() != null
                ? response.getContentType()
                : MediaType.APPLICATION_JSON_VALUE;
        String requestContentType = resolveRequestContentType(request);

        Allure.step("3. API Call — " + method + " " + path, () -> {
            Allure.parameter("HTTP Method", method);
            Allure.parameter("API URL", fullUrl);
            Allure.parameter("Path", path);
            Allure.parameter("Query String", AllureRequestCaptureFilter.displayOrNone(query));
            Allure.parameter("Request Content-Type", AllureRequestCaptureFilter.displayOrNone(requestContentType));
            Allure.parameter("Request Headers", AllureRequestCaptureFilter.displayOrNone(headers));
            Allure.parameter("Request Body", AllureRequestCaptureFilter.displayOrNone(requestBody));
            if (StringUtils.hasText(principal)) {
                Allure.parameter("Authentication", principal);
            }
            Allure.parameter("Status Code", String.valueOf(response.getStatus()));
            Allure.parameter("Response Content-Type", contentType);

            String summary = buildRequestSummary(
                    method, fullUrl, path, query, requestContentType, headers, principal, requestBody);
            Allure.addAttachment("API Request Summary", "text/plain", summary, ".txt");
            Allure.addAttachment("Request Headers", "text/plain",
                    AllureRequestCaptureFilter.displayOrNone(headers), ".txt");
            Allure.addAttachment("Request Body",
                    isJson(requestContentType) ? "application/json" : "text/plain",
                    prettifyBody(requestBody, requestContentType),
                    isJson(requestContentType) ? ".json" : ".txt");

            attachMultipartIfPresent(request);

            Allure.addAttachment(
                    "API Response",
                    isJson(contentType) ? "application/json" : "text/plain",
                    prettifyBody(responseBody, contentType),
                    isJson(contentType) ? ".json" : ".txt");
        });
    }

    static String resolveBaseUrl() {
        String configured = System.getProperty("allure.api.base-url");
        if (!StringUtils.hasText(configured)) {
            configured = System.getenv("ALLURE_API_BASE_URL");
        }
        if (!StringUtils.hasText(configured)) {
            configured = loadFromAllureProperties();
        }
        if (!StringUtils.hasText(configured)) {
            configured = "https://api-handler-run23-team6-sb-prod.development.krci-dev.cloudmentor.academy/api/v1";
        }
        return configured.endsWith("/") ? configured.substring(0, configured.length() - 1) : configured;
    }

    private static String loadFromAllureProperties() {
        try (InputStream input = AllureApiResultHandler.class.getClassLoader().getResourceAsStream("allure.properties")) {
            if (input == null) {
                return null;
            }
            Properties properties = new Properties();
            properties.load(input);
            return properties.getProperty("allure.api.base-url");
        } catch (Exception ignored) {
            return null;
        }
    }

    private static String buildFullUrl(String path, String query) {
        String normalizedPath = path.startsWith("/") ? path : "/" + path;
        String url = BASE_URL + normalizedPath;
        return StringUtils.hasText(query) ? url + "?" + query : url;
    }

    private static String buildRequestSummary(
            String method,
            String fullUrl,
            String path,
            String query,
            String requestContentType,
            String headers,
            String principal,
            String requestBody) {
        StringBuilder summary = new StringBuilder();
        summary.append("HTTP Method: ").append(method).append('\n');
        summary.append("Full URL: ").append(fullUrl).append('\n');
        summary.append("Path: ").append(path).append('\n');
        summary.append("Query String: ").append(AllureRequestCaptureFilter.displayOrNone(query)).append('\n');
        summary.append("Content-Type: ").append(AllureRequestCaptureFilter.displayOrNone(requestContentType)).append('\n');
        if (StringUtils.hasText(principal)) {
            summary.append(principal).append('\n');
        }
        summary.append("\n--- Headers ---\n");
        summary.append(AllureRequestCaptureFilter.displayOrNone(headers)).append('\n');
        summary.append("\n--- Request Body ---\n");
        summary.append(prettifyBody(requestBody, requestContentType));
        return summary.toString();
    }

    private static String resolveQuery(HttpServletRequest request) {
        String snapshot = AllureRequestCaptureFilter.attributeOrEmpty(request, AllureRequestCaptureFilter.ATTR_QUERY);
        if (StringUtils.hasText(snapshot)) {
            return snapshot;
        }
        return request.getQueryString() != null ? request.getQueryString() : "";
    }

    private static String resolveHeaders(HttpServletRequest request) {
        String snapshot = AllureRequestCaptureFilter.attributeOrEmpty(request, AllureRequestCaptureFilter.ATTR_HEADERS);
        if (StringUtils.hasText(snapshot)) {
            return snapshot;
        }
        return formatHeaders(request);
    }

    private static String resolveRequestContentType(HttpServletRequest request) {
        String header = request.getContentType();
        if (StringUtils.hasText(header)) {
            return header;
        }
        return request.getHeader("Content-Type");
    }

    private static String resolveRequestBody(HttpServletRequest request) {
        String snapshot = AllureRequestCaptureFilter.attributeOrEmpty(request, AllureRequestCaptureFilter.ATTR_BODY);
        if (StringUtils.hasText(snapshot)) {
            return snapshot;
        }

        if (request instanceof ContentCachingRequestWrapper wrapper) {
            byte[] cached = wrapper.getContentAsByteArray();
            if (cached.length > 0) {
                return new String(cached, StandardCharsets.UTF_8);
            }
        }

        if (request instanceof MockHttpServletRequest mock) {
            byte[] content = mock.getContentAsByteArray();
            if (content != null && content.length > 0) {
                return new String(content, StandardCharsets.UTF_8);
            }
        }

        return "";
    }

    private static String formatHeaders(HttpServletRequest request) {
        StringBuilder headers = new StringBuilder();
        java.util.Enumeration<String> names = request.getHeaderNames();
        while (names != null && names.hasMoreElements()) {
            String name = names.nextElement();
            headers.append(name).append(": ").append(request.getHeader(name)).append('\n');
        }
        return headers.toString().trim();
    }

    private static void attachMultipartIfPresent(HttpServletRequest request) {
        try {
            Collection<Part> parts = request.getParts();
            if (parts == null || parts.isEmpty()) {
                return;
            }
            Allure.addAttachment("Multipart Parts", "text/plain", formatMultipart(parts), ".txt");
        } catch (Exception ignored) {
            // Not a multipart request.
        }
    }

    private static String formatMultipart(Collection<Part> multipartParts) {
        StringBuilder parts = new StringBuilder();
        for (Part part : multipartParts) {
            parts.append("Part: ").append(part.getName());
            if (part instanceof MockPart mockPart) {
                parts.append(" (").append(mockPart.getSize()).append(" bytes)");
            }
            parts.append('\n');
        }
        return parts.toString().trim();
    }

    static String prettifyBody(String body, String contentType) {
        if (!StringUtils.hasText(body)) {
            return "(none)";
        }
        if (isJson(contentType)) {
            return body
                    .replace("{\"", "{\n  \"")
                    .replace(",\"", ",\n  \"")
                    .replace("}", "\n}");
        }
        return body;
    }

    private static boolean isJson(String contentType) {
        return contentType != null && contentType.toLowerCase(Locale.ROOT).contains("json");
    }
}
