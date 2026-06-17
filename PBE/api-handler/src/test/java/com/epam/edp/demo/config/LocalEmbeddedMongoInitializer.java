package com.epam.edp.demo.config;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * No-op initializer kept for backward compatibility with test annotations.
 *
 * Embedded MongoDB is now managed by de.flapdoodle.embed.mongo.spring30x
 * autoconfiguration, which handles OS detection (Ubuntu 22 / OpenSSL 3) and
 * automatically configures spring.data.mongodb.uri for the test context.
 */
public class LocalEmbeddedMongoInitializer
        implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    @Override
    public void initialize(ConfigurableApplicationContext applicationContext) {
        // No-op: spring30x EmbeddedMongoAutoConfiguration handles embedded MongoDB
    }
}
