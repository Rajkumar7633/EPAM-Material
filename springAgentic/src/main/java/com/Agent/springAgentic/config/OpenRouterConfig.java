package com.Agent.springAgentic.config;

import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Configuration for OpenRouter API
 * OpenRouter is OpenAI-compatible, so we can use the OpenAI client
 * but point it to OpenRouter's endpoint
 */
@Configuration
public class OpenRouterConfig {

        @Value("${spring.ai.openai.api-key}")
        private String apiKey;

        private static final String OPENROUTER_BASE_URL = "https://openrouter.ai/api/v1";

        @Bean
        @Primary
        public OpenAiApi openAiApi() throws Exception {
                // Create Apache HttpClient (better than HttpURLConnection for handling retries)
                CloseableHttpClient httpClient = HttpClients.custom()
                                .setConnectionManager(PoolingHttpClientConnectionManagerBuilder.create()
                                                .setMaxConnTotal(100)
                                                .setMaxConnPerRoute(20)
                                                .build())
                                .build();

                HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory(
                                httpClient);

                // Create RestClient.Builder with OpenRouter headers
                RestClient.Builder restClientBuilder = RestClient.builder()
                                .requestFactory(requestFactory)
                                .baseUrl(OPENROUTER_BASE_URL)
                                .defaultHeader("Authorization", "Bearer " + apiKey)
                                .defaultHeader("HTTP-Referer", "https://github.com/spring-agentic") // Optional but
                                                                                                    // recommended
                                .defaultHeader("X-Title", "Spring Agentic AI"); // Optional but recommended

                // OpenAiApi constructor with baseUrl, apiKey, and RestClient.Builder
                // We set Authorization header explicitly in RestClient for OpenRouter
                // compatibility
                return new OpenAiApi(OPENROUTER_BASE_URL, apiKey, restClientBuilder);
        }
}
