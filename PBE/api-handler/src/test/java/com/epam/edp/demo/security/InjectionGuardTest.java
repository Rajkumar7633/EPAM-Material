package com.epam.edp.demo.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InjectionGuardTest {

    @Test
    void assertSafe_nullValue_doesNotThrow() {
        assertDoesNotThrow(() -> InjectionGuard.assertSafe(null, "param"));
    }

    @Test
    void assertSafe_normalValue_doesNotThrow() {
        assertDoesNotThrow(() -> InjectionGuard.assertSafe("Paris", "destination"));
    }

    @Test
    void assertSafe_dateValue_doesNotThrow() {
        assertDoesNotThrow(() -> InjectionGuard.assertSafe("2026-06-01", "date"));
    }

    @Test
    void assertSafe_singleQuote_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> InjectionGuard.assertSafe("' OR '1'='1", "param"));
    }

    @Test
    void assertSafe_semicolon_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> InjectionGuard.assertSafe("value; DROP TABLE", "param"));
    }

    @Test
    void assertSafe_doubleHyphen_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> InjectionGuard.assertSafe("value -- comment", "param"));
    }

    @Test
    void assertSafe_dollarSign_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> InjectionGuard.assertSafe("$where", "param"));
    }

    @Test
    void assertSafe_sqlKeywordOR_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> InjectionGuard.assertSafe("1 OR 1=1", "param"));
    }

    @Test
    void assertSafe_sqlKeywordSELECT_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> InjectionGuard.assertSafe("SELECT * FROM users", "param"));
    }

    @Test
    void assertSafe_sqlKeywordDROP_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> InjectionGuard.assertSafe("DROP TABLE users", "param"));
    }

    @Test
    void assertSafe_sqlKeywordUNION_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> InjectionGuard.assertSafe("UNION SELECT 1", "param"));
    }

    @Test
    void assertSafe_sqlKeywordINSERT_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> InjectionGuard.assertSafe("INSERT INTO users", "param"));
    }

    @Test
    void assertSafe_sqlKeywordEXEC_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> InjectionGuard.assertSafe("EXEC sp_help", "param"));
    }

    @Test
    void assertSafe_caseInsensitiveKeyword_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> InjectionGuard.assertSafe("select * from users", "param"));
    }

    @Test
    void assertSafe_errorMessageContainsParamName() {
        try {
            InjectionGuard.assertSafe("' malicious", "myParam");
            fail("Expected exception");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("myParam"));
        }
    }
}
