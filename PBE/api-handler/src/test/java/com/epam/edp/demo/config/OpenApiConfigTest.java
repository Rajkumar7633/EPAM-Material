package com.epam.edp.demo.config;

import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class OpenApiConfigTest {

    @Test
    void apiInfo_returnsCorrectTitleAndVersion() {
        OpenApiConfig config = new OpenApiConfig();
        ReflectionTestUtils.setField(config, "serverUrl", "https://api.example.com");

        OpenAPI api = config.apiInfo();

        assertThat(api.getInfo().getTitle()).isEqualTo("Travel Agency API");
        assertThat(api.getInfo().getVersion()).isEqualTo("1.0.0");
        assertThat(api.getInfo().getDescription()).contains("Travel Agency Management System");
    }

    @Test
    void apiInfo_setsServerUrl() {
        OpenApiConfig config = new OpenApiConfig();
        ReflectionTestUtils.setField(config, "serverUrl", "https://custom.api.com");

        OpenAPI api = config.apiInfo();

        assertThat(api.getServers()).hasSize(1);
        assertThat(api.getServers().get(0).getUrl()).isEqualTo("https://custom.api.com");
        assertThat(api.getServers().get(0).getDescription()).isEqualTo("API server");
    }
}
