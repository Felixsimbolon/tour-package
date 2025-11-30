package apap.ti._5.tour_package_2306219575_be.restcontroller;

import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.wilayah.ProvinceResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.wilayah.RegencyResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restservice.WilayahRestService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import apap.ti._5.tour_package_2306219575_be.restdto.response.ErrorResponseDTO;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/wilayah")
@Tag(name = "Wilayah", description = "Indonesian region (provinces and regencies) APIs")
public class WilayahRestController {

    private final WilayahRestService wilayahRestService;

    public WilayahRestController(WilayahRestService wilayahRestService) {
        this.wilayahRestService = wilayahRestService;
    }

    @Operation(summary = "Get all provinces", description = "Retrieve all Indonesian provinces")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Provinces retrieved successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/provinces")
    public ResponseEntity<BaseResponseDTO<List<ProvinceResponseDTO>>> getProvinces() {
        try {
            List<ProvinceResponseDTO> provinces = wilayahRestService.getProvinces();
            
            BaseResponseDTO<List<ProvinceResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Provinces retrieved successfully");
            response.setData(provinces);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            BaseResponseDTO<List<ProvinceResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to retrieve provinces: " + e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @Operation(summary = "Get regencies by province", description = "Retrieve all regencies for a specific province")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Regencies retrieved successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Province not found",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/regencies/{provinceCode}")
    public ResponseEntity<BaseResponseDTO<List<RegencyResponseDTO>>> getRegencies(
            @Parameter(description = "Province code") @PathVariable String provinceCode) {
        try {
            List<RegencyResponseDTO> regencies = wilayahRestService.getRegencies(provinceCode);
            
            BaseResponseDTO<List<RegencyResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Regencies retrieved successfully");
            response.setData(regencies);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            BaseResponseDTO<List<RegencyResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to retrieve regencies: " + e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}