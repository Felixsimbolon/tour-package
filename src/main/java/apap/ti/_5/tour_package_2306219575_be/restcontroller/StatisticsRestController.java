package apap.ti._5.tour_package_2306219575_be.restcontroller;

import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.MonthlyRevenueResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.StatisticsResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.YearlyRevenueResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restservice.StatisticsRestService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import apap.ti._5.tour_package_2306219575_be.restdto.response.ErrorResponseDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@Tag(name = "Statistics", description = "Revenue statistics and analytics APIs")
public class StatisticsRestController {

    private final StatisticsRestService statisticsRestService;

    public StatisticsRestController(StatisticsRestService statisticsRestService) {
        this.statisticsRestService = statisticsRestService;
    }

    @Operation(summary = "Get revenue statistics", description = "Get revenue statistics by year and optional month")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid month value",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PreAuthorize("hasAnyAuthority('Superadmin', 'Tour Package Vendor')")
    @GetMapping("/revenue")
    public ResponseEntity<BaseResponseDTO<StatisticsResponseDTO>> getRevenue(
            @Parameter(description = "Year for statistics") @RequestParam(required = true) Integer year,
            @Parameter(description = "Month for statistics (1-12, optional)") @RequestParam(required = false) Integer month) {
        try {
            // Validasi month range
            if (month != null && (month < 1 || month > 12)) {
                BaseResponseDTO<StatisticsResponseDTO> response = new BaseResponseDTO<>();
                response.setStatus(HttpStatus.BAD_REQUEST.value());
                response.setData(null);
                response.setMessage("Month must be between 1 and 12");
                response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
                
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }

            StatisticsResponseDTO statistics = statisticsRestService.getPotentialRevenue(year, month);
            
            BaseResponseDTO<StatisticsResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setData(statistics);
            response.setMessage("Statistics retrieved successfully");
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            BaseResponseDTO<StatisticsResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setData(null);
            response.setMessage("An error occurred while retrieving statistics: " + e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // New endpoint: Get yearly revenue breakdown by month
    @Operation(summary = "Get yearly revenue", description = "Retrieve yearly revenue breakdown by month")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Yearly revenue retrieved successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PreAuthorize("hasAnyAuthority('Superadmin', 'Tour Package Vendor')")
    @GetMapping("/revenue/yearly/{year}")
    public ResponseEntity<BaseResponseDTO<List<YearlyRevenueResponseDTO>>> getYearlyRevenue(
            @Parameter(description = "Year for revenue data") @PathVariable Integer year) {
        try {
            List<YearlyRevenueResponseDTO> yearlyRevenue = statisticsRestService.getYearlyRevenue(year);
            
            BaseResponseDTO<List<YearlyRevenueResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setData(yearlyRevenue);
            response.setMessage("Yearly revenue retrieved successfully");
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            BaseResponseDTO<List<YearlyRevenueResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setData(null);
            response.setMessage("An error occurred while retrieving yearly revenue: " + e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // New endpoint: Get monthly revenue breakdown by activityType
    @Operation(summary = "Get monthly revenue", description = "Retrieve monthly revenue breakdown by activity type")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Monthly revenue retrieved successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid month value",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PreAuthorize("hasAnyAuthority('Superadmin', 'Tour Package Vendor')")
    @GetMapping("/revenue/monthly/{year}/{month}")
    public ResponseEntity<BaseResponseDTO<MonthlyRevenueResponseDTO>> getMonthlyRevenue(
            @Parameter(description = "Year for revenue data") @PathVariable Integer year,
            @Parameter(description = "Month for revenue data (1-12)") @PathVariable Integer month) {
        try {
            // Validasi month range
            if (month < 1 || month > 12) {
                BaseResponseDTO<MonthlyRevenueResponseDTO> response = new BaseResponseDTO<>();
                response.setStatus(HttpStatus.BAD_REQUEST.value());
                response.setData(null);
                response.setMessage("Month must be between 1 and 12");
                response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
                
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }

            MonthlyRevenueResponseDTO monthlyRevenue = statisticsRestService.getMonthlyRevenue(year, month);
            
            BaseResponseDTO<MonthlyRevenueResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setData(monthlyRevenue);
            response.setMessage("Monthly revenue retrieved successfully");
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            BaseResponseDTO<MonthlyRevenueResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setData(null);
            response.setMessage("An error occurred while retrieving monthly revenue: " + e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}