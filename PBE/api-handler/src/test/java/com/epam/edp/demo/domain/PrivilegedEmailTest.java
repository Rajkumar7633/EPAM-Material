package com.epam.edp.demo.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PrivilegedEmailTest {

    @Test
    void constructor_trimsAndLowercasesEmail() {
        PrivilegedEmail pe = new PrivilegedEmail("  AGENT@Example.COM  ", PrivilegeType.TRAVEL_AGENT);

        assertThat(pe.getEmail()).isEqualTo("agent@example.com");
        assertThat(pe.getPrivilegeType()).isEqualTo(PrivilegeType.TRAVEL_AGENT);
        assertThat(pe.getId()).isNotNull().isNotBlank();
    }

    @Test
    void constructor_nullEmail_storesNull() {
        PrivilegedEmail pe = new PrivilegedEmail(null, PrivilegeType.ADMIN);

        assertThat(pe.getEmail()).isNull();
        assertThat(pe.getPrivilegeType()).isEqualTo(PrivilegeType.ADMIN);
    }

    @Test
    void constructor_adminPrivilegeType_setsCorrectly() {
        PrivilegedEmail pe = new PrivilegedEmail("admin@example.com", PrivilegeType.ADMIN);

        assertThat(pe.getPrivilegeType()).isEqualTo(PrivilegeType.ADMIN);
    }

    @Test
    void privilegeTypeEnum_containsAllExpectedValues() {
        assertThat(PrivilegeType.values())
                .containsExactlyInAnyOrder(PrivilegeType.TRAVEL_AGENT, PrivilegeType.ADMIN);
    }

    @Test
    void bookingStateEnum_containsAllExpectedValues() {
        assertThat(BookingState.values()).containsExactlyInAnyOrder(
                BookingState.BOOKED, BookingState.CONFIRMED, BookingState.STARTED,
                BookingState.FINISHED, BookingState.CANCELED);
    }
}
