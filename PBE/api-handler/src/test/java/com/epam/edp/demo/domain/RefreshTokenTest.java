package com.epam.edp.demo.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class RefreshTokenTest {

    @Test
    void settersAndGetters_workCorrectly() {
        RefreshToken rt = new RefreshToken();
        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(3600);

        rt.setId("id-1");
        rt.setToken("tok-abc");
        rt.setUserId("user-1");
        rt.setCreatedAt(now);
        rt.setExpiresAt(expiry);
        rt.setRevoked(true);

        assertThat(rt.getId()).isEqualTo("id-1");
        assertThat(rt.getToken()).isEqualTo("tok-abc");
        assertThat(rt.getUserId()).isEqualTo("user-1");
        assertThat(rt.getCreatedAt()).isEqualTo(now);
        assertThat(rt.getExpiresAt()).isEqualTo(expiry);
        assertThat(rt.isRevoked()).isTrue();
    }

    @Test
    void defaultState_notRevoked() {
        RefreshToken rt = new RefreshToken();

        assertThat(rt.isRevoked()).isFalse();
    }

    @Test
    void setRevoked_false_afterTrue() {
        RefreshToken rt = new RefreshToken();
        rt.setRevoked(true);
        rt.setRevoked(false);

        assertThat(rt.isRevoked()).isFalse();
    }
}
