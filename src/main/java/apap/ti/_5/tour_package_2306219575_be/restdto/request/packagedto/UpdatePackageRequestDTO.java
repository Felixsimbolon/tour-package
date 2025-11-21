package apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePackageRequestDTO {
    @NotBlank(message = "Package name is required")
    private String packageName;
    
    @NotNull(message = "Start date is required")
    private LocalDateTime startDate;
    
    @NotNull(message = "End date is required")
    private LocalDateTime endDate;
    
    @NotNull(message = "Quota is required")
    @Min(value = 1, message = "Quota must be greater than 0")
    private Integer quota;
}
