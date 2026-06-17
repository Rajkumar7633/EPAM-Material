package com.epam.edp.demo.testsupport;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.Enumeration;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;

/**
 * Snapshots MockMvc request metadata before the dispatcher reads the body,
 * so Allure can always show headers, query params, and payload.
 */
final class AllureRequestCaptureFilter implements Filter {

    static final String ATTR_HEADERS = "allure.snapshot.headers";
    static final String ATTR_BODY = "allure.snapshot.body";
    static final String ATTR_QUERY = "allure.snapshot.query";
    static final String ATTR_PRINCIPAL = "allure.snapshot.principal";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletRequest effective = httpRequest;

        if (!(httpRequest instanceof ContentCachingRequestWrapper)) {
            effective = new ContentCachingRequestWrapper(httpRequest);
        }

        snapshot(effective);
        chain.doFilter(effective, response);
        snapshotBodyAfterChain(effective);
    }

    private static void snapshot(HttpServletRequest request) {
        request.setAttribute(ATTR_HEADERS, captureHeaders(request));
        request.setAttribute(ATTR_QUERY, captureQuery(request));
        request.setAttribute(ATTR_BODY, captureBody(request));

        Principal principal = request.getUserPrincipal();
        if (principal != null) {
            request.setAttribute(ATTR_PRINCIPAL, principal.getName());
        }
    }

    private static void snapshotBodyAfterChain(HttpServletRequest request) {
        String existing = (String) request.getAttribute(ATTR_BODY);
        if (existing != null && !existing.isBlank()) {
            return;
        }

        if (request instanceof ContentCachingRequestWrapper wrapper) {
            byte[] cached = wrapper.getContentAsByteArray();
            if (cached.length > 0) {
                request.setAttribute(ATTR_BODY, new String(cached, StandardCharsets.UTF_8));
            }
        }
    }

    private static String captureBody(HttpServletRequest request) {
        if (request instanceof MockHttpServletRequest mock) {
            byte[] content = mock.getContentAsByteArray();
            if (content != null && content.length > 0) {
                return new String(content, StandardCharsets.UTF_8);
            }
        }
        return "";
    }

    private static String captureQuery(HttpServletRequest request) {
        if (request.getQueryString() != null && !request.getQueryString().isBlank()) {
            return request.getQueryString();
        }
        Map<String, String[]> params = request.getParameterMap();
        if (params.isEmpty()) {
            return "";
        }
        StringJoiner joiner = new StringJoiner("&");
        params.forEach((name, values) -> {
            for (String value : values) {
                joiner.add(name + "=" + value);
            }
        });
        return joiner.toString();
    }

    private static String captureHeaders(HttpServletRequest request) {
        StringBuilder headers = new StringBuilder();
        Enumeration<String> names = request.getHeaderNames();
        while (names != null && names.hasMoreElements()) {
            String name = names.nextElement();
            headers.append(name)
                    .append(": ")
                    .append(request.getHeader(name))
                    .append('\n');
        }

        String contentType = request.getContentType();
        if (contentType != null
                && headers.indexOf("Content-Type:") < 0
                && headers.indexOf("content-type:") < 0) {
            headers.append("Content-Type: ").append(contentType).append('\n');
        }

        int contentLength = request.getContentLength();
        if (contentLength >= 0
                && headers.indexOf("Content-Length:") < 0
                && headers.indexOf("content-length:") < 0) {
            headers.append("Content-Length: ").append(contentLength).append('\n');
        }

        return headers.toString().trim();
    }

    static String principalLine(HttpServletRequest request) {
        Object principal = request.getAttribute(ATTR_PRINCIPAL);
        if (principal == null) {
            Principal live = request.getUserPrincipal();
            principal = live != null ? live.getName() : null;
        }
        return principal == null ? "" : "Authenticated-User: " + principal;
    }

    static String attributeOrEmpty(HttpServletRequest request, String key) {
        Object value = request.getAttribute(key);
        return value == null ? "" : value.toString();
    }

    static String displayOrNone(String value) {
        return value == null || value.isBlank() ? "(none)" : value;
    }

    static String methodBadgeClass(String method) {
        return method == null ? "post" : method.toLowerCase(Locale.ROOT);
    }
}
