package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.Package;
import apap.ti._5.tour_package_2306219575_be.model.Plan;
import apap.ti._5.tour_package_2306219575_be.model.OrderedQuantity;
import apap.ti._5.tour_package_2306219575_be.repository.PackageDb;
import apap.ti._5.tour_package_2306219575_be.repository.PlanDb;
import apap.ti._5.tour_package_2306219575_be.restdto.request.plan.CreatePlanRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.plan.UpdatePlanRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.CreatePlanResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.PlanDetailResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.PlanListResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.orderedquantity.OrderedQuantityResponseDTO;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlanRestServiceImpl implements PlanRestService {

    @Autowired
    private PlanDb planDb;

    @Autowired
    private PackageDb packageDb;


    @Override
    @Transactional
    public CreatePlanResponseDTO createPlan(String packageId, CreatePlanRequestDTO requestDTO) {
        // Validasi package exists dan tidak deleted
        Package packageEntity = packageDb.findByIdNotDeleted(packageId)
                .orElseThrow(() -> new IllegalArgumentException("Package not found with id: " + packageId));

        // Validasi package status harus Pending
        if (!"Pending".equals(packageEntity.getStatus())) {
            throw new IllegalArgumentException("Only packages with status 'Pending' can add new plans");
        }

        // Validasi input tidak boleh null atau kosong
        if (requestDTO.getPlanName() == null || requestDTO.getPlanName().trim().isEmpty()) {
            throw new IllegalArgumentException("Plan name is required");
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

        // Validasi: End Date tidak boleh lebih awal dari Start Date
        if (requestDTO.getEndDate().isBefore(requestDTO.getStartDate())) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }

        // Validasi: Start Date tidak boleh lebih awal dari Start Date package
        if (requestDTO.getStartDate().isBefore(packageEntity.getStartDate())) {
            throw new IllegalArgumentException("Plan start date cannot be before package start date");
        }

        // Validasi: End Date tidak boleh lebih akhir dari End Date package
        if (requestDTO.getEndDate().isAfter(packageEntity.getEndDate())) {
            throw new IllegalArgumentException("Plan end date cannot be after package end date");
        }

        // Validasi: Jika Activity Type adalah Accommodation, Start Location dan End Location harus sama
        if ("Accommodation".equalsIgnoreCase(requestDTO.getActivityType())) {
            if (!requestDTO.getStartLocation().equals(requestDTO.getEndLocation())) {
                throw new IllegalArgumentException("For Accommodation activity type, start location and end location must be the same");
            }
        }

        // Create new plan
        Plan newPlan = Plan.builder()
                .packageEntity(packageEntity)
                .planName(requestDTO.getPlanName())
                .activityType(requestDTO.getActivityType())
                .startDate(requestDTO.getStartDate())
                .endDate(requestDTO.getEndDate())
                .startLocation(requestDTO.getStartLocation())
                .endLocation(requestDTO.getEndLocation())
                .status("Unfulfilled")
                .price(0L)
                .build();

        Plan savedPlan = planDb.save(newPlan);

        // Convert to DTO to avoid circular reference
        return CreatePlanResponseDTO.builder()
                .id(savedPlan.getId())
                .planName(savedPlan.getPlanName())
                .activityType(savedPlan.getActivityType())
                .price(savedPlan.getPrice())
                .startDate(savedPlan.getStartDate())
                .endDate(savedPlan.getEndDate())
                .startLocation(savedPlan.getStartLocation())
                .endLocation(savedPlan.getEndLocation())
                .status(savedPlan.getStatus())
                .packageId(packageEntity.getId())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlanListResponseDTO> getPlansByPackageId(String packageId) {
        // Validasi package exists dan tidak deleted
        Package packageEntity = packageDb.findByIdNotDeleted(packageId)
                .orElseThrow(() -> new IllegalArgumentException("Package not found with id: " + packageId));

        // Get all plans for this package yang tidak deleted
        List<Plan> plans = planDb.findByPackageIdNotDeleted(packageId);

        // Convert to DTO
        return plans.stream()
                .map(this::convertToPlanListResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PlanDetailResponseDTO getPlanById(UUID planId) {
        Plan plan = planDb.findByIdNotDeleted(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found with id: " + planId));

        return convertToPlanDetailResponseDTO(plan);
    }

    @Override
    @Transactional(readOnly = true)
    public PlanDetailResponseDTO getPlanForEdit(UUID planId) {
        Plan plan = planDb.findByIdNotDeleted(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found with id: " + planId));

        return convertToPlanDetailResponseDTO(plan);
    }

    @Override
    @Transactional
    public PlanDetailResponseDTO updatePlan(UUID planId, UpdatePlanRequestDTO requestDTO) {
        // Get plan yang tidak deleted
        Plan plan = planDb.findByIdNotDeleted(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found with id: " + planId));

        // Validasi package exists dan tidak deleted
        Package packageEntity = packageDb.findByIdNotDeleted(plan.getPackageEntity().getId())
                .orElseThrow(() -> new IllegalArgumentException("Package not found"));

        // Validasi package status harus Pending
        if (!"Pending".equals(packageEntity.getStatus())) {
            throw new IllegalArgumentException("Only plans in packages with status 'Pending' can be updated");
        }

        // Validasi plan tidak boleh memiliki OrderedQuantity
        if (plan.getOrderedQuantities() != null && !plan.getOrderedQuantities().isEmpty()) {
            throw new IllegalArgumentException("Cannot update plan that has ordered quantities");
        }

        // Validasi input tidak boleh null atau kosong
        if (requestDTO.getPlanName() == null || requestDTO.getPlanName().trim().isEmpty()) {
            throw new IllegalArgumentException("Plan name is required");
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

        // Validasi: End Date tidak boleh lebih awal dari Start Date
        if (requestDTO.getEndDate().isBefore(requestDTO.getStartDate())) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }

        // Validasi: Start Date tidak boleh lebih awal dari Start Date package
        if (requestDTO.getStartDate().isBefore(packageEntity.getStartDate())) {
            throw new IllegalArgumentException("Plan start date cannot be before package start date");
        }

        // Validasi: End Date tidak boleh lebih akhir dari End Date package
        if (requestDTO.getEndDate().isAfter(packageEntity.getEndDate())) {
            throw new IllegalArgumentException("Plan end date cannot be after package end date");
        }

        // Validasi: Jika Activity Type adalah Accommodation, Start Location dan End Location harus sama
        if ("Accommodation".equalsIgnoreCase(plan.getActivityType())) {
            if (!requestDTO.getStartLocation().equals(requestDTO.getEndLocation())) {
                throw new IllegalArgumentException("For Accommodation activity type, start location and end location must be the same");
            }
        }

        // Update plan
        plan.setPlanName(requestDTO.getPlanName());
        plan.setStartDate(requestDTO.getStartDate());
        plan.setEndDate(requestDTO.getEndDate());
        plan.setStartLocation(requestDTO.getStartLocation());
        plan.setEndLocation(requestDTO.getEndLocation());

        Plan updatedPlan = planDb.save(plan);

        return convertToPlanDetailResponseDTO(updatedPlan);
    }

    @Override
    @Transactional
    public PlanDetailResponseDTO deletePlan(UUID planId) {
        // Get plan yang tidak deleted
        Plan plan = planDb.findByIdNotDeleted(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found with id: " + planId));

        // Validasi package exists dan tidak deleted
        Package packageEntity = packageDb.findByIdNotDeleted(plan.getPackageEntity().getId())
                .orElseThrow(() -> new IllegalArgumentException("Package not found"));

        // Validasi package status harus Pending
        if (!"Pending".equals(packageEntity.getStatus())) {
            throw new IllegalArgumentException("Only plans in packages with status 'Pending' can be deleted");
        }
        packageEntity.getListPlan().remove(plan);
        Package savedPackage = packageDb.save(packageEntity);

        // Soft delete - ubah status menjadi Deleted
        plan.setStatus("Deleted");
        Plan deletedPlan = planDb.save(plan);

        return convertToPlanDetailResponseDTO(deletedPlan);
    }

    private PlanListResponseDTO convertToPlanListResponseDTO(Plan plan) {
        // Count activities from OrderedQuantity
        Integer activitiesCount = 0;
        if (plan.getOrderedQuantities() != null) {
            activitiesCount = plan.getOrderedQuantities().size();
        }

        return PlanListResponseDTO.builder()
                .id(plan.getId())
                .planName(plan.getPlanName())
                .activityType(plan.getActivityType())
                .price(plan.getPrice())
                .startDate(plan.getStartDate())
                .endDate(plan.getEndDate())
                .startLocation(plan.getStartLocation())
                .endLocation(plan.getEndLocation())
                .status(plan.getStatus())
                .activitiesCount(activitiesCount)
                .build();
    }

    private PlanDetailResponseDTO convertToPlanDetailResponseDTO(Plan plan) {
        // Convert OrderedQuantities to DTO
        List<OrderedQuantityResponseDTO> orderedQuantitiesDTO = null;
        if (plan.getOrderedQuantities() != null && !plan.getOrderedQuantities().isEmpty()) {
            orderedQuantitiesDTO = plan.getOrderedQuantities().stream()
                    .map(this::convertToOrderedQuantityResponseDTO)
                    .collect(Collectors.toList());
        }

        return PlanDetailResponseDTO.builder()
                .id(plan.getId())
                .planName(plan.getPlanName())
                .activityType(plan.getActivityType())
                .price(plan.getPrice())
                .startDate(plan.getStartDate())
                .endDate(plan.getEndDate())
                .startLocation(plan.getStartLocation())
                .endLocation(plan.getEndLocation())
                .status(plan.getStatus())
                .packageId(plan.getPackageEntity().getId())
                .packageName(plan.getPackageEntity().getPackageName())
                .orderedQuantities(orderedQuantitiesDTO)
                .build();
    }

    private OrderedQuantityResponseDTO convertToOrderedQuantityResponseDTO(OrderedQuantity orderedQuantity) {
        // Get activity details using ActivityRestService
        String activityId = orderedQuantity.getActivity().getId();
        
        // Calculate total
        Long total = orderedQuantity.getActivity().getPrice() * orderedQuantity.getOrderedQuota();

        return OrderedQuantityResponseDTO.builder()
                .id(orderedQuantity.getId())
                .activityName(orderedQuantity.getActivity().getActivityName())
                .activityId(orderedQuantity.getActivity().getId())
                .startDate(orderedQuantity.getActivity().getStartDate())
                .endDate(orderedQuantity.getActivity().getEndDate())
                .price(orderedQuantity.getActivity().getPrice())
                .quota(orderedQuantity.getActivity().getCapacity())
                .orderedQuota(orderedQuantity.getOrderedQuota())
                .total(total)
                .build();
    }
}