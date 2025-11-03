package apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatePackageRequestDTO {
    private String packageName;
    private String userId;
    private Integer quota;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
}