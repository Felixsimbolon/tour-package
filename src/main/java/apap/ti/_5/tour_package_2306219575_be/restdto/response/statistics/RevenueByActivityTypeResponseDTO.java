package apap.ti._5.tour_package_2306219575_be.restdto.response.statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RevenueByActivityTypeResponseDTO {
    private String activityType;
    private Long totalRevenue;
}