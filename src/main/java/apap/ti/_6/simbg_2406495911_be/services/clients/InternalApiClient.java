package apap.ti._6.simbg_2406495911_be.services.clients;

import org.springframework.web.util.UriBuilder;

import java.net.URI;
import java.util.List;
import java.util.function.Function;

public interface InternalApiClient {
    <T> List<T> get(Function<UriBuilder, URI> uri, Class<T> itemType);
}
