package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.Package;
import apap.ti._5.tour_package_2306219575_be.model.Plan;
import apap.ti._5.tour_package_2306219575_be.model.Activity;
import apap.ti._5.tour_package_2306219575_be.model.EndUser;
import apap.ti._5.tour_package_2306219575_be.model.OrderedQuantity;
import apap.ti._5.tour_package_2306219575_be.repository.ActivityDb;
import apap.ti._5.tour_package_2306219575_be.repository.OrderedQuantityDb;
import apap.ti._5.tour_package_2306219575_be.repository.PackageDb;
import apap.ti._5.tour_package_2306219575_be.repository.PlanDb;
import apap.ti._5.tour_package_2306219575_be.repository.UserDb;
import apap.ti._5.tour_package_2306219575_be.restdto.external.BillResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.ConfirmPaymentRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.CreatePackageRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.UpdatePackageRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.*;
import apap.ti._5.tour_package_2306219575_be.restdto.response.activity.ActivityResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.PackageDetailResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.PackageResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.ProcessPackageResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.PlanResponseDTO;
import apap.ti._5.tour_package_2306219575_be.security.jwt.JwtUserDetails;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PackageRestServiceImpl implements PackageRestService {

    private final PackageDb packageDb;
    private final PlanDb planDb;
    private final OrderedQuantityDb orderedQuantityDb;
    private final ActivityDb activityDb;
    private final ExternalApiService externalApiService;
    private final UserDb userDb;

    public PackageRestServiceImpl(
            PackageDb packageDb,
            PlanDb planDb,
            OrderedQuantityDb orderedQuantityDb,
            ActivityDb activityDb,
            ExternalApiService externalApiService,
            UserDb userDb) {
        this.packageDb = packageDb;
        this.planDb = planDb;
        this.orderedQuantityDb = orderedQuantityDb;
        this.activityDb = activityDb;
        this.externalApiService = externalApiService;
        this.userDb = userDb;
    }

    @Override
    @Transactional
    public Package createPackage(CreatePackageRequestDTO requestDTO) {
        // Get current user from SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
        String userId = userDetails.getId().toString();
        
        // Validasi input tidak boleh null
        if (requestDTO.getPackageName() == null || requestDTO.getPackageName().trim().isEmpty()) {
            throw new IllegalArgumentException("Package name is required");
        }
        
        if (requestDTO.getQuota() == null || requestDTO.getQuota() <= 0) {
            throw new IllegalArgumentException("Quota must be greater than 0");
        }
        
        
        if (requestDTO.getStartDate() == null) {
            throw new IllegalArgumentException("Start date is required");
        }
        
        if (requestDTO.getEndDate() == null) {
            throw new IllegalArgumentException("End date is required");
        }
        
        // Validasi startDate >= now
        if (requestDTO.getStartDate().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Start date must be in the future or present");
        }
        
        // Validasi startDate < endDate
        if (!requestDTO.getEndDate().isAfter(requestDTO.getStartDate())) {
            throw new IllegalArgumentException("End date must be after start date");
        }

        String packageId = generatePackageId(userId);

        Package newPackage = new Package();
        newPackage.setId(packageId);
        newPackage.setPackageName(requestDTO.getPackageName());
        newPackage.setUserId(userId);
        newPackage.setQuota(requestDTO.getQuota());
        newPackage.setStartDate(requestDTO.getStartDate());
        newPackage.setEndDate(requestDTO.getEndDate());
        newPackage.setStatus("Pending");
        newPackage.setPrice(0L);

        return packageDb.save(newPackage);
    }

    @Override
    @Transactional
    public List<PackageResponseDTO> getAllPackages() {
        // Get current user from SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
        String currentUserId = userDetails.getId().toString();
        String currentUserRole = userDetails.getRole();
        
        List<Package> packages;
        
        // RBAC Logic
        if ("Customer".equals(currentUserRole)) {
            // Customer: hanya lihat package sendiri + vendor/admin (semua selain Customer lain)
            packages = packageDb.findAllNotDeletedSortedByStartDate();
            packages = packages.stream()
                .filter(pkg -> pkg.getUserId().equals(currentUserId) || 
                               !isPackageCreatedByCustomer(pkg.getUserId()))
                .collect(Collectors.toList());
        } else {
            // Superadmin & Tour Package Vendor: lihat semua
            packages = packageDb.findAllNotDeletedSortedByStartDate();
        }
        
        if (packages.isEmpty()) {
            throw new IllegalArgumentException("No packages found");
        }
        
        // Sync payment status from billing service for current user
        syncPaymentStatusFromBilling(packages, currentUserId);
        
        return packages.stream()
                .map(this::convertToPackageResponseDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Sync payment status from billing service.
     * Gets bills for current user and updates package status to "Payment Confirmed" if bill is PAID.
     */
    private void syncPaymentStatusFromBilling(List<Package> packages, String currentUserId) {
        try {
            // Get bills for current logged-in user from billing service
            List<BillResponseDTO> bills = externalApiService.getCustomerBills();
            
            if (bills == null || bills.isEmpty()) {
                System.out.println("[PackageRestServiceImpl] No bills found for user, skipping sync");
                return;
            }
            
            // Create a map of serviceReferenceId -> bill status for TourPackage bills that are PAID
            Map<String, String> paidPackageIds = bills.stream()
                    .filter(bill -> "TourPackage".equals(bill.getServiceName()))
                    .filter(bill -> "PAID".equals(bill.getStatus()))
                    .collect(Collectors.toMap(
                            BillResponseDTO::getServiceReferenceId,
                            BillResponseDTO::getStatus,
                            (existing, replacement) -> existing // Keep first if duplicate
                    ));
            
            System.out.println("[PackageRestServiceImpl] Found " + paidPackageIds.size() + " PAID TourPackage bills");
            
            // Update packages that are "Waiting for Payment" but bill is already PAID
            for (Package pkg : packages) {
                if ("Waiting for Payment".equals(pkg.getStatus()) && 
                    paidPackageIds.containsKey(pkg.getId())) {
                    
                    System.out.println("[PackageRestServiceImpl] Syncing status for package: " + pkg.getId() + 
                                     " from 'Waiting for Payment' to 'Payment Confirmed'");
                    
                    pkg.setStatus("Payment Confirmed");
                    packageDb.save(pkg);
                }
            }
        } catch (Exception e) {
            // Log error but don't fail getAllPackages
            System.err.println("[PackageRestServiceImpl] Error syncing payment status: " + e.getMessage());
        }
    }
    
    /**
     * Helper method to check if package creator is a Customer
     * This is a simplified check - in production you might query UserDb
     */
    private boolean isPackageCreatedByCustomer(String userId) {
        // In a real implementation, you would query UserDb to check the role
        // For now, we'll assume non-UUID format userIds are from customers
        // This is a placeholder - adjust based on your actual user ID format
        EndUser user = userDb.findByIdNotDeleted(UUID.fromString(userId)).orElse(null);
        return user.getRole().getRoleName().equals("Customer");

    }

    @Override
    @Transactional(readOnly = true)
    public PackageDetailResponseDTO getPackageById(String id) {
        // Get current user from SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
        String currentUserId = userDetails.getId().toString();
        String currentUserRole = userDetails.getRole();
        
        Package packageEntity = packageDb.findByIdWithPlansNotDeleted(id)
                .orElseThrow(() -> new IllegalArgumentException("Package not found with id: " + id));
        
        // RBAC: Customer hanya bisa lihat package sendiri atau dari vendor/admin
        if ("Customer".equals(currentUserRole)) {
            if (!packageEntity.getUserId().equals(currentUserId) && 
                isPackageCreatedByCustomer(packageEntity.getUserId())) {
                throw new IllegalArgumentException("You are not authorized to view this package");
            }
        }
        
        return convertToPackageDetailResponseDTO(packageEntity);
    }

    @Override
    @Transactional
    public Package deletePackage(String id) {
        // Get current user from SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
        String currentUserId = userDetails.getId().toString();
        String currentUserRole = userDetails.getRole();
        
        Package pkg = packageDb.findByIdNotDeleted(id)
            .orElseThrow(() -> new IllegalArgumentException("Package not found with id: " + id));

        // RBAC: Customer hanya bisa delete package sendiri
        if ("Customer".equals(currentUserRole)) {
            if (!pkg.getUserId().equals(currentUserId)) {
                throw new IllegalArgumentException("You are not authorized to delete this package");
            }
        }
        
        // Validasi: hanya bisa delete jika status Pending
        if (!"Pending".equals(pkg.getStatus())) {
            throw new IllegalArgumentException("Only packages with status 'Pending' can be deleted");
        }

        // Soft delete cascade: Package -> Plans -> OrderedQuantities
        
        // 1. Get all plans in this package (yang tidak deleted)
        List<Plan> plans = planDb.findByPackageIdNotDeleted(pkg.getId());
        
        // 2. For each plan, soft delete all ordered quantities
        for (Plan plan : plans) {
            // Get all ordered quantities for this plan (yang tidak deleted)
            List<OrderedQuantity> orderedQuantities = orderedQuantityDb.findByPlanIdNotDeleted(plan.getId());
            
            // Soft delete each ordered quantity
            for (OrderedQuantity oq : orderedQuantities) {
                oq.setDeleted(true);
                orderedQuantityDb.save(oq);
            }
            
            // Soft delete the plan
            plan.setStatus("Deleted");
            plan.setPrice(0L);
            planDb.save(plan);
        }
        
        // 3. Soft delete the package
        pkg.setStatus("Deleted");
        pkg.setPrice(0L);
        return packageDb.save(pkg);
    }

    private String generatePackageId(String userId) {
        // Format: PKG-YYYYMMDD-XXX
        LocalDateTime now = LocalDateTime.now();
        String dateStr = now.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // Count packages created on the same date (YYYYMMDD)
        Long count = packageDb.countByDatePattern(dateStr);
        String sequentialNumber = String.format("%03d", count + 1);
        
        return "PKG-" + dateStr + "-" + sequentialNumber;
    }

    

    
    @Override
    @Transactional
    public Package updatePackage(String id, UpdatePackageRequestDTO requestDTO) {
        // Get current user from SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
        String currentUserId = userDetails.getId().toString();
        String currentUserRole = userDetails.getRole();
        
        // Validasi package exists
        Package packageEntity = packageDb.findByIdNotDeleted(id)
                .orElseThrow(() -> new IllegalArgumentException("Package not found with id: " + id));

        // RBAC: Customer hanya bisa update package sendiri
        if ("Customer".equals(currentUserRole)) {
            if (!packageEntity.getUserId().equals(currentUserId)) {
                throw new IllegalArgumentException("You are not authorized to update this package");
            }
        }

        // Validasi package status harus Pending
        if (!"Pending".equals(packageEntity.getStatus())) {
            throw new IllegalArgumentException("Only packages with status 'Pending' can be edited");
        }

        // Validasi: package tidak boleh punya plan yang aktif (non-deleted)
        for (Plan p : packageEntity.getListPlan()) {
            if (!"Deleted".equals(p.getStatus())) {
                throw new IllegalArgumentException("Cannot edit package that has associated plans");
            }
        }

        // Validasi input tidak boleh null
        if (requestDTO.getPackageName() == null || requestDTO.getPackageName().trim().isEmpty()) {
            throw new IllegalArgumentException("Package name is required");
        }

        if (requestDTO.getQuota() == null || requestDTO.getQuota() <= 0) {
            throw new IllegalArgumentException("Quota must be greater than 0");
        }

        if (requestDTO.getStartDate() == null) {
            throw new IllegalArgumentException("Start date is required");
        }

        if (requestDTO.getEndDate() == null) {
            throw new IllegalArgumentException("End date is required");
        }

        // Validasi startDate >= now
        if (requestDTO.getStartDate().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Start date must be in the future or present");
        }

        // Validasi end date tidak boleh lebih awal dari start date
        if (requestDTO.getEndDate().isBefore(requestDTO.getStartDate())) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }

        // Update package
        packageEntity.setPackageName(requestDTO.getPackageName());
        packageEntity.setQuota(requestDTO.getQuota());
        packageEntity.setStartDate(requestDTO.getStartDate());
        packageEntity.setEndDate(requestDTO.getEndDate());

        return packageDb.save(packageEntity);
    }
    @Override
    @Transactional
    public ProcessPackageResponseDTO processPackage(String packageId) {
        try {
            // 1. Validate package exists and not deleted
            Package packageEntity = packageDb.findByIdNotDeleted(packageId)
                    .orElseThrow(() -> new IllegalArgumentException("Package not found with id: " + packageId));

            // 2. Validate package status is not already Processed
            if ("Processed".equals(packageEntity.getStatus())) {
                throw new IllegalStateException("Package is already processed");
            }

            // 3. NEW VALIDATION: Validate ALL plans are fulfilled
            // Get all plans (not deleted)
            List<Plan> plans = planDb.findByPackageIdNotDeleted(packageId);
            
            if (plans == null || plans.isEmpty()) {
                throw new IllegalStateException("Package has no plans to process");
            }

            // Check if all plans are Fulfilled
            long fulfilledCount = plans.stream()
                    .filter(p -> "Fulfilled".equals(p.getStatus()))
                    .count();
            
            if (fulfilledCount != plans.size()) {
                long unfulfilledCount = plans.size() - fulfilledCount;
                throw new IllegalStateException(
                    String.format("Cannot process package because %d of %d plan(s) are not fulfilled. " +
                                "All plans must have ordered quota equal to package quota (%d) before processing.", 
                                unfulfilledCount, plans.size(), packageEntity.getQuota())
                );
            }

            // 4. Get all plans with ordered quantities (eager loading)
            List<Plan> plansWithOQ = planDb.findByPackageIdWithOrderedQuantities(packageId);

            // 5. Process each plan: reduce activity capacity
            for (Plan plan : plansWithOQ) {
                // Get ordered quantities for this plan
                List<OrderedQuantity> orderedQuantities = plan.getOrderedQuantities();
                
                if (orderedQuantities != null && !orderedQuantities.isEmpty()) {
                    for (OrderedQuantity oq : orderedQuantities) {
                        // Skip deleted ordered quantities
                        if (oq.getDeleted()) {
                            continue;
                        }
                        
                        // Get activity
                        Activity activity = oq.getActivity();
                        
                        if (activity == null) {
                            throw new IllegalStateException("Activity not found for OrderedQuantity: " + oq.getId());
                        }
                        
                        // Validate capacity
                        if (activity.getCapacity() < oq.getOrderedQuota()) {
                            throw new IllegalStateException(
                                String.format("Insufficient capacity for activity '%s'. Available: %d, Required: %d", 
                                    activity.getActivityName(), activity.getCapacity(), oq.getOrderedQuota())
                            );
                        }
                        
                        // Reduce activity capacity
                        activity.setCapacity(activity.getCapacity() - oq.getOrderedQuota());
                        activityDb.save(activity);
                    }
                }
            }

            // 6. Call external billing API to create bill
            BillResponseDTO billResponse = externalApiService.createBill(
                packageEntity.getUserId(),
                "TourPackage",
                packageEntity.getId(),
                BigDecimal.valueOf(packageEntity.getPrice()),
                "Process package: " + packageEntity.getPackageName()
            );

            if (billResponse == null) {
                throw new IllegalStateException("Failed to create bill. Please try again later.");
            }

            // 7. Update package status to "Waiting for Payment" and set billId
            packageEntity.setStatus("Waiting for Payment");
            packageEntity.setBillId(billResponse.getId());
            Package processedPackage = packageDb.save(packageEntity);

            // 8. Return response
            return ProcessPackageResponseDTO.builder()
                    .packageId(processedPackage.getId())
                    .packageName(processedPackage.getPackageName())
                    .status(processedPackage.getStatus())
                    .message(String.format("Package has been successfully processed. %d plan(s) processed with quota %d each. Bill created with ID: %s", 
                                        plans.size(), packageEntity.getQuota(), billResponse.getId()))
                    .build();
                    
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("An error occurred while processing package: " + e.getMessage(), e);
        }
    }
    //API UNTUK BILLING
    @Override
    @Transactional
    public Package confirmPayment(ConfirmPaymentRequestDTO requestDTO) {
        try {
            // 1. Find package by serviceReferenceId (package ID) and validate customerId
            String packageId = requestDTO.getServiceReferenceId();
            String customerId = requestDTO.getCustomerId();
            
            Package packageEntity = packageDb.findByIdNotDeleted(packageId)
                    .orElseThrow(() -> new IllegalArgumentException(
                        String.format("Package not found with id: %s", packageId)));
            
            // Validate that the package belongs to the customer
            if (!customerId.equals(packageEntity.getUserId())) {
                throw new IllegalArgumentException(
                    String.format("Package %s does not belong to customer %s", packageId, customerId));
            }

            // 2. Validate package status is "Waiting for Payment"
            if (!"Waiting for Payment".equals(packageEntity.getStatus())) {
                throw new IllegalStateException(
                    String.format("Package status must be 'Waiting for Payment'. Current status: %s", 
                                packageEntity.getStatus())
                );
            }

            // 3. Find customer and validate
            EndUser customer = userDb.findById(UUID.fromString(requestDTO.getCustomerId()))
                    .orElseThrow(() -> new IllegalArgumentException("Customer not found with id: " + requestDTO.getCustomerId()));

            // 4. Validate customer saldo
            if (customer.getSaldo() == null || customer.getSaldo() < packageEntity.getPrice()) {
                throw new IllegalStateException(
                    String.format("Insufficient balance. Required: %d, Available: %d", 
                                packageEntity.getPrice(), customer.getSaldo() != null ? customer.getSaldo() : 0L)
                );
            }

            // 5. Reduce customer saldo
            customer.setSaldo(customer.getSaldo() - packageEntity.getPrice());
            userDb.save(customer);

            // 6. Update package status to "Payment Confirmed"
            packageEntity.setStatus("Payment Confirmed");
            Package updatedPackage = packageDb.save(packageEntity);

            System.out.println("[PackageRestServiceImpl] Payment confirmed for package: " + updatedPackage.getId());
            System.out.println("[PackageRestServiceImpl] New status: " + updatedPackage.getStatus());
            System.out.println("[PackageRestServiceImpl] Customer " + customer.getId() + " saldo reduced by: " + packageEntity.getPrice());

            return updatedPackage;

        } catch (IllegalArgumentException | IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("An error occurred while confirming payment: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<PackageResponseDTO> getProcessedPackagesByUserId(String userId) {
        // Get all packages for the user that have been processed (have billId)
        // Exclude deleted and pending packages
        List<Package> packages = packageDb.findAll().stream()
                .filter(pkg -> userId.equals(pkg.getUserId()))
                .filter(pkg -> pkg.getBillId() != null)
                .filter(pkg -> !"Pending".equals(pkg.getStatus()))
                .collect(Collectors.toList());
        
        if (packages.isEmpty()) {
            throw new IllegalArgumentException("No processed packages found for user: " + userId);
        }
        
        return packages.stream()
                .map(this::convertToPackageResponseDTO)
                .collect(Collectors.toList());
    }

    // Helper methods
    private PackageResponseDTO convertToPackageResponseDTO(Package packageEntity) {
        return PackageResponseDTO.builder()
                .id(packageEntity.getId())
                .packageName(packageEntity.getPackageName())
                .userId(packageEntity.getUserId())
                .quota(packageEntity.getQuota())
                .startDate(packageEntity.getStartDate())
                .endDate(packageEntity.getEndDate())
                .status(packageEntity.getStatus())
                .totalPrice(packageEntity.getPrice())
                .build();
    }

    private PackageDetailResponseDTO convertToPackageDetailResponseDTO(Package packageEntity) {
        PackageDetailResponseDTO dto = new PackageDetailResponseDTO();
        dto.setId(packageEntity.getId());
        dto.setPackageName(packageEntity.getPackageName());
        dto.setUserId(packageEntity.getUserId());
        dto.setQuota(packageEntity.getQuota());
        dto.setStartDate(packageEntity.getStartDate());
        dto.setEndDate(packageEntity.getEndDate());
        dto.setStatus(packageEntity.getStatus());
        
        List<PlanResponseDTO> planDTOs = new ArrayList<>();
        Long totalPrice = 0L;
        
        if (packageEntity.getListPlan() != null) {
            // Filter hanya plan yang TIDAK deleted
            for (Plan plan : packageEntity.getListPlan()) {
                if (!"Deleted".equals(plan.getStatus())) {
                    PlanResponseDTO planDTO = new PlanResponseDTO();
                    planDTO.setId(plan.getId());
                    planDTO.setPlanName(plan.getPlanName());
                    planDTO.setActivityType(plan.getActivityType());
                    planDTO.setPrice(plan.getPrice());
                    planDTO.setStartDate(plan.getStartDate());
                    planDTO.setEndDate(plan.getEndDate());
                    planDTO.setStartLocation(plan.getStartLocation());
                    planDTO.setEndLocation(plan.getEndLocation());
                    planDTO.setStatus(plan.getStatus());
                    
                    List<ActivityResponseDTO> activityDTOs = new ArrayList<>();
                    if (plan.getOrderedQuantities() != null) {
                        // Filter hanya ordered quantities yang TIDAK deleted
                        for (var oq : plan.getOrderedQuantities()) {
                            if (!oq.getDeleted()) {
                                Activity activity = oq.getActivity();
                                ActivityResponseDTO activityDTO = new ActivityResponseDTO();
                                activityDTO.setId(activity.getId());
                                activityDTO.setActivityName(activity.getActivityName());
                                activityDTOs.add(activityDTO);
                            }
                        }
                    }
                    planDTO.setListActivity(activityDTOs);
                    
                    planDTOs.add(planDTO);
                    totalPrice += plan.getPrice();
                }
            }
        }
        
        dto.setListPlan(planDTOs);
        dto.setTotalPrice(totalPrice);
        
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Package> getAllPackagesPublic() {
        // Return all packages that are not deleted - no authentication needed
        return packageDb.findAllNotDeleted();
    }
}