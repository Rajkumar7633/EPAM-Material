package com.epam.edp.demo.domain;

/**
 * Application roles. JWT and API use the {@link #name()} form (e.g. TRAVEL_AGENT).
 */
public enum Role {
    CUSTOMER,
    TRAVEL_AGENT,
    ADMIN
}
