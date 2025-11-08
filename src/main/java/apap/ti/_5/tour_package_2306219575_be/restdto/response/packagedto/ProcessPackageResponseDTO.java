package apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessPackageResponseDTO {
    private String packageId;
    private String packageName;
    private String status;
    private String message;
}