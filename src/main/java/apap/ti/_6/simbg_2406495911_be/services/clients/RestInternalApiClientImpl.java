package apap.ti._6.simbg_2406495911_be.services.clients;

import apap.ti._6.simbg_2406495911_be.exceptions.ServiceUnavailableException;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.ResolvableType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriBuilder;

import java.net.URI;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

public final class RestInternalApiClientImpl implements RestInternalApiClient {
    private final String service;
    private final String apiKey;
    private final RestClient restClient;

    public RestInternalApiClientImpl(String service, String apiKey, RestClient restClient) {
        this.service = service;
        this.apiKey = apiKey;
        this.restClient = restClient;
    }

    @Override
    public <T> List<T> get(Function<UriBuilder, URI> uri, Class<T> itemType) {
        try {
            return exchange(uri, itemType);
        } catch (RestClientException exception) {
            throw new ServiceUnavailableException(service, exception);
        }
    }

    @Override
    public <T> Optional<T> getOne(Function<UriBuilder, URI> uri, Class<T> itemType) {
        try {
            List<T> data = exchange(uri, itemType);
            if (data.size() != 1) {
                throw new ServiceUnavailableException(service);
            }
            return Optional.of(data.getFirst());
        } catch (HttpClientErrorException.NotFound exception) {
            return Optional.empty();
        } catch (RestClientException exception) {
            throw new ServiceUnavailableException(service, exception);
        }
    }

    private <T> List<T> exchange(Function<UriBuilder, URI> uri, Class<T> itemType) {
        if (!StringUtils.hasText(apiKey)) {
            throw new ServiceUnavailableException(service);
        }
        ParameterizedTypeReference<Response<T>> responseType =
                ParameterizedTypeReference.<Response<T>>forType(
                        ResolvableType.forClassWithGenerics(Response.class, itemType).getType());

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
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Response<T>(
            int status,
            @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY) List<T> data) {}
}
