package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.Package;
import apap.ti._5.tour_package_2306219575_be.model.Plan;
import apap.ti._5.tour_package_2306219575_be.model.Activity;
import apap.ti._5.tour_package_2306219575_be.repository.PackageDb;
import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.CreatePackageRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.UpdatePackageRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.*;
import apap.ti._5.tour_package_2306219575_be.restdto.response.activity.ActivityResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.PackageDetailResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.PackageResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.PlanResponseDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PackageRestServiceImpl implements PackageRestService {

    @Autowired
    private PackageDb packageDb;

    @Override
    @Transactional
    public Package createPackage(CreatePackageRequestDTO requestDTO) {
        // Validasi input tidak boleh null
        if (requestDTO.getPackageName() == null || requestDTO.getPackageName().trim().isEmpty()) {
            throw new IllegalArgumentException("Package name is required");
        }
        
        if (requestDTO.getUserId() == null || requestDTO.getUserId().trim().isEmpty()) {
            throw new IllegalArgumentException("User ID is required");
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
        
        // Validasi end date tidak boleh lebih awal dari start date
        if (requestDTO.getEndDate().isBefore(requestDTO.getStartDate())) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }

        String packageId = generatePackageId(requestDTO.getUserId());

        Package newPackage = new Package();
        newPackage.setId(packageId);
        newPackage.setPackageName(requestDTO.getPackageName());
        newPackage.setUserId(requestDTO.getUserId());
        newPackage.setQuota(requestDTO.getQuota());
        newPackage.setStartDate(requestDTO.getStartDate());
        newPackage.setEndDate(requestDTO.getEndDate());
        newPackage.setStatus("Pending");

        return packageDb.save(newPackage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PackageResponseDTO> getAllPackages() {
        List<Package> packages = packageDb.findAllNotDeleted();
        
        if (packages.isEmpty()) {
            throw new IllegalArgumentException("No packages found");
        }
        
        return packages.stream()
                .map(this::convertToPackageResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PackageDetailResponseDTO getPackageById(String id) {
        Package packageEntity = packageDb.findByIdWithPlansNotDeleted(id)
                .orElseThrow(() -> new IllegalArgumentException("Package not found with id: " + id));
        
        return convertToPackageDetailResponseDTO(packageEntity);
    }

    @Override
    @Transactional
    public Package deletePackage(String id) {
        Package pkg = packageDb.findByIdNotDeleted(id)
            .orElseThrow(() -> new IllegalArgumentException("Package not found with id: " + id));

        // Validasi: hanya bisa delete jika status Pending
        if (!"Pending".equals(pkg.getStatus())) {
            throw new IllegalArgumentException("Only packages with status 'Pending' can be deleted");
        }

        // Validasi: hanya bisa delete jika OrderedQuantity = 0 (tidak ada plan yang terorder)
        long orderedQuantity = pkg.getListPlan() != null ? pkg.getListPlan().size() : 0;
        if (orderedQuantity > 0) {
            throw new IllegalArgumentException("Cannot delete package. Package has associated plans.");
        }

        // Soft delete: ubah status jadi "Deleted"
        pkg.setStatus("Deleted");
        return packageDb.save(pkg);
    }

    private String generatePackageId(String userId) {
        Long count = packageDb.countByUserId(userId);
        String sequentialNumber = String.format("%03d", count + 1);
        return "PACK-" + userId + "-" + sequentialNumber;
    }

    private PackageResponseDTO convertToPackageResponseDTO(Package packageEntity) {
        PackageResponseDTO dto = new PackageResponseDTO();
        dto.setId(packageEntity.getId());
        dto.setPackageName(packageEntity.getPackageName());
        dto.setUserId(packageEntity.getUserId());
        dto.setQuota(packageEntity.getQuota());
        dto.setStartDate(packageEntity.getStartDate());
        dto.setEndDate(packageEntity.getEndDate());
        
        // Set status from entity
        dto.setStatus(packageEntity.getStatus());
        
        // Calculate total price from all plans
        Long totalPrice = 0L;
        if (packageEntity.getListPlan() != null) {
            totalPrice = packageEntity.getListPlan().stream()
                    .mapToLong(Plan::getPrice)
                    .sum();
        }
        dto.setTotalPrice(totalPrice);
        
        return dto;
    }

    private PackageDetailResponseDTO convertToPackageDetailResponseDTO(Package packageEntity) {
        PackageDetailResponseDTO dto = new PackageDetailResponseDTO();
        dto.setId(packageEntity.getId());
        dto.setPackageName(packageEntity.getPackageName());
        dto.setUserId(packageEntity.getUserId());
        dto.setQuota(packageEntity.getQuota());
        dto.setStartDate(packageEntity.getStartDate());
        dto.setEndDate(packageEntity.getEndDate());
        
        // Set status from entity
        dto.setStatus(packageEntity.getStatus());
        
        // Convert plans
        List<PlanResponseDTO> planDTOs = new ArrayList<>();
        Long totalPrice = 0L;
        
        if (packageEntity.getListPlan() != null) {
            for (Plan plan : packageEntity.getListPlan()) {
                PlanResponseDTO planDTO = new PlanResponseDTO();
                planDTO.setId(plan.getId());
                planDTO.setPlanName(plan.getPlanName());
                planDTO.setActivityType(plan.getActivityType());
                planDTO.setPrice(plan.getPrice());
                planDTO.setStartDate(plan.getStartDate());
                planDTO.setEndDate(plan.getEndDate());
                planDTO.setStartLocation(plan.getStartLocation());
                planDTO.setEndLocation(plan.getEndLocation());
                
                LocalDateTime now = LocalDateTime.now();
                planDTO.setStatus(plan.getStatus());
                
                // Convert activities
                List<ActivityResponseDTO> activityDTOs = new ArrayList<>();
                if (plan.getOrderedQuantities() != null) {
                    for (var oq : plan.getOrderedQuantities()) {
                        Activity activity = oq.getActivity();
                        ActivityResponseDTO activityDTO = new ActivityResponseDTO();
                        activityDTO.setId(activity.getId());
                        activityDTO.setActivityName(activity.getActivityName());
                        activityDTOs.add(activityDTO);
                    }
                }
                planDTO.setListActivity(activityDTOs);
                
                planDTOs.add(planDTO);
                totalPrice += plan.getPrice();
            }
        }
        
        dto.setListPlan(planDTOs);
        dto.setTotalPrice(totalPrice);
        
        return dto;
    }
    @Override
    @Transactional
    public Package updatePackage(String id, UpdatePackageRequestDTO requestDTO) {
        // Validasi package exists
        Package packageEntity = packageDb.findByIdNotDeleted(id)
                .orElseThrow(() -> new IllegalArgumentException("Package not found with id: " + id));

        // Validasi package status harus Pending
        if (!"Pending".equals(packageEntity.getStatus())) {
            throw new IllegalArgumentException("Only packages with status 'Pending' can be edited");
        }

        // Validasi package tidak memiliki Plan
        if (packageEntity.getListPlan() != null && !packageEntity.getListPlan().isEmpty()) {
            throw new IllegalArgumentException("Cannot edit package that has associated plans");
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
}