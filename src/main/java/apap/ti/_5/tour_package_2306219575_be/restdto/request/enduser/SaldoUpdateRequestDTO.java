package apap.ti._5.tour_package_2306219575_be.restdto.request.enduser;
import java.util.UUID;

import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaldoUpdateRequestDTO {
    private String userId;
    private Long amount;
}
