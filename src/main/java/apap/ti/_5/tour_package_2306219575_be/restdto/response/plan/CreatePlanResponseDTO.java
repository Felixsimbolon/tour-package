package apap.ti._5.tour_package_2306219575_be.restdto.response.plan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePlanResponseDTO {
    private UUID id;
    private String planName;
    private String activityType;
    private Long price;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String startLocation;
    private String endLocation;
    private String status;
    private String packageId;  // Add this field
}
