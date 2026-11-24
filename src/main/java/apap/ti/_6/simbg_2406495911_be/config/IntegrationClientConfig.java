package apap.ti._6.simbg_2406495911_be.config;

import apap.ti._6.simbg_2406495911_be.services.clients.RestInternalApiClient;
import apap.ti._6.simbg_2406495911_be.services.clients.RestInternalApiClientImpl;
import apap.ti._6.simbg_2406495911_be.services.clients.Simbg1ApiService;
import apap.ti._6.simbg_2406495911_be.services.clients.Simbg1ApiServiceImpl;
import apap.ti._6.simbg_2406495911_be.services.clients.Simbg3ApiService;
import apap.ti._6.simbg_2406495911_be.services.clients.Simbg3ApiServiceImpl;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(IntegrationProperties.class)
class IntegrationClientConfig {
    @Bean
    Simbg1ApiService simbg1ApiService(IntegrationProperties properties) {
        return new Simbg1ApiServiceImpl(createClient("SIMBG1", properties.simbg1(), properties));
    }

    @Bean
    Simbg3ApiService simbg3ApiService(IntegrationProperties properties) {
        return new Simbg3ApiServiceImpl(createClient("SIMBG3", properties.simbg3(), properties));
    }

    private RestInternalApiClient createClient(
            String service,
            IntegrationProperties.Endpoint endpoint,
            IntegrationProperties properties) {
        HttpClient httpClient =
                HttpClient.newBuilder().connectTimeout(properties.connectTimeout()).build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(properties.readTimeout());

        String url = endpoint.url().replaceFirst("/+$", "");
        RestClient restClient =
                RestClient.builder()
                        .baseUrl(url.endsWith("/api") ? url : url + "/api")
                        .requestFactory(requestFactory)
                        .build();
        String apiKey =
                StringUtils.hasText(endpoint.apiKey())
                        ? endpoint.apiKey()
                        : properties.sharedApiKey();
        return new RestInternalApiClientImpl(service, apiKey, restClient);
    }
}
