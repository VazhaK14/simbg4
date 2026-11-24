package apap.ti._6.simbg_2406495911_be.services.clients;

import apap.ti._6.simbg_2406495911_be.exceptions.ServiceUnavailableException;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.ResolvableType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriBuilder;

import java.net.URI;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public final class RestInternalApiClient implements InternalApiClient {
    private final String service;
    private final String apiKey;
    private final RestClient restClient;

    public RestInternalApiClient(String service, String apiKey, RestClient restClient) {
        this.service = service;
        this.apiKey = apiKey;
        this.restClient = restClient;
    }

    @Override
    public <T> List<T> get(Function<UriBuilder, URI> uri, Class<T> itemType) {
        if (!StringUtils.hasText(apiKey)) {
            throw new ServiceUnavailableException(service);
        }
        ParameterizedTypeReference<Response<T>> responseType =
                ParameterizedTypeReference.<Response<T>>forType(
                        ResolvableType.forClassWithGenerics(Response.class, itemType).getType());

        try {
            ResponseEntity<Response<T>> response =
                    restClient
                            .get()
                            .uri(uri)
                            .header("X-API-KEY", apiKey)
                            .retrieve()
                            .toEntity(responseType);
            Response<T> body = response.getBody();
            if (!response.getStatusCode().is2xxSuccessful()
                    || body == null
                    || body.status() != response.getStatusCode().value()
                    || body.data() == null
                    || body.data().stream().anyMatch(Objects::isNull)) {
                throw new ServiceUnavailableException(service);
            }
            return body.data();
        } catch (RestClientException exception) {
            throw new ServiceUnavailableException(service, exception);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Response<T>(int status, List<T> data) {}
}
