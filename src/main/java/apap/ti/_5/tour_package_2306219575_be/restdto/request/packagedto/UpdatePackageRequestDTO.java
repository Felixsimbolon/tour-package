package apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePackageRequestDTO {
    private String packageName;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer quota;
}
