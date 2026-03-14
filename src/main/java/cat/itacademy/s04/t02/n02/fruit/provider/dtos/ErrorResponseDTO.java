package cat.itacademy.s04.t02.n02.fruit.provider.dtos;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponseDTO(
        LocalDateTime timestamp,
        int status,
        String message,
        Map<String, String> errors
) {
    public ErrorResponseDTO(int status, String message) {
        this(LocalDateTime.now(), status, message, null);
    }

    public ErrorResponseDTO(int status, String message, Map<String, String> errors) {
        this(LocalDateTime.now(), status, message, errors);
    }
}
