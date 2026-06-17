package com.epam.edp.demo.config;
import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentials;
import software.amazon.awssdk.auth.credentials.AwsSessionCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
/**
 * Creates the AWS S3Client and S3Presigner beans.
 * Both are pinned to the explicit regional endpoint to avoid
 * the "region us-east-1 is wrong; expecting ap-southeast-1" signing error.
 */
@Configuration
public class AwsS3Config {
    @Value("${aws.region:ap-southeast-1}")
    private String region;
    @Value("${aws.access.key.id:}")
    private String accessKeyId;
    @Value("${aws.secret.access.key:}")
    private String secretAccessKey;
    @Value("${aws.session.token:}")
    private String sessionToken;
    @Value("${app.s3.mock-enabled:false}")
    private boolean mockEnabled;
    private String resolvedRegion() {
        return (region == null || region.isBlank()) ? "ap-southeast-1" : region.strip();
    }
    private StaticCredentialsProvider buildCredentials() {
        if (!accessKeyId.isBlank() && !secretAccessKey.isBlank()) {
            AwsCredentials creds = sessionToken.isBlank()
                    ? AwsBasicCredentials.create(accessKeyId.strip(), secretAccessKey.strip())
                    : AwsSessionCredentials.create(
                            accessKeyId.strip(), secretAccessKey.strip(), sessionToken.strip());
            return StaticCredentialsProvider.create(creds);
        }
        return StaticCredentialsProvider.create(
                AwsBasicCredentials.create("mock-key", "mock-secret"));
    }
    @Bean
    public S3Client s3Client() {
        String r = resolvedRegion();
        // Pin to regional endpoint — prevents SDK from signing with us-east-1 default
        URI endpoint = URI.create("https://s3." + r + ".amazonaws.com");
        return S3Client.builder()
                .region(Region.of(r))
                .endpointOverride(endpoint)
                .credentialsProvider(buildCredentials())
                .build();
    }
    /**
     * Generates time-limited pre-signed GET URLs so customers can view uploaded
     * documents from the private S3 bucket without making it public.
     */
    @Bean
    public S3Presigner s3Presigner() {
        String r = resolvedRegion();
        URI endpoint = URI.create("https://s3." + r + ".amazonaws.com");
        return S3Presigner.builder()
                .region(Region.of(r))
                .endpointOverride(endpoint)
                .credentialsProvider(buildCredentials())
                .build();
    }
}