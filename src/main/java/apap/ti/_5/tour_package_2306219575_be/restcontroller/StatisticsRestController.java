package apap.ti._5.tour_package_2306219575_be.restcontroller;

import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.StatisticsResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restservice.StatisticsRestService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsRestController {

    private final StatisticsRestService statisticsRestService;

    public StatisticsRestController(StatisticsRestService statisticsRestService) {
        this.statisticsRestService = statisticsRestService;
    }

    @GetMapping
    public ResponseEntity<BaseResponseDTO<StatisticsResponseDTO>> getPotentialRevenue(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        try {
            // Validasi: jika month ada, year harus ada
            if (month != null && year == null) {
                BaseResponseDTO<StatisticsResponseDTO> response = new BaseResponseDTO<>();
                response.setStatus(HttpStatus.BAD_REQUEST.value());
                response.setData(null);
                response.setMessage("Year must be provided when filtering by month");
                response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
                
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }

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
}