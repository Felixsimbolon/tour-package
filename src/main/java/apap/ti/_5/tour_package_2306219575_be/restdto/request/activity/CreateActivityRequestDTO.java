package apap.ti._5.tour_package_2306219575_be.restdto.request.activity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateActivityRequestDTO {
    private String activityName;
    private String activityItem;
    private Integer capacity;
    private Long price;
    private String activityType;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String startLocation;
    private String endLocation;
}
