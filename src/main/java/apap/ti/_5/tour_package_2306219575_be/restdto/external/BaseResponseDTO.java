package apap.ti._5.tour_package_2306219575_be.restdto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BaseResponseDTO<T> {
    private Integer status;
    private String message;
    private T data;
    private Date timestamp;
}
