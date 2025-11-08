package apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PackageResponseDTO {
    private String id;
    private String packageName;
    private String userId;
    private Integer quota;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String status; // "Pending" atau "Completed"
    private Long totalPrice; // Total harga dari semua plan
}
