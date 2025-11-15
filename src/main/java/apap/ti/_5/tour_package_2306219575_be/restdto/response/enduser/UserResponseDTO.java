package apap.ti._5.tour_package_2306219575_be.restdto.response.enduser;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDTO {
    private UUID id;
    private String username;
    private String name;
    private String email;
    private String gender;
    private String role;
    private Long saldo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
