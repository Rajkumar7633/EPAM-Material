package com.epam.edp.demo.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public final class PiiMaskingUtil {

    private static final String EMAIL_REGEX = "[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}";
    private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);
    private static final String MASKED_EMAIL = "[MASKED_EMAIL]";
    private static final String AGENT_TOKEN_PREFIX = "Agent#";
    private static final String AGENT_ROWS_KEY = "agentRows";
    private static final String AGENT_NAME_KEY = "agentName";
    private static final String AGENT_EMAIL_KEY = "agentEmail";

    private PiiMaskingUtil() {
    }

    public static Map<String, Object> maskReportData(Map<String, Object> reportData) {
        Map<String, Object> masked = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : reportData.entrySet()) {
            if (AGENT_ROWS_KEY.equals(entry.getKey()) && entry.getValue() instanceof List<?> rows) {
                masked.put(entry.getKey(), maskAgentRows(rows));
            } else {
                masked.put(entry.getKey(), entry.getValue());
            }
        }
        return masked;
    }

    public static String maskString(String text) {
        if (text == null || text.isBlank()) {
            return text;
        }
        return EMAIL_PATTERN.matcher(text).replaceAll(MASKED_EMAIL);
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> maskAgentRows(List<?> rows) {
        List<Map<String, Object>> result = new ArrayList<>();
        int counter = 1;
        for (Object rowObj : rows) {
            if (rowObj instanceof Map<?, ?>) {
                Map<String, Object> row = new LinkedHashMap<>((Map<String, Object>) rowObj);
                row.put(AGENT_NAME_KEY, AGENT_TOKEN_PREFIX + counter);
                row.put(AGENT_EMAIL_KEY, MASKED_EMAIL);
                result.add(row);
                counter++;
            }
        }
        return result;
    }
}
