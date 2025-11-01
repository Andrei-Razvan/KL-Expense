package uk.lset.exceptionHandler;

import lombok.*;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Map;

@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CustomErrorResponse {
    private String message;
    private String error;
    private int status;
    private OffsetDateTime timestamp;
    private String path;
    Map<String, String> fieldErrors;

//    public ErrorResponse(String message, HttpStatus error, int status, LocalDateTime timestamp, String path, Map<String, String> fieldErrors) {
//        this.message = message;
//        this.error = error.getReasonPhrase();
//        this.status = status;
//        this.timestamp = timestamp;
//        this.path = path;
//        this.fieldErrors = fieldErrors;
//    }

}
