package apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmPaymentRequestDTO {
    private String packageId;
    private String transactionId;
    private String paymentMethod;
    private Long amount;
}
