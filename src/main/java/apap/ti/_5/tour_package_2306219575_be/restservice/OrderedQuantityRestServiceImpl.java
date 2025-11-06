package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.Activity;
import apap.ti._5.tour_package_2306219575_be.model.OrderedQuantity;
import apap.ti._5.tour_package_2306219575_be.model.Package;
import apap.ti._5.tour_package_2306219575_be.model.Plan;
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

@Service
public class OrderedQuantityRestServiceImpl implements OrderedQuantityRestService {

    @Autowired
    private OrderedQuantityDb orderedQuantityDb;

    @Autowired
    private PlanDb planDb;

    @Autowired
    private ActivityDb activityDb;

    @Autowired
    private PackageDb packageDb;

    @Override
    @Transactional
    public OrderedQuantityResponseDTO addOrderedQuantityToPlan(UUID planId, CreateOrderedQuantityRequestDTO requestDTO) {
        // 1. Validasi Plan exists dan tidak deleted
        Plan plan = planDb.findByIdNotDeleted(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found with id: " + planId));

        // 2. Validasi Package status harus Pending
        Package packageEntity = packageDb.findByIdNotDeleted(plan.getPackageEntity().getId())
                .orElseThrow(() -> new IllegalArgumentException("Package not found"));

        if (!"Pending".equals(packageEntity.getStatus())) {
            throw new IllegalArgumentException("Can only add activities to plans in packages with status 'Pending'");
        }

        // 3. Validasi Activity exists
        Activity activity = activityDb.findById(requestDTO.getActivityId())
                .orElseThrow(() -> new IllegalArgumentException("Activity not found with id: " + requestDTO.getActivityId()));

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

        // 8. Validasi Ordered Quota tidak boleh null atau <= 0
        if (requestDTO.getOrderedQuota() == null || requestDTO.getOrderedQuota() <= 0) {
            throw new IllegalArgumentException("Ordered quota must be greater than 0");
        }

        // 9. Validasi Ordered Quota tidak melebihi Activity Quota (Capacity)
        if (requestDTO.getOrderedQuota() > activity.getCapacity()) {
            throw new IllegalArgumentException(
                String.format("Ordered quota (%d) exceeds activity quota/capacity (%d)", 
                    requestDTO.getOrderedQuota(), activity.getCapacity())
            );
        }

        // 10. Validasi total Ordered Quantity tidak melebihi Quota Package
        Integer currentTotalOrderedQuota = orderedQuantityDb.sumOrderedQuotaByPackageId(packageEntity.getId());
        Integer newTotalOrderedQuota = currentTotalOrderedQuota + requestDTO.getOrderedQuota();

        if (newTotalOrderedQuota > packageEntity.getQuota()) {
            throw new IllegalArgumentException(
                String.format("Total ordered quota (%d) would exceed package quota (%d). Current total: %d", 
                    newTotalOrderedQuota, packageEntity.getQuota(), currentTotalOrderedQuota)
            );
        }

        // 11. Create OrderedQuantity
        OrderedQuantity orderedQuantity = OrderedQuantity.builder()
                .plan(plan)
                .activity(activity)
                .orderedQuota(requestDTO.getOrderedQuota())
                .quota(activity.getCapacity()) // Copy quota dari Activity
                .deleted(false)
                .build();

        OrderedQuantity savedOrderedQuantity = orderedQuantityDb.save(orderedQuantity);

        // 12. Update Plan price (tambahkan harga activity * ordered quota)
        Long additionalPrice = activity.getPrice() * requestDTO.getOrderedQuota();
        plan.setPrice(plan.getPrice() + additionalPrice);

        // 13. Update Plan status berdasarkan total ordered quota
        updatePlanStatus(plan, packageEntity);

        planDb.save(plan);

        // 14. Update Package price
        updatePackagePrice(packageEntity);

        // 15. Convert to response DTO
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
                .build();
    }

    @Override
    @Transactional
    public OrderedQuantityResponseDTO updateOrderedQuantity(UUID orderedQuantityId, UpdateOrderedQuantityRequestDTO requestDTO) {
        // 1. Validasi OrderedQuantity exists dan tidak deleted
        OrderedQuantity orderedQuantity = orderedQuantityDb.findByIdNotDeleted(orderedQuantityId)
                .orElseThrow(() -> new IllegalArgumentException("Ordered quantity not found with id: " + orderedQuantityId));

        Plan plan = orderedQuantity.getPlan();
        Activity activity = orderedQuantity.getActivity();
        Package packageEntity = plan.getPackageEntity();

        // 2. Validasi Package status harus Pending
        if (!"Pending".equals(packageEntity.getStatus())) {
            throw new IllegalArgumentException("Can only edit ordered quantities in packages with status 'Pending'");
        }

        // 3. Validasi Ordered Quota tidak boleh null atau <= 0
        if (requestDTO.getOrderedQuota() == null || requestDTO.getOrderedQuota() <= 0) {
            throw new IllegalArgumentException("Ordered quota must be greater than 0");
        }

        // 4. Validasi Ordered Quota tidak melebihi quota (Activity Capacity)
        if (requestDTO.getOrderedQuota() > orderedQuantity.getQuota()) {
            throw new IllegalArgumentException(
                String.format("Ordered quota (%d) exceeds activity quota/capacity (%d)", 
                    requestDTO.getOrderedQuota(), orderedQuantity.getQuota())
            );
        }

        // 5. Validasi total Ordered Quantity tidak melebihi Quota Package
        Integer currentTotalOrderedQuota = orderedQuantityDb.sumOrderedQuotaByPackageId(packageEntity.getId());
        Integer oldOrderedQuota = orderedQuantity.getOrderedQuota();
        Integer newTotalOrderedQuota = currentTotalOrderedQuota - oldOrderedQuota + requestDTO.getOrderedQuota();

        if (newTotalOrderedQuota > packageEntity.getQuota()) {
            throw new IllegalArgumentException(
                String.format("Total ordered quota (%d) would exceed package quota (%d). Current total: %d", 
                    newTotalOrderedQuota, packageEntity.getQuota(), currentTotalOrderedQuota)
            );
        }

        // 6. Update Plan price (kurangi harga lama, tambah harga baru)
        Long oldPrice = activity.getPrice() * oldOrderedQuota;
        Long newPrice = activity.getPrice() * requestDTO.getOrderedQuota();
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
        Long total = activity.getPrice() * updatedOrderedQuantity.getOrderedQuota();

        return OrderedQuantityResponseDTO.builder()
                .id(updatedOrderedQuantity.getId())
                .activityId(activity.getId())
                .activityName(activity.getActivityName())
                .startDate(activity.getStartDate())
                .endDate(activity.getEndDate())
                .price(activity.getPrice())
                .quota(updatedOrderedQuantity.getQuota())
                .orderedQuota(updatedOrderedQuantity.getOrderedQuota())
                .total(total)
                .build();
    }

    @Override
    @Transactional
    public void deleteOrderedQuantity(UUID orderedQuantityId) {
        // 1. Validasi OrderedQuantity exists dan tidak deleted
        OrderedQuantity orderedQuantity = orderedQuantityDb.findByIdNotDeleted(orderedQuantityId)
                .orElseThrow(() -> new IllegalArgumentException("Ordered quantity not found with id: " + orderedQuantityId));

        Plan plan = orderedQuantity.getPlan();
        Activity activity = orderedQuantity.getActivity();
        Package packageEntity = plan.getPackageEntity();

        // 2. Validasi Package status harus Pending
        if (!"Pending".equals(packageEntity.getStatus())) {
            throw new IllegalArgumentException("Can only delete ordered quantities in packages with status 'Pending'");
        }

        // 3. Update Plan price (kurangi harga)
        Long priceToRemove = activity.getPrice() * orderedQuantity.getOrderedQuota();
        plan.setPrice(plan.getPrice() - priceToRemove);

        // 4. Soft delete OrderedQuantity
        orderedQuantity.setDeleted(true);
        orderedQuantityDb.save(orderedQuantity);

        // 5. Update Plan status
        updatePlanStatus(plan, packageEntity);
        planDb.save(plan);

        // 6. Update Package price
        updatePackagePrice(packageEntity);
    }

    // Helper method to update plan status
    private void updatePlanStatus(Plan plan, Package packageEntity) {
        Integer planTotalOrderedQuota = orderedQuantityDb.sumOrderedQuotaByPlanId(plan.getId());
        
        if (planTotalOrderedQuota >= packageEntity.getQuota()) {
            plan.setStatus("Fulfilled");
        } else {
            plan.setStatus("Unfulfilled");
        }
    }

    // Helper method to update package price
    private void updatePackagePrice(Package packageEntity) {
        List<Plan> allPlans = planDb.findByPackageIdNotDeleted(packageEntity.getId());
        Long packageTotalPrice = 0L;
        
        for (Plan p : allPlans) {
            packageTotalPrice += p.getPrice();
        }
        
        packageEntity.setPrice(packageTotalPrice);
        packageDb.save(packageEntity);
    }
}