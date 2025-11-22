package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.Activity;
import apap.ti._5.tour_package_2306219575_be.model.OrderedQuantity;
import apap.ti._5.tour_package_2306219575_be.model.Package;
import apap.ti._5.tour_package_2306219575_be.model.Plan;
import apap.ti._5.tour_package_2306219575_be.repository.ActivityDb;
import apap.ti._5.tour_package_2306219575_be.repository.OrderedQuantityDb;
import apap.ti._5.tour_package_2306219575_be.repository.PackageDb;
import apap.ti._5.tour_package_2306219575_be.repository.PlanDb;
import apap.ti._5.tour_package_2306219575_be.restdto.request.activity.CreateActivityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.activity.UpdateActivityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.activity.ActivityResponseDTO;
import apap.ti._5.tour_package_2306219575_be.security.jwt.JwtUserDetails;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ActivityRestServiceImpl implements ActivityRestService {

    private final ActivityDb activityDb;
    private final PlanDb planDb;
    private final OrderedQuantityDb orderedQuantityDb;
    private final PackageDb packageDb;

    public ActivityRestServiceImpl(ActivityDb activityDb, PlanDb planDb, OrderedQuantityDb orderedQuantityDb, PackageDb packageDb) {
        this.activityDb = activityDb;
        this.planDb = planDb;
        this.orderedQuantityDb = orderedQuantityDb;
        this.packageDb = packageDb;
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
                        .createdBy(activity.getCreatedBy() != null ? activity.getCreatedBy().toString() : null)
                        .build())
                .collect(Collectors.toList());
    }
    // ...existing code...

    @Override
    public List<ActivityResponseDTO> getAllActivities(String activityType, String startLocation, String endLocation, String search, Boolean includeDeleted) {
        // Get all activities from database (sorted by startDate ascending, filter by isDeleted)
        List<Activity> activities;
        
        if (includeDeleted != null && includeDeleted) {
            // Include deleted activities - get all and sort manually
            activities = activityDb.findAll().stream()
                    .sorted((a1, a2) -> a1.getStartDate().compareTo(a2.getStartDate()))
                    .collect(Collectors.toList());
        } else {
            // Only active activities (isDeleted = FALSE) - already sorted
            activities = activityDb.findAllActiveActivitiesSorted();
        }
        
        // Apply filters
        if (activityType != null && !activityType.trim().isEmpty()) {
            activities = activities.stream()
                    .filter(a -> activityType.equalsIgnoreCase(a.getActivityType()))
                    .collect(Collectors.toList());
        }
        
        if (startLocation != null && !startLocation.trim().isEmpty()) {
            activities = activities.stream()
                    .filter(a -> startLocation.equalsIgnoreCase(a.getStartLocation()))
                    .collect(Collectors.toList());
        }
        
        if (endLocation != null && !endLocation.trim().isEmpty()) {
            activities = activities.stream()
                    .filter(a -> endLocation.equalsIgnoreCase(a.getEndLocation()))
                    .collect(Collectors.toList());
        }
        
        // Apply search filter (case-insensitive) on Activity Name or Activity Item
        if (search != null && !search.trim().isEmpty()) {
            String searchLower = search.toLowerCase();
            activities = activities.stream()
                    .filter(a -> a.getActivityName().toLowerCase().contains(searchLower) ||
                                 a.getActivityItem().toLowerCase().contains(searchLower))
                    .collect(Collectors.toList());
        }
        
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
                        .createdBy(activity.getCreatedBy() != null ? activity.getCreatedBy().toString() : null)
                        .build())
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public ActivityResponseDTO createActivity(CreateActivityRequestDTO requestDTO) {
        // Get current user from SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
        String currentUserRole = userDetails.getRole();
        
        // Validasi semua atribut tidak boleh kosong (required)
        if (requestDTO.getActivityName() == null || requestDTO.getActivityName().trim().isEmpty()) {
            throw new IllegalArgumentException("Activity name is required");
        }
        
        if (requestDTO.getActivityItem() == null || requestDTO.getActivityItem().trim().isEmpty()) {
            throw new IllegalArgumentException("Activity item is required");
        }
        
        if (requestDTO.getCapacity() == null || requestDTO.getCapacity() <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0");
        }
        
        if (requestDTO.getPrice() == null || requestDTO.getPrice() <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0");
        }
        
        if (requestDTO.getActivityType() == null || requestDTO.getActivityType().trim().isEmpty()) {
            throw new IllegalArgumentException("Activity type is required");
        }
        
        if (requestDTO.getStartDate() == null) {
            throw new IllegalArgumentException("Start date is required");
        }
        
        if (requestDTO.getEndDate() == null) {
            throw new IllegalArgumentException("End date is required");
        }
        
        if (requestDTO.getStartLocation() == null || requestDTO.getStartLocation().trim().isEmpty()) {
            throw new IllegalArgumentException("Start location is required");
        }
        
        if (requestDTO.getEndLocation() == null || requestDTO.getEndLocation().trim().isEmpty()) {
            throw new IllegalArgumentException("End location is required");
        }
        
        // Validasi startDate < endDate
        if (!requestDTO.getEndDate().isAfter(requestDTO.getStartDate())) {
            throw new IllegalArgumentException("End date must be after start date");
        }
        
        // Validasi startDate >= now (tidak bisa membuat activity di masa lalu)
        if (requestDTO.getStartDate().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Start date cannot be in the past");
        }
        
        // Validate Accommodation: startLocation and endLocation must be the same
        if ("Accommodation".equalsIgnoreCase(requestDTO.getActivityType())) {
            if (!requestDTO.getStartLocation().equals(requestDTO.getEndLocation())) {
                throw new IllegalArgumentException("For Accommodation activity type, start location and end location must be the same");
            }
        }
        
        // RBAC: Vendor-specific activity type restrictions
        String activityType = requestDTO.getActivityType();
        
        if ("Flight Airline".equals(currentUserRole)) {
            if (!"Flight".equalsIgnoreCase(activityType)) {
                throw new IllegalArgumentException("Flight Airline can only create Flight activities");
            }
            // TODO: Add validation for maskapai sendiri if needed (requires additional data)
        } else if ("Accommodation Owner".equals(currentUserRole)) {
            if (!"Accommodation".equalsIgnoreCase(activityType)) {
                throw new IllegalArgumentException("Accommodation Owner can only create Accommodation activities");
            }
        } else if ("Rental Vendor".equals(currentUserRole)) {
            if (!"Vehicle Rental".equalsIgnoreCase(activityType)) {
                throw new IllegalArgumentException("Rental Vendor can only create Vehicle Rental activities");
            }
        }
        // Tour Package Vendor and Superadmin can create any type
        
        // Generate Activity ID: ACT-YYYYMMDD-XXX
        String activityId = generateActivityId();
        
        // Create Activity
        Activity activity = Activity.builder()
                .id(activityId)
                .activityName(requestDTO.getActivityName())
                .activityItem(requestDTO.getActivityItem())
                .capacity(requestDTO.getCapacity())
                .price(requestDTO.getPrice())
                .activityType(requestDTO.getActivityType())
                .startDate(requestDTO.getStartDate())
                .endDate(requestDTO.getEndDate())
                .startLocation(requestDTO.getStartLocation())
                .endLocation(requestDTO.getEndLocation())
                .createdBy(userDetails.getId())
                .isDeleted(false)
                .build();
        
        Activity savedActivity = activityDb.save(activity);
        
        return ActivityResponseDTO.builder()
                .id(savedActivity.getId())
                .activityName(savedActivity.getActivityName())
                .activityItem(savedActivity.getActivityItem())
                .capacity(savedActivity.getCapacity())
                .price(savedActivity.getPrice())
                .activityType(savedActivity.getActivityType())
                .startDate(savedActivity.getStartDate())
                .endDate(savedActivity.getEndDate())
                .startLocation(savedActivity.getStartLocation())
                .endLocation(savedActivity.getEndLocation())
                .createdBy(savedActivity.getCreatedBy() != null ? savedActivity.getCreatedBy().toString() : null)
                .build();
    }
    
    @Override
    public ActivityResponseDTO getActivityById(String id) {
        // Only return active activities (isDeleted = FALSE)
        Activity activity = activityDb.findByIdAndActive(id)
                .orElseThrow(() -> new IllegalArgumentException("Activity not found with id: " + id));
        
        return ActivityResponseDTO.builder()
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
                .createdBy(activity.getCreatedBy() != null ? activity.getCreatedBy().toString() : null)
                .build();
    }
    
    private String generateActivityId() {
        // Format: ACT-YYYYMMDD-XXX
        LocalDateTime now = LocalDateTime.now();
        String dateStr = now.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // Count activities created on the same date (YYYYMMDD)
        Long count = activityDb.countByDatePattern(dateStr);
        String sequentialNumber = String.format("%03d", count + 1);
        
        return "ACT-" + dateStr + "-" + sequentialNumber;
    }
    
    @Override
    @Transactional
    public ActivityResponseDTO updateActivity(String activityId, UpdateActivityRequestDTO requestDTO) {
        // Get current user from SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
        String currentUserRole = userDetails.getRole();
        UUID currentUserId = userDetails.getId();
        
        // Find activity
        Activity activity = activityDb.findById(activityId)
                .orElseThrow(() -> new IllegalArgumentException("Activity not found with id: " + activityId));
        
        // Check if activity is deleted
        if (activity.getIsDeleted()) {
            throw new IllegalArgumentException("Cannot update deleted activity");
        }
        
        // RBAC: Only creator or Superadmin can update
        if (!"Superadmin".equals(currentUserRole) && !activity.getCreatedBy().equals(currentUserId)) {
            throw new IllegalArgumentException("Only activity creator can update this activity");
        }
        
        // Validate price and capacity
        if (requestDTO.getPrice() != null && requestDTO.getPrice() <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0");
        }
        
        if (requestDTO.getCapacity() != null && requestDTO.getCapacity() <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0");
        }
        
        // Validate dates if provided
        LocalDateTime newStartDate = requestDTO.getStartDate() != null ? requestDTO.getStartDate() : activity.getStartDate();
        LocalDateTime newEndDate = requestDTO.getEndDate() != null ? requestDTO.getEndDate() : activity.getEndDate();
        
        if (!newEndDate.isAfter(newStartDate)) {
            throw new IllegalArgumentException("End date must be after start date");
        }
        
        if (newStartDate.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Start date cannot be in the past");
        }
        
        // Check if activity has ANY OrderedActivities (fulfilled or not)
        List<OrderedQuantity> existingOQs = orderedQuantityDb.findByActivityIdNotDeleted(activityId);
        if (!existingOQs.isEmpty()) {
            throw new IllegalArgumentException("Cannot update activity that has ordered activities");
        }
        
        // Validate Accommodation: startLocation and endLocation must be the same
        String finalActivityType = activity.getActivityType() != null ? activity.getActivityType() : activity.getActivityType();
        String finalStartLocation = requestDTO.getStartLocation() != null ? requestDTO.getStartLocation() : activity.getStartLocation();
        String finalEndLocation = requestDTO.getEndLocation() != null ? requestDTO.getEndLocation() : activity.getEndLocation();
        
        if ("Accommodation".equals(finalActivityType)) {
            if (!finalStartLocation.equals(finalEndLocation)) {
                throw new IllegalArgumentException("For Accommodation activity type, start location and end location must be the same");
            }
        }
        
        // Update fields
        if (requestDTO.getActivityName() != null && !requestDTO.getActivityName().trim().isEmpty()) {
            activity.setActivityName(requestDTO.getActivityName());
        }
        
        if (requestDTO.getPrice() != null) {
            activity.setPrice(requestDTO.getPrice());
        }
        
        if (requestDTO.getStartDate() != null) {
            activity.setStartDate(requestDTO.getStartDate());
        }
        
        if (requestDTO.getEndDate() != null) {
            activity.setEndDate(requestDTO.getEndDate());
        }
        
        if (requestDTO.getActivityItem() != null && !requestDTO.getActivityItem().trim().isEmpty()) {
            activity.setActivityItem(requestDTO.getActivityItem());
        }
        
        if (requestDTO.getStartLocation() != null && !requestDTO.getStartLocation().trim().isEmpty()) {
            activity.setStartLocation(requestDTO.getStartLocation());
        }
        
        if (requestDTO.getEndLocation() != null && !requestDTO.getEndLocation().trim().isEmpty()) {
            activity.setEndLocation(requestDTO.getEndLocation());
        }
        
        if (requestDTO.getCapacity() != null) {
            activity.setCapacity(requestDTO.getCapacity());
        }
        
        // Note: ActivityType is immutable, cannot be updated
        
        Activity updatedActivity = activityDb.save(activity);
        
        return ActivityResponseDTO.builder()
                .id(updatedActivity.getId())
                .activityName(updatedActivity.getActivityName())
                .activityItem(updatedActivity.getActivityItem())
                .capacity(updatedActivity.getCapacity())
                .price(updatedActivity.getPrice())
                .activityType(updatedActivity.getActivityType())
                .startDate(updatedActivity.getStartDate())
                .endDate(updatedActivity.getEndDate())
                .startLocation(updatedActivity.getStartLocation())
                .endLocation(updatedActivity.getEndLocation())
                .createdBy(updatedActivity.getCreatedBy() != null ? updatedActivity.getCreatedBy().toString() : null)
                .build();
    }
    
    @Override
    @Transactional
    public void deleteActivity(String activityId) {
        // Get current user from SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
        String currentUserRole = userDetails.getRole();
        UUID currentUserId = userDetails.getId();
        
        // Find activity
        Activity activity = activityDb.findById(activityId)
                .orElseThrow(() -> new IllegalArgumentException("Activity not found with id: " + activityId));
        
        // Check if already deleted
        if (activity.getIsDeleted()) {
            throw new IllegalArgumentException("Activity is already deleted");
        }
        
        // RBAC: Only creator or Superadmin can delete
        if (!"Superadmin".equals(currentUserRole) && !activity.getCreatedBy().equals(currentUserId)) {
            throw new IllegalArgumentException("Only activity creator can delete this activity");
        }
        
        // Get all related OrderedQuantities (non-deleted)
        List<OrderedQuantity> relatedOQs = orderedQuantityDb.findByActivityIdNotDeleted(activityId);
        
        // NEW VALIDATION: Cannot delete if there are any non-deleted OrderedQuantities
        if (!relatedOQs.isEmpty()) {
            throw new IllegalArgumentException("Cannot delete activity that has ordered activities");
        }
        
        // Check if any OrderedQuantity belongs to a Processed package (keeping existing validation)
        for (OrderedQuantity oq : relatedOQs) {
            Plan plan = oq.getPlan();
            if (plan != null && plan.getPackageEntity() != null) {
                if ("Processed".equals(plan.getPackageEntity().getStatus())) {
                    throw new IllegalArgumentException("Cannot delete activity from processed package");
                }
            }
        }
        
        // Soft delete activity
        activity.setIsDeleted(true);
        activityDb.save(activity);
        
        // Cascade soft delete to OrderedQuantities and update Plan/Package
        for (OrderedQuantity oq : relatedOQs) {
            Plan plan = oq.getPlan();
            
            // Calculate price to subtract
            Long priceToSubtract = oq.getPrice() * oq.getOrderedQuota();
            
            // Soft delete OrderedQuantity
            oq.setDeleted(true);
            orderedQuantityDb.save(oq);
            
            // Update Plan price and status
            if (plan != null) {
                Long currentPlanPrice = plan.getPrice() != null ? plan.getPrice() : 0L;
                plan.setPrice(currentPlanPrice - priceToSubtract);
                
                // Recalculate Plan status based on remaining OrderedQuantities
                Integer totalOrderedQuota = orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId());
                if (totalOrderedQuota >= plan.getPackageEntity().getQuota()) {
                    plan.setStatus("Fulfilled");
                } else {
                    plan.setStatus("Pending");
                }
                planDb.save(plan);
                
                // Update Package price
                Package packageEntity = plan.getPackageEntity();
                if (packageEntity != null) {
                    Long totalPackagePrice = packageEntity.getListPlan().stream()
                            .filter(p -> p.getStatus() != null && !"Deleted".equals(p.getStatus()))
                            .mapToLong(p -> p.getPrice() != null ? p.getPrice() : 0L)
                            .sum();
                    packageEntity.setPrice(totalPackagePrice);
                    packageDb.save(packageEntity);
                }
            }
        }
    }
}