package apap.ti._5.tour_package_2306219575_be.restdto.response.orderedquantity;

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
public class OrderedQuantityResponseDTO {
    private UUID id;
    private String activityName;
    private String activityId;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Long price;
    private Integer quota;
    private Integer orderedQuota;
    private Long total;
    private Boolean deleted;
}