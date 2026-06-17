package com.epam.edp.demo.security;

import java.util.regex.Pattern;

/**
 * Utility that detects common SQL / NoSQL injection patterns in user-supplied
 * string parameters and throws {@link IllegalArgumentException} (→ HTTP 400)
 * when a suspicious value is found.
 */
public final class InjectionGuard {

    /**
     * Matches single quotes, the SQL line-comment sequence {@code --}, statement
     * terminators {@code ;} and the MongoDB {@code $} operator prefix.
     * A lone hyphen is intentionally NOT matched so that date strings such as
     * {@code 2026-06-01} remain valid.
     */
    private static final Pattern SPECIAL_CHARS = Pattern.compile("'|;|--|\\$");

    /**
     * Matches SQL DML / DDL keywords that have no place in a destination or
     * filter string.
     */
    private static final Pattern SQL_KEYWORDS = Pattern.compile(
            "(?i)\\b(OR|AND|UNION|SELECT|INSERT|UPDATE|DELETE|DROP|TABLE|EXEC)\\b");

    private InjectionGuard() {
    }

    /**
     * Validates that {@code value} does not contain injection patterns.
     *
     * @param value     the user-supplied string to check (may be {@code null})
     * @param paramName the parameter name used in the error message
     * @throws IllegalArgumentException if an injection pattern is detected
     */
    public static void assertSafe(String value, String paramName) {
        if (value == null) {
            return;
        }
        if (SPECIAL_CHARS.matcher(value).find() || SQL_KEYWORDS.matcher(value).find()) {
            throw new IllegalArgumentException(
                    "Invalid characters detected in parameter '" + paramName + "'");
        }
    }
}

