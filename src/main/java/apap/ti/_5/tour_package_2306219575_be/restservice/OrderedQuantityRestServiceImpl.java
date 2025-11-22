package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.Activity;
import apap.ti._5.tour_package_2306219575_be.model.OrderedQuantity;
import apap.ti._5.tour_package_2306219575_be.model.Package;
import apap.ti._5.tour_package_2306219575_be.model.Plan;
import apap.ti._5.tour_package_2306219575_be.security.jwt.JwtUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import apap.ti._5.tour_package_2306219575_be.repository.ActivityDb;
import apap.ti._5.tour_package_2306219575_be.repository.OrderedQuantityDb;
import apap.ti._5.tour_package_2306219575_be.repository.PackageDb;
import apap.ti._5.tour_package_2306219575_be.repository.PlanDb;
import apap.ti._5.tour_package_2306219575_be.restdto.request.orderedactivity.CreateOrderedQuantityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.orderedactivity.UpdateOrderedQuantityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.orderedquantity.OrderedQuantityResponseDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderedQuantityRestServiceImpl implements OrderedQuantityRestService {

    private final OrderedQuantityDb orderedQuantityDb;
    private final PlanDb planDb;
    private final ActivityDb activityDb;
    private final PackageDb packageDb;

    public OrderedQuantityRestServiceImpl(
            OrderedQuantityDb orderedQuantityDb,
            PlanDb planDb,
            ActivityDb activityDb,
            PackageDb packageDb) {
        this.orderedQuantityDb = orderedQuantityDb;
        this.planDb = planDb;
        this.activityDb = activityDb;
        this.packageDb = packageDb;
    }

    @Override
    @Transactional
    public OrderedQuantityResponseDTO addOrderedQuantityToPlan(CreateOrderedQuantityRequestDTO requestDTO) {
        // Get current user from SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
        String currentUserId = userDetails.getId().toString();
        String currentUserRole = userDetails.getRole();
        
        // 0. Validasi request DTO
        if (requestDTO.getPlanId() == null) {
            throw new IllegalArgumentException("Plan ID is required");
        }
        if (requestDTO.getActivityId() == null) {
            throw new IllegalArgumentException("Activity ID is required");
        }
        if (requestDTO.getOrderedQuota() == null || requestDTO.getOrderedQuota() < 0) {
            throw new IllegalArgumentException("Ordered quota must be greater than or equal to 0");
        }

        // 1. Validasi Plan exists dan tidak deleted
        Plan plan = planDb.findByIdNotDeleted(requestDTO.getPlanId())
                .orElseThrow(() -> new IllegalArgumentException("Plan not found with id: " + requestDTO.getPlanId()));
        
        // RBAC: Customer hanya bisa create OrderedActivities untuk package sendiri
        Package packageEntity = plan.getPackageEntity();
        if (packageEntity == null) {
            throw new IllegalArgumentException("Package not found for this plan");
        }
        
        if ("Customer".equals(currentUserRole)) {
            if (!packageEntity.getUserId().equals(currentUserId)) {
                throw new IllegalArgumentException("You are not authorized to add activities to this package");
            }
        }

        // 2. Validasi Package status harus Pending
        if (!"Pending".equals(packageEntity.getStatus())) {
            throw new IllegalArgumentException("Can only add activities to plans in packages with status 'Pending'");
        }

        // 3. Validasi Activity exists dan aktif (isDeleted = FALSE)
        Activity activity = activityDb.findById(requestDTO.getActivityId())
                .orElseThrow(() -> new IllegalArgumentException("Activity not found with id: " + requestDTO.getActivityId()));
        
        if (activity.getIsDeleted() != null && activity.getIsDeleted()) {
            throw new IllegalArgumentException("Cannot add deleted activity to plan");
        }

        // 4. Validasi ActivityType harus sama
        if (!plan.getActivityType().equals(activity.getActivityType())) {
            throw new IllegalArgumentException(
                String.format("Activity type mismatch. Plan requires '%s' but Activity has '%s'", 
                    plan.getActivityType(), activity.getActivityType())
            );
        }

        // 5. Validasi StartDate Activity >= StartDate Plan
        if (activity.getStartDate().isBefore(plan.getStartDate())) {
            throw new IllegalArgumentException(
                "Activity start date cannot be before plan start date"
            );
        }

        // 6. Validasi EndDate Activity <= EndDate Plan
        if (activity.getEndDate().isAfter(plan.getEndDate())) {
            throw new IllegalArgumentException(
                "Activity end date cannot be after plan end date"
            );
        }

        // 7. Validasi StartLocation dan EndLocation harus sama
        if (!plan.getStartLocation().equals(activity.getStartLocation())) {
            throw new IllegalArgumentException(
                String.format("Start location mismatch. Plan: '%s', Activity: '%s'", 
                    plan.getStartLocation(), activity.getStartLocation())
            );
        }

        if (!plan.getEndLocation().equals(activity.getEndLocation())) {
            throw new IllegalArgumentException(
                String.format("End location mismatch. Plan: '%s', Activity: '%s'", 
                    plan.getEndLocation(), activity.getEndLocation())
            );
        }

        // 8. Validasi Ordered Quota tidak melebihi Activity Capacity
        if (requestDTO.getOrderedQuota() > activity.getCapacity()) {
            throw new IllegalArgumentException(
                String.format("Ordered quota (%d) exceeds activity capacity (%d)", 
                    requestDTO.getOrderedQuota(), activity.getCapacity())
            );
        }

        // 9. NEW LOGIC: Validasi total Ordered Quantity di PLAN ini tidak melebihi Package Quota
        Integer currentPlanOrderedQuota = orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId());
        Integer newPlanOrderedQuota = currentPlanOrderedQuota + requestDTO.getOrderedQuota();

        if (newPlanOrderedQuota > packageEntity.getQuota()) {
            throw new IllegalArgumentException(
                String.format("Total ordered quota for this plan (%d) would exceed package quota (%d). Current plan total: %d", 
                    newPlanOrderedQuota, packageEntity.getQuota(), currentPlanOrderedQuota)
            );
        }

        // 10. Create OrderedQuantity
        OrderedQuantity orderedQuantity = OrderedQuantity.builder()
                .plan(plan)
                .activity(activity)
                .orderedQuota(requestDTO.getOrderedQuota())
                .quota(activity.getCapacity())
                .price(activity.getPrice())
                .startDate(activity.getStartDate())
                .endDate(activity.getEndDate())
                .deleted(false)
                .build();

        OrderedQuantity savedOrderedQuantity = orderedQuantityDb.save(orderedQuantity);

        // 11. Update Plan price (tambahkan harga activity * ordered quota)
        Long additionalPrice = activity.getPrice() * requestDTO.getOrderedQuota();
        Long currentPlanPrice = plan.getPrice() != null ? plan.getPrice() : 0L;
        plan.setPrice(currentPlanPrice + additionalPrice);
        
        // 12. Update Plan status (Fulfilled jika sum = package quota)
        updatePlanStatus(plan, packageEntity);
        planDb.save(plan);

        // 13. Update Package price
        updatePackagePrice(packageEntity);

        // 14. Convert to response DTO
        Long total = activity.getPrice() * savedOrderedQuantity.getOrderedQuota();

        return OrderedQuantityResponseDTO.builder()
                .id(savedOrderedQuantity.getId())
                .activityId(activity.getId())
                .activityName(activity.getActivityName())
                .startDate(activity.getStartDate())
                .endDate(activity.getEndDate())
                .price(activity.getPrice())
                .quota(savedOrderedQuantity.getQuota())
                .orderedQuota(savedOrderedQuantity.getOrderedQuota())
                .total(total)
                .deleted(savedOrderedQuantity.getDeleted())
                .build();
    }

    @Override
    @Transactional
    public OrderedQuantityResponseDTO updateOrderedQuantity(UUID orderedQuantityId, UpdateOrderedQuantityRequestDTO requestDTO) {
        // Get current user from SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
        String currentUserId = userDetails.getId().toString();
        String currentUserRole = userDetails.getRole();
        
        // 1. Validasi OrderedQuantity exists dan tidak deleted
        OrderedQuantity orderedQuantity = orderedQuantityDb.findByIdNotDeleted(orderedQuantityId)
                .orElseThrow(() -> new IllegalArgumentException("Ordered quantity not found with id: " + orderedQuantityId));

        Plan plan = orderedQuantity.getPlan();
        Activity activity = orderedQuantity.getActivity();
        Package packageEntity = plan.getPackageEntity();
        
        // RBAC: Customer hanya bisa update OrderedActivities dari package sendiri
        if ("Customer".equals(currentUserRole)) {
            if (!packageEntity.getUserId().equals(currentUserId)) {
                throw new IllegalArgumentException("You are not authorized to update activities from this package");
            }
        }

        // 2. Validasi Package status
        if (!"Pending".equals(packageEntity.getStatus())) {
            throw new IllegalArgumentException("Can only edit ordered quantities in packages with status 'Pending'");
        }

        // 2a. NEW: Validasi Plan status - bisa edit meskipun Fulfilled
        // Tidak ada validasi plan status, tetap bisa edit

        // 3. Validasi Ordered Quota tidak boleh null atau < 0
        if (requestDTO.getOrderedQuota() == null || requestDTO.getOrderedQuota() < 0) {
            throw new IllegalArgumentException("Ordered quota must be greater than or equal to 0");
        }

        // 4. Validasi Ordered Quota tidak melebihi quota (Activity Capacity)
        if (requestDTO.getOrderedQuota() > orderedQuantity.getQuota()) {
            throw new IllegalArgumentException(
                String.format("Ordered quota (%d) exceeds activity quota/capacity (%d)", 
                    requestDTO.getOrderedQuota(), orderedQuantity.getQuota())
            );
        }

        // 5. NEW LOGIC: Validasi total Ordered Quantity di PLAN ini tidak melebihi Package Quota
        Integer currentPlanOrderedQuota = orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId());
        Integer oldOrderedQuota = orderedQuantity.getOrderedQuota();
        Integer newPlanOrderedQuota = currentPlanOrderedQuota - oldOrderedQuota + requestDTO.getOrderedQuota();

        if (newPlanOrderedQuota > packageEntity.getQuota()) {
            throw new IllegalArgumentException(
                String.format("Total ordered quota for this plan (%d) would exceed package quota (%d). Current plan total: %d", 
                    newPlanOrderedQuota, packageEntity.getQuota(), currentPlanOrderedQuota)
            );
        }

        // 6. Update Plan price (kurangi harga lama, tambah harga baru)
        Long oldPrice = orderedQuantity.getPrice() * oldOrderedQuota;
        Long newPrice = orderedQuantity.getPrice() * requestDTO.getOrderedQuota();
        plan.setPrice(plan.getPrice() - oldPrice + newPrice);

        // 7. Update OrderedQuantity
        orderedQuantity.setOrderedQuota(requestDTO.getOrderedQuota());
        OrderedQuantity updatedOrderedQuantity = orderedQuantityDb.save(orderedQuantity);

        // 8. Update Plan status
        updatePlanStatus(plan, packageEntity);
        planDb.save(plan);

        // 9. Update Package price
        updatePackagePrice(packageEntity);

        // 10. Convert to response DTO
        Long total = updatedOrderedQuantity.getPrice() * updatedOrderedQuantity.getOrderedQuota();

        return OrderedQuantityResponseDTO.builder()
                .id(updatedOrderedQuantity.getId())
                .activityId(activity.getId())
                .activityName(activity.getActivityName())
                .startDate(updatedOrderedQuantity.getStartDate())
                .endDate(updatedOrderedQuantity.getEndDate())
                .price(updatedOrderedQuantity.getPrice())
                .quota(updatedOrderedQuantity.getQuota())
                .orderedQuota(updatedOrderedQuantity.getOrderedQuota())
                .total(total)
                .deleted(updatedOrderedQuantity.getDeleted())
                .build();
    }

    @Override
    @Transactional
    public void deleteOrderedQuantity(UUID orderedQuantityId) {
        // Get current user from SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
        String currentUserId = userDetails.getId().toString();
        String currentUserRole = userDetails.getRole();
        
        // 1. Validasi OrderedQuantity exists dan tidak deleted
        OrderedQuantity orderedQuantity = orderedQuantityDb.findByIdNotDeleted(orderedQuantityId)
                .orElseThrow(() -> new IllegalArgumentException("Ordered quantity not found with id: " + orderedQuantityId));

        Plan plan = orderedQuantity.getPlan();
        Package packageEntity = plan.getPackageEntity();
        
        // RBAC: Customer hanya bisa delete OrderedActivities dari package sendiri
        if ("Customer".equals(currentUserRole)) {
            if (!packageEntity.getUserId().equals(currentUserId)) {
                throw new IllegalArgumentException("You are not authorized to delete activities from this package");
            }
        }
        
        // Validasi: OrderedActivities hanya dapat dihapus jika Plan masih dalam status Pending
        if (!"Pending".equals(packageEntity.getStatus())) {
            throw new IllegalArgumentException("OrderedActivities can only be deleted if Plan status is Pending");
        }

        // 2. Validasi Package status
        if (!"Pending".equals(packageEntity.getStatus())) {
            throw new IllegalArgumentException("Can only delete ordered quantities in packages with status 'Pending'");
        }

        // 2a. NEW: Bisa delete meskipun Plan Fulfilled (akan berubah ke Unfulfilled)

        // 3. Simpan harga yang akan dihapus untuk komputasi
        Long priceToRemove = orderedQuantity.getPrice() * orderedQuantity.getOrderedQuota();
        
        // 4. Update Plan price (kurangi harga)
        plan.setPrice(plan.getPrice() - priceToRemove);

        // 5. Soft delete OrderedQuantity (TIDAK remove dari plan list)
        orderedQuantity.setDeleted(true);
        orderedQuantityDb.save(orderedQuantity);

        // 6. Update Plan status (akan berubah ke Unfulfilled jika total < package quota)
        updatePlanStatus(plan, packageEntity);
        planDb.save(plan);

        // 7. Update Package price
        updatePackagePrice(packageEntity);
    }

    // NEW METHOD: Update status satu Plan berdasarkan total OrderedQuota dalam Plan tersebut
    private void updatePlanStatus(Plan plan, Package packageEntity) {
        // Hitung total OrderedQuota dari Plan ini saja (yang tidak deleted)
        Integer planTotalOrderedQuota = orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId());
        
        // Tentukan status berdasarkan kondisi:
        // Jika total OrderedQuota PLAN == Package Quota, maka Plan = Fulfilled
        // Jika tidak, maka Plan = Unfulfilled
        if (planTotalOrderedQuota != null && planTotalOrderedQuota.equals(packageEntity.getQuota())) {
            plan.setStatus("Fulfilled");
        } else {
            plan.setStatus("Pending");
        }
    }

    // Helper method untuk hanya hitung price dari plan yang tidak deleted
    private void updatePackagePrice(Package packageEntity) {
        // Hanya ambil Plan yang TIDAK deleted
        List<Plan> activePlans = planDb.findByPackageIdNotDeleted(packageEntity.getId());
        Long packageTotalPrice = 0L;
        
        for (Plan p : activePlans) {
            Long planPrice = p.getPrice() != null ? p.getPrice() : 0L;
            packageTotalPrice += planPrice;
        }
        
        packageEntity.setPrice(packageTotalPrice);
        packageDb.save(packageEntity);
    }

    @Override
    public List<OrderedQuantityResponseDTO> getOrderedActivitiesByPlan(UUID planId) {
        // 1. Validasi Plan exists
        Plan plan = planDb.findByIdNotDeleted(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found with id: " + planId));

        // 2. Get all ordered quantities for this plan (not deleted)
        List<OrderedQuantity> orderedQuantities = orderedQuantityDb.findByPlanIdNotDeleted(planId);

        // 3. Convert to DTO
        return orderedQuantities.stream()
                .map(oq -> {
                    Long total = oq.getPrice() * oq.getOrderedQuota();
                    return OrderedQuantityResponseDTO.builder()
                            .id(oq.getId())
                            .activityId(oq.getActivity().getId())
                            .activityName(oq.getActivity().getActivityName())
                            .startDate(oq.getStartDate())
                            .endDate(oq.getEndDate())
                            .price(oq.getPrice())
                            .quota(oq.getQuota())
                            .orderedQuota(oq.getOrderedQuota())
                            .total(total)
                            .deleted(oq.getDeleted())
                            .build();
                })
                .collect(Collectors.toList());
    }
    // Add this method to OrderedQuantityRestServiceImpl.java

    @Override
    public OrderedQuantityResponseDTO getOrderedQuantityById(UUID orderedQuantityId) {
        // 1. Validasi OrderedQuantity exists dan tidak deleted
        OrderedQuantity orderedQuantity = orderedQuantityDb.findByIdNotDeleted(orderedQuantityId)
                .orElseThrow(() -> new IllegalArgumentException("Ordered quantity not found with id: " + orderedQuantityId));

        Activity activity = orderedQuantity.getActivity();
        
        // 2. Convert to DTO
        Long total = orderedQuantity.getPrice() * orderedQuantity.getOrderedQuota();

        return OrderedQuantityResponseDTO.builder()
                .id(orderedQuantity.getId())
                .activityId(activity.getId())
                .activityName(activity.getActivityName())
                .startDate(orderedQuantity.getStartDate())
                .endDate(orderedQuantity.getEndDate())
                .price(orderedQuantity.getPrice())
                .quota(orderedQuantity.getQuota())
                .orderedQuota(orderedQuantity.getOrderedQuota())
                .total(total)
                .deleted(orderedQuantity.getDeleted())
                .build();
    }
}