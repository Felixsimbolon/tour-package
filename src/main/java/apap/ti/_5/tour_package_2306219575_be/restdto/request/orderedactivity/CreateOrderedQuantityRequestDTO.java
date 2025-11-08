package apap.ti._5.tour_package_2306219575_be.restdto.request.orderedactivity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderedQuantityRequestDTO {
    private UUID planId;
    private String activityId;
    private Integer orderedQuota;
}