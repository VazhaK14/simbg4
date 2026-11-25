package apap.ti._6.simbg_2406495911_be.exceptions;

import static org.junit.jupiter.api.Assertions.assertEquals;

import apap.ti._6.simbg_2406495911_be.dto.responses.BaseResponse;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;

import java.util.List;

class GlobalExceptionHandlerUnitTests {

    @Test
    void missingRequiredRequestParamKeepsBodyAndHttpStatusAligned() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        ResponseEntity<BaseResponse<Void>> response = handler.handleMissingParameter(
                new MissingServletRequestParameterException("dapurId", "String"));

        assertEquals(400, response.getStatusCode().value());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Parameter dapurId wajib diisi", response.getBody().getMessage());
        assertEquals(List.of(), response.getBody().getData());
    }
}
