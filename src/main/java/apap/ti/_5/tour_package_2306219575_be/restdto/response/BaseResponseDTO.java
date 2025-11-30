package apap.ti._5.tour_package_2306219575_be.restdto.response;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Schema(description = "Base response object for all API responses")
public class BaseResponseDTO <T> {
    
    @Schema(description = "HTTP status code", example = "200")
    private int status;
    
    @Schema(description = "Response message", example = "Success")
    private String message;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX", timezone = "Asia/Jakarta")
    @Schema(description = "Timestamp of the response", example = "2025-11-30T12:00:00.000+07:00")
    private Date timestamp;

    @Schema(description = "Response data")
    private T data;
}
