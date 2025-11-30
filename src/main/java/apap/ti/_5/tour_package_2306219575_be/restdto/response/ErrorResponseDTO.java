package apap.ti._5.tour_package_2306219575_be.restdto.response;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Schema(description = "Error response object")
public class ErrorResponseDTO {
    
    @Schema(description = "HTTP status code", example = "400")
    private int status;
    
    @Schema(description = "Error message", example = "Invalid request data")
    private String message;

    @JsonFormat(shape = JsonFormat.Shape.STRING, timezone = "Asia/Jakarta")
    @Schema(description = "Timestamp of the error", example = "2025-11-30T12:00:00.000+07:00")
    private Date timestamp;

    @Schema(description = "Error data (always null for errors)", nullable = true)
    private Object data;
}
