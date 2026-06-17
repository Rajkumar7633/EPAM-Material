package com.epam.edp.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import software.amazon.awssdk.auth.credentials.AwsSessionCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.sts.StsClient;
import software.amazon.awssdk.services.sts.auth.StsAssumeRoleCredentialsProvider;

@Configuration
@Profile("!local & !test")
public class DemoConfiguration {

    private final String accessKeyId = System.getenv("AWS_ACCESS_KEY_ID") != null ? System.getenv("AWS_ACCESS_KEY_ID") : "";
    private final String secretAccessKey = System.getenv("AWS_SECRET_ACCESS_KEY") != null ? System.getenv("AWS_SECRET_ACCESS_KEY") : "";
    private final String sessionToken = System.getenv("AWS_SESSION_TOKEN") != null ? System.getenv("AWS_SESSION_TOKEN") : "";
    private final String region = System.getenv("AWS_REGION") != null && !System.getenv("AWS_REGION").isBlank() ? System.getenv("AWS_REGION") : "ap-southeast-1";
    private final String roleArn = System.getenv("AWS_ROLE_ARN") != null ? System.getenv("AWS_ROLE_ARN") : "";

    @Bean
    public StaticCredentialsProvider userCredentialsProvider() {
        return StaticCredentialsProvider.create(
                AwsSessionCredentials.create(
                        accessKeyId,
                        secretAccessKey,
                        sessionToken
                )
        );
    }

    @Bean
    public StsAssumeRoleCredentialsProvider assumeRoleCredentialsProvider() {
        StsClient stsClient = StsClient.builder()
                .region(Region.of(region))
                .credentialsProvider(userCredentialsProvider())
                .build();
        return StsAssumeRoleCredentialsProvider.builder()
                .stsClient(stsClient)
                .refreshRequest(builder -> builder.roleArn(roleArn).roleSessionName("assume-role-session"))
                .build();
    }

    @Bean
    public DynamoDbClient dynamoDbClient() {
        return DynamoDbClient.builder()
                .credentialsProvider(assumeRoleCredentialsProvider())
                .region(Region.of(region))
                .build();
    }
}
