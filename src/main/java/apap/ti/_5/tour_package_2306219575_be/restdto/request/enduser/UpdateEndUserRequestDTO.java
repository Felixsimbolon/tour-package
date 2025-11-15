package apap.ti._5.tour_package_2306219575_be.restdto.request.enduser;

import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateEndUserRequestDTO {
    
    private String username;
    
    private String name;
    
    @Email(message = "Email must be valid")
    private String email;
    
    private String password;
    
    private String gender;
    
    private Long saldo;
}
