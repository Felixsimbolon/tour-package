package apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmPaymentRequestDTO {
    // serviceReferenceId is the package ID
    private String serviceReferenceId;
    
    private String customerId;
}
