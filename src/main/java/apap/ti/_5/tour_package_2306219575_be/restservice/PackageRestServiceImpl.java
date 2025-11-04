package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.Package;
import apap.ti._5.tour_package_2306219575_be.model.Plan;
import apap.ti._5.tour_package_2306219575_be.model.Activity;
import apap.ti._5.tour_package_2306219575_be.repository.PackageDb;
import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.CreatePackageRequestDTO;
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
        // ...existing code...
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

        return packageDb.save(newPackage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PackageResponseDTO> getAllPackages() {
        List<Package> packages = packageDb.findAll();
        return packages.stream()
                .map(this::convertToPackageResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PackageDetailResponseDTO getPackageById(String id) {
        Package packageEntity = packageDb.findByIdWithPlans(id)
                .orElseThrow(() -> new IllegalArgumentException("Package not found with id: " + id));
        
        return convertToPackageDetailResponseDTO(packageEntity);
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
        
        // Calculate status (Pending if current date < start date, otherwise Completed)
        LocalDateTime now = LocalDateTime.now();
        dto.setStatus(now.isBefore(packageEntity.getStartDate()) ? "Pending" : "Completed");
        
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
        
        // Calculate status
        LocalDateTime now = LocalDateTime.now();
        dto.setStatus(now.isBefore(packageEntity.getStartDate()) ? "Pending" : "Completed");
        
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
                planDTO.setStatus(now.isBefore(plan.getStartDate()) ? "Pending" : "Completed");
                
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
    }    @Override
    public Package deletePackage(String id) {
        Package pkg = packageDb.findById(id)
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

    // private Long calculateTotalPrice(Package pkg) {
    //     if (pkg.getListPlan() == null || pkg.getListPlan().isEmpty()) {
    //         return 0L;
    //     }
    //     Long totalPrice = 0L;
    //     for (Plan plan : pkg.getListPlan()) {
    //         for(Activity activity : plan.get()) {
    //             totalPrice += activity.getPrice();
    //         }
    //     }
    //     return totalPrice;

        
    // }
}