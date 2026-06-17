package com.epam.edp.demo.openapi;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * DEPRECATED: This test validated the old static openapi.json file.
 * The API now uses auto-generated OpenAPI documentation via Springdoc.
 *
 * See: /api/v1/swagger-ui.html and /api/v1/v3/api-docs
 */
@Disabled("Static openapi.json removed - using auto-generated Springdoc OpenAPI instead")
class OpenApiSpecificationTest {

    @Test
    @DisplayName("openapi.json covers Auth, Tours, Bookings (Sprint 1) and US_3 (me, RBAC)")
    void definesContractPaths() throws Exception {
        // This test is disabled - the static openapi.json file has been replaced
        // with auto-generated OpenAPI documentation via Springdoc
    }

}


