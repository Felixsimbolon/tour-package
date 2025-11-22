package apap.ti._5.tour_package_2306219575_be.restcontroller;

import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.MonthlyRevenueResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.StatisticsResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.YearlyRevenueResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restservice.StatisticsRestService;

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
public class StatisticsRestController {

    private final StatisticsRestService statisticsRestService;

    public StatisticsRestController(StatisticsRestService statisticsRestService) {
        this.statisticsRestService = statisticsRestService;
    }

    @PreAuthorize("hasAnyAuthority('Superadmin', 'Tour Package Vendor')")
    @GetMapping("/revenue")
    public ResponseEntity<BaseResponseDTO<StatisticsResponseDTO>> getRevenue(
            @RequestParam(required = true) Integer year,
            @RequestParam(required = false) Integer month) {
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
    @PreAuthorize("hasAnyAuthority('Superadmin', 'Tour Package Vendor')")
    @GetMapping("/revenue/yearly/{year}")
    public ResponseEntity<BaseResponseDTO<List<YearlyRevenueResponseDTO>>> getYearlyRevenue(@PathVariable Integer year) {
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
    @PreAuthorize("hasAnyAuthority('Superadmin', 'Tour Package Vendor')")
    @GetMapping("/revenue/monthly/{year}/{month}")
    public ResponseEntity<BaseResponseDTO<MonthlyRevenueResponseDTO>> getMonthlyRevenue(
            @PathVariable Integer year,
            @PathVariable Integer month) {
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