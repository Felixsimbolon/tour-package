package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.Activity;
import apap.ti._5.tour_package_2306219575_be.model.Plan;
import apap.ti._5.tour_package_2306219575_be.repository.ActivityDb;
import apap.ti._5.tour_package_2306219575_be.repository.PlanDb;
import apap.ti._5.tour_package_2306219575_be.restdto.response.activity.ActivityResponseDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ActivityRestServiceImpl implements ActivityRestService {

    private final ActivityDb activityDb;
    private final PlanDb planDb;

    public ActivityRestServiceImpl(ActivityDb activityDb, PlanDb planDb) {
        this.activityDb = activityDb;
        this.planDb = planDb;
    }

    @Override
    public List<ActivityResponseDTO> getActivitiesForPlan(UUID planId) {
        // 1. Get Plan
        Plan plan = planDb.findByIdNotDeleted(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found with id: " + planId));

        // 2. Find activities that match plan criteria
        List<Activity> activities = activityDb.findActivitiesForPlan(
                plan.getActivityType(),
                plan.getStartDate(),
                plan.getEndDate(),
                plan.getStartLocation(),
                plan.getEndLocation()
        );

        // 3. Convert to DTO
        return activities.stream()
                .map(activity -> ActivityResponseDTO.builder()
                        .id(activity.getId())
                        .activityName(activity.getActivityName())
                        .activityItem(activity.getActivityItem())
                        .capacity(activity.getCapacity())
                        .price(activity.getPrice())
                        .activityType(activity.getActivityType())
                        .startDate(activity.getStartDate())
                        .endDate(activity.getEndDate())
                        .startLocation(activity.getStartLocation())
                        .endLocation(activity.getEndLocation())
                        .build())
                .collect(Collectors.toList());
    }
    // ...existing code...

    @Override
    public List<ActivityResponseDTO> getAllActivities() {
        // Get all activities from database
        List<Activity> activities = activityDb.findAll();
        
        // Convert to DTO
        return activities.stream()
                .map(activity -> ActivityResponseDTO.builder()
                        .id(activity.getId())
                        .activityName(activity.getActivityName())
                        .activityItem(activity.getActivityItem())
                        .capacity(activity.getCapacity())
                        .price(activity.getPrice())
                        .activityType(activity.getActivityType())
                        .startDate(activity.getStartDate())
                        .endDate(activity.getEndDate())
                        .startLocation(activity.getStartLocation())
                        .endLocation(activity.getEndLocation())
                        .build())
                .collect(Collectors.toList());
    }
}