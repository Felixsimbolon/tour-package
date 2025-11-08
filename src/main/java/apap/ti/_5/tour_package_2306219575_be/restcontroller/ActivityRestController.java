package apap.ti._5.tour_package_2306219575_be.restcontroller;

import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.activity.ActivityResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restservice.ActivityRestService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/activities")
public class ActivityRestController {

    private final ActivityRestService activityRestService;

    public ActivityRestController(ActivityRestService activityRestService) {
        this.activityRestService = activityRestService;
    }

    @GetMapping("/plan/{planId}")
    public ResponseEntity<BaseResponseDTO<List<ActivityResponseDTO>>> getActivitiesForPlan(@PathVariable UUID planId) {
        try {
            List<ActivityResponseDTO> activities = activityRestService.getActivitiesForPlan(planId);
            
            BaseResponseDTO<List<ActivityResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setData(activities);
            response.setMessage("Activities retrieved successfully");
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            BaseResponseDTO<List<ActivityResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setData(null);
            response.setMessage(e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            BaseResponseDTO<List<ActivityResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setData(null);
            response.setMessage("An error occurred while retrieving activities");
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    // Get activities for plan (existing method)
    // ...existing code...

// Get ALL activities (no filter)
    @GetMapping
    public ResponseEntity<BaseResponseDTO<List<ActivityResponseDTO>>> getAllActivities() {
        try {
            List<ActivityResponseDTO> activities = activityRestService.getAllActivities();
            
            BaseResponseDTO<List<ActivityResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("All activities retrieved successfully");
            response.setData(activities);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            BaseResponseDTO<List<ActivityResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to retrieve activities: " + e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

// ...existing code (keep the /plan/{planId} endpoint as is)...
}