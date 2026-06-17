package com.epam.edp.demo.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserTest {

    @Test
    void constructor_setsAllFieldsAndGeneratesId() {
        User user = new User("alice@test.com", "hashed", "Alice", "Smith", Role.CUSTOMER);

        assertThat(user.getId()).isNotNull().isNotBlank();
        assertThat(user.getEmail()).isEqualTo("alice@test.com");
        assertThat(user.getPasswordHash()).isEqualTo("hashed");
        assertThat(user.getFirstName()).isEqualTo("Alice");
        assertThat(user.getLastName()).isEqualTo("Smith");
        assertThat(user.getRole()).isEqualTo(Role.CUSTOMER);
    }

    @Test
    void fullName_concatenatesFirstAndLastWithSpace() {
        User user = new User("a@b.com", "h", "Alice", "Smith", Role.CUSTOMER);

        assertThat(user.fullName()).isEqualTo("Alice Smith");
    }

    @Test
    void setRole_updatesRole() {
        User user = new User("a@b.com", "h", "Alice", "Smith", Role.CUSTOMER);
        user.setRole(Role.TRAVEL_AGENT);

        assertThat(user.getRole()).isEqualTo(Role.TRAVEL_AGENT);
    }

    @Test
    void getPhone_andGetMessengerLink_returnNullByDefault() {
        User user = new User("a@b.com", "h", "Alice", "Smith", Role.CUSTOMER);

        assertThat(user.getPhone()).isNull();
        assertThat(user.getMessengerLink()).isNull();
    }

    @Test
    void twoUsers_haveDifferentIds() {
        User u1 = new User("a@b.com", "h", "A", "B", Role.CUSTOMER);
        User u2 = new User("c@d.com", "h", "C", "D", Role.CUSTOMER);

        assertThat(u1.getId()).isNotEqualTo(u2.getId());
    }

    @Test
    void roleEnum_containsAllExpectedValues() {
        assertThat(Role.values())
                .containsExactlyInAnyOrder(Role.CUSTOMER, Role.TRAVEL_AGENT, Role.ADMIN);
    }
}
