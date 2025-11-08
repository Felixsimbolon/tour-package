package apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto;

import  apap.ti._5.tour_package_2306219575_be.restdto.response.plan.PlanResponseDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Builder;

import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageDetailResponseDTO {
    private String id;
    private String packageName;
    private String userId;
    private Integer quota;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String status;
    private Long totalPrice;
    private List<PlanResponseDTO> listPlan;
}