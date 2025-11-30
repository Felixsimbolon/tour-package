package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.restdto.request.activity.CreateActivityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.activity.UpdateActivityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.activity.ActivityResponseDTO;

import java.util.List;
import java.util.UUID;

public interface ActivityRestService {
    List<ActivityResponseDTO> getActivitiesForPlan(UUID planId);
    List<ActivityResponseDTO> getAllActivities(String activityType, String startLocation, String endLocation, String search, Boolean includeDeleted);
    ActivityResponseDTO createActivity(CreateActivityRequestDTO requestDTO);
    ActivityResponseDTO getActivityById(String id);
    ActivityResponseDTO updateActivity(String activityId, UpdateActivityRequestDTO requestDTO);
    void deleteActivity(String activityId);
}
