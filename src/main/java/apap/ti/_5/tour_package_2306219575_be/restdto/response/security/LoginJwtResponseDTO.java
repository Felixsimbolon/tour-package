package apap.ti._5.tour_package_2306219575_be.restdto.response.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginJwtResponseDTO {
    private String token;
    private String type = "Bearer";
    private UUID id;
    private String username;
    private String email;
    private String name;
    private String role;

    public LoginJwtResponseDTO(String token, UUID id, String username, String email, String name, String role) {
        this.token = token;
        this.id = id;
        this.username = username;
        this.email = email;
        this.name = name;
        this.role = role;
    }
}
