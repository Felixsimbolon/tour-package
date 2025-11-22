package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.Package;
import apap.ti._5.tour_package_2306219575_be.model.Plan;
import apap.ti._5.tour_package_2306219575_be.model.OrderedQuantity;
import apap.ti._5.tour_package_2306219575_be.repository.OrderedQuantityDb;
import apap.ti._5.tour_package_2306219575_be.repository.PackageDb;
import apap.ti._5.tour_package_2306219575_be.repository.PlanDb;
 import apap.ti._5.tour_package_2306219575_be.security.jwt.JwtUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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

    private final PlanDb planDb;
    private final PackageDb packageDb;
    private final OrderedQuantityDb orderedQuantityDb;

    public PlanRestServiceImpl(
            PlanDb planDb,
            PackageDb packageDb,
            OrderedQuantityDb orderedQuantityDb) {
        this.planDb = planDb;
        this.packageDb = packageDb;
        this.orderedQuantityDb = orderedQuantityDb;
    }


    @Override
    @Transactional
    public CreatePlanResponseDTO createPlan(String packageId, CreatePlanRequestDTO requestDTO) {
        // Get current user from SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
        String currentUserId = userDetails.getId().toString();
        String currentUserRole = userDetails.getRole();
        
        // Validasi package exists dan tidak deleted
        Package packageEntity = packageDb.findByIdNotDeleted(packageId)
                .orElseThrow(() -> new IllegalArgumentException("Package not found with id: " + packageId));
        
        // RBAC: Customer hanya bisa create plan di package sendiri
        if ("Customer".equals(currentUserRole)) {
            if (!currentUserId.equals(packageEntity.getUserId())) {
                throw new IllegalArgumentException("Customer can only create plans in their own packages");
            }
        }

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
        // Get current user from SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
        String currentUserId = userDetails.getId().toString();
        String currentUserRole = userDetails.getRole();
        
        // Validasi package exists dan tidak deleted
        Package packageEntity = packageDb.findByIdNotDeleted(packageId)
                .orElseThrow(() -> new IllegalArgumentException("Package not found with id: " + packageId));
        
        // RBAC: Customer hanya bisa lihat plans dari package sendiri
        if ("Customer".equals(currentUserRole)) {
            if (!packageEntity.getUserId().equals(currentUserId)) {
                throw new IllegalArgumentException("You are not authorized to view plans from this package");
            }
        }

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
        // Get current user from SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
        String currentUserId = userDetails.getId().toString();
        String currentUserRole = userDetails.getRole();
        
        Plan plan = planDb.findByIdNotDeleted(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found with id: " + planId));
        
        // Get package to check ownership
        Package packageEntity = plan.getPackageEntity();
        
        // RBAC: Customer hanya bisa lihat detail plan dari package sendiri
        if ("Customer".equals(currentUserRole)) {
            if (!packageEntity.getUserId().equals(currentUserId)) {
                throw new IllegalArgumentException("You are not authorized to view this plan");
            }
        }

        return convertToPlanDetailResponseDTO(plan);
    }

    @Override
    @Transactional(readOnly = true)
    public PlanDetailResponseDTO getPlanForEdit(UUID planId) {
        // Get current user from SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
        String currentUserId = userDetails.getId().toString();
        String currentUserRole = userDetails.getRole();
        
        Plan plan = planDb.findByIdNotDeleted(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found with id: " + planId));
        
        // Get package to check ownership
        Package packageEntity = plan.getPackageEntity();
        
        // RBAC: Customer hanya bisa edit plan dari package sendiri
        if ("Customer".equals(currentUserRole)) {
            if (!currentUserId.equals(packageEntity.getUserId())) {
                throw new IllegalArgumentException("Customer can only edit plans from their own packages");
            }
        }

        return convertToPlanDetailResponseDTO(plan);
    }

    @Override
    @Transactional
    public PlanDetailResponseDTO updatePlan(UUID planId, UpdatePlanRequestDTO requestDTO) {
        // Get current user from SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
        String currentUserId = userDetails.getId().toString();
        String currentUserRole = userDetails.getRole();
        
        // Get plan yang tidak deleted
        Plan plan = planDb.findByIdNotDeleted(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found with id: " + planId));

        // Validasi package exists dan tidak deleted
        Package packageEntity = packageDb.findByIdNotDeleted(plan.getPackageEntity().getId())
                .orElseThrow(() -> new IllegalArgumentException("Package not found"));
        
        // RBAC: Customer hanya bisa update plan dari package sendiri
        if ("Customer".equals(currentUserRole)) {
            if (!currentUserId.equals(packageEntity.getUserId())) {
                throw new IllegalArgumentException("Customer can only update plans from their own packages");
            }
        }

        // Validasi package status harus Pending
        if (!"Pending".equals(packageEntity.getStatus())) {
            throw new IllegalArgumentException("Only plans in packages with status 'Pending' can be updated");
        }
        
        // Validasi plan status harus Unfulfilled
        if (!"Unfulfilled".equals(plan.getStatus())) {
            throw new IllegalArgumentException("Only plans with status 'Unfulfilled' can be updated");
        }

        for (OrderedQuantity oq : plan.getOrderedQuantities()) {
            if (!oq.getDeleted()) {
                throw new IllegalArgumentException("Cannot update plan that has ordered quantities");
            }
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
        // Get current user from SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
        String currentUserId = userDetails.getId().toString();
        String currentUserRole = userDetails.getRole();
        
        // Get plan yang tidak deleted
        Plan plan = planDb.findByIdNotDeleted(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found with id: " + planId));

        // Validasi package exists dan tidak deleted
        Package packageEntity = packageDb.findByIdNotDeleted(plan.getPackageEntity().getId())
                .orElseThrow(() -> new IllegalArgumentException("Package not found"));
        
        // RBAC: Customer hanya bisa delete plan dari package sendiri
        if ("Customer".equals(currentUserRole)) {
            if (!currentUserId.equals(packageEntity.getUserId())) {
                throw new IllegalArgumentException("Customer can only delete plans from their own packages");
            }
        }

        // Validasi package status harus Pending
        if (!"Pending".equals(packageEntity.getStatus())) {
            throw new IllegalArgumentException("Only plans in packages with status 'Pending' can be deleted");
        }
        
      
        // 1. Get all ordered quantities for this plan (yang tidak deleted)
        List<OrderedQuantity> orderedQuantities = orderedQuantityDb.findByPlanIdNotDeleted(plan.getId());
        
        // 2. Soft delete each ordered quantity (TIDAK remove dari list)
        for (OrderedQuantity oq : orderedQuantities) {
            oq.setDeleted(true);
            orderedQuantityDb.save(oq);
        }
        
        // 3. Simpan harga plan sebelum di-reset untuk update package price
        Long planPrice = plan.getPrice() != null ? plan.getPrice() : 0L;
        
        // 4. Soft delete plan (TIDAK remove dari package list)
        plan.setStatus("Deleted");
        plan.setPrice(0L); // Reset price saat delete
        Plan deletedPlan = planDb.save(plan);
        
        // 5. Update package price (kurangi harga plan yang dihapus)
        updatePackagePriceAfterPlanDelete(packageEntity);

        return convertToPlanDetailResponseDTO(deletedPlan);
    }

    // Helper method untuk update package price setelah plan dihapus
    private void updatePackagePriceAfterPlanDelete(Package packageEntity) {
        // Ambil semua plan yang TIDAK deleted
        List<Plan> activePlans = planDb.findByPackageIdNotDeleted(packageEntity.getId());
        
        Long packageTotalPrice = 0L;
        for (Plan p : activePlans) {
            Long planPrice = p.getPrice() != null ? p.getPrice() : 0L;
            packageTotalPrice += planPrice;
        }
        
        packageEntity.setPrice(packageTotalPrice);
        packageDb.save(packageEntity);
    }

    // Update helper method untuk filter ordered quantities yang tidak deleted
        // Update convertToPlanDetailResponseDTO method
    private PlanDetailResponseDTO convertToPlanDetailResponseDTO(Plan plan) {
    // Convert OrderedQuantities to DTO (HANYA yang tidak deleted)
        List<OrderedQuantityResponseDTO> orderedQuantitiesDTO = null;
        if (plan.getOrderedQuantities() != null && !plan.getOrderedQuantities().isEmpty()) {
            orderedQuantitiesDTO = plan.getOrderedQuantities().stream()
                    .filter(oq -> !oq.getDeleted()) // Filter hanya yang tidak deleted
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
                .packageStatus(plan.getPackageEntity().getStatus())
                .packageStartDate(plan.getPackageEntity().getStartDate()) // NEW
                .packageEndDate(plan.getPackageEntity().getEndDate())     // NEW
                .orderedQuantities(orderedQuantitiesDTO)
                .build();
    }

    // Update helper method untuk count activities yang tidak deleted
    private PlanListResponseDTO convertToPlanListResponseDTO(Plan plan) {
        // Count activities from OrderedQuantity (HANYA yang tidak deleted)
        Integer activitiesCount = 0;
        if (plan.getOrderedQuantities() != null) {
            activitiesCount = (int) plan.getOrderedQuantities().stream()
                    .filter(oq -> !oq.getDeleted())
                    .count();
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

    private OrderedQuantityResponseDTO convertToOrderedQuantityResponseDTO(OrderedQuantity orderedQuantity) {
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
                .deleted(orderedQuantity.getDeleted())
                .total(total)
                .build();
    }
    // ...existing code...

    @Override
    @Transactional(readOnly = true)
    public CreatePlanResponseDTO getCreatePlanForm(String packageId) {
        // Get current user from SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
        String currentUserId = userDetails.getId().toString();
        String currentUserRole = userDetails.getRole();
        
        // Validasi package exists dan tidak deleted
        Package packageEntity = packageDb.findByIdNotDeleted(packageId)
                .orElseThrow(() -> new IllegalArgumentException("Package not found with id: " + packageId));
        
        // RBAC: Customer hanya bisa access create form untuk package sendiri
        if ("Customer".equals(currentUserRole)) {
            if (!currentUserId.equals(packageEntity.getUserId())) {
                throw new IllegalArgumentException("Customer can only create plans in their own packages");
            }
        }

        // Validasi package status harus Pending
        if (!"Pending".equals(packageEntity.getStatus())) {
            throw new IllegalArgumentException("Only packages with status 'Pending' can add new plans");
        }

        // Return form data dengan informasi package
        return CreatePlanResponseDTO.builder()
                .packageId(packageEntity.getId())
                .build();
    }

    // ...existing code...
}