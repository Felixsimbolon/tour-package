package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.restdto.response.activity.ActivityResponseDTO;

import java.util.List;
import java.util.UUID;

public interface ActivityRestService {
    List<ActivityResponseDTO> getActivitiesForPlan(UUID planId);
    List<ActivityResponseDTO> getAllActivities(); // Add this

}