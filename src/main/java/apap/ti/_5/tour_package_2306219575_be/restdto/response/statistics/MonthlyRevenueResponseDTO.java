package apap.ti._5.tour_package_2306219575_be.restdto.response.statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyRevenueResponseDTO {
    private Integer year;
    private Integer month;
    private Long totalRevenue;
    private List<RevenueByActivityTypeResponseDTO> revenueByActivityType;
}
