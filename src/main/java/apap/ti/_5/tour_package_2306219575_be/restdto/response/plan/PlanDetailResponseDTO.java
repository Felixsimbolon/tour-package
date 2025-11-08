package apap.ti._5.tour_package_2306219575_be.restdto.response.plan;

import apap.ti._5.tour_package_2306219575_be.restdto.response.orderedquantity.OrderedQuantityResponseDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlanDetailResponseDTO {
    private UUID id;
    private String planName;
    private String activityType;
    private Long price;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String startLocation;
    private String endLocation;
    private String status;
    private String packageId;
    private String packageName;
    private String packageStatus; // NEW: Add package status
    private LocalDateTime packageStartDate; // NEW
    private LocalDateTime packageEndDate;   // NEW
    private List<OrderedQuantityResponseDTO> orderedQuantities;
}