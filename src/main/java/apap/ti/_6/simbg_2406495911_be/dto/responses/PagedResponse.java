package apap.ti._6.simbg_2406495911_be.dto.responses;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.function.Function;

public record PagedResponse<T>(int status, String message, OffsetDateTime timestamp, Data<T> data) {
    private static final int PAGE_SIZE = 10;

    public record Data<T>(List<T> items, int page, int pageSize, long totalItems, int totalPages) {}

    public static <T> PagedResponse<T> load(String value, Function<Pageable, Page<T>> query) {
        int page = parsePage(value);
        Pageable requested = PageRequest.of(page - 1, PAGE_SIZE);
        // JPA accepts int offsets. For a larger offset, obtain only the total from the first page.
        boolean offsetTooLarge = requested.getOffset() > Integer.MAX_VALUE;
        Page<T> result = query.apply(offsetTooLarge ? requested.first() : requested);
        Data<T> data = new Data<>(offsetTooLarge ? List.of() : result.getContent(),
                page, PAGE_SIZE, result.getTotalElements(), result.getTotalPages());
        return new PagedResponse<>(HttpStatus.OK.value(), "Success",
                OffsetDateTime.now(ZoneId.of("Asia/Jakarta")), data);
    }

    private static int parsePage(String value) {
        if (value.matches("[0-9]+")) {
            try {
                int page = Integer.parseInt(value);
                if (page > 0) {
                    return page;
                }
            } catch (NumberFormatException ignored) {
                // The number exceeds the supported range.
            }
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page harus berupa bilangan bulat positif");
    }
}
