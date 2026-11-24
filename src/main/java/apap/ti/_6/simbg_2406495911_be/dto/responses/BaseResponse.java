package apap.ti._6.simbg_2406495911_be.dto.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BaseResponse<T> {

    private int status;
    private String message;

    @Builder.Default
    private OffsetDateTime timestamp = OffsetDateTime.now(ZoneId.of("Asia/Jakarta"));
    private List<T> data;

    public static BaseResponse<Void> error(int status, String message) {
        return BaseResponse.<Void>builder().status(status).message(message).data(List.of()).build();
    }
}
