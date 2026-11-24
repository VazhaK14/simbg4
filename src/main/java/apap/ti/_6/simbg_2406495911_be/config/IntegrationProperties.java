package apap.ti._6.simbg_2406495911_be.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.integration")
public record IntegrationProperties(
        String sharedApiKey,
        Duration connectTimeout,
        Duration readTimeout,
        Endpoint simbg1,
        Endpoint simbg3) {

    public record Endpoint(String url, String apiKey) {}
}
