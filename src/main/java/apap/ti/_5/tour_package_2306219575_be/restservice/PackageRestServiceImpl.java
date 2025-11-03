package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.Package;
import apap.ti._5.tour_package_2306219575_be.repository.PackageDb;
import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.CreatePackageRequestDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PackageRestServiceImpl implements PackageRestService {

    @Autowired
    private PackageDb packageDb;

    @Override
    @Transactional
    public Package createPackage(CreatePackageRequestDTO requestDTO) {
        // Validasi EndDate tidak boleh lebih dahulu dari StartDate
        if (requestDTO.getEndDate().isBefore(requestDTO.getStartDate())) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }

        // Generate PackageId
        String packageId = generatePackageId(requestDTO.getUserId());

        // Create Package object
        Package newPackage = new Package();
        newPackage.setId(packageId);
        newPackage.setPackageName(requestDTO.getPackageName());
        newPackage.setUserId(requestDTO.getUserId());
        newPackage.setQuota(requestDTO.getQuota());
        newPackage.setStartDate(requestDTO.getStartDate());
        newPackage.setEndDate(requestDTO.getEndDate());

        // Save to database
        return packageDb.save(newPackage);
    }

    private String generatePackageId(String userId) {
        // Count existing packages for this user
        Long count = packageDb.countByUserId(userId);
        
        // Generate ID with format PACK-{UserId}-{3-digit sequential number}
        String sequentialNumber = String.format("%03d", count + 1);
        return "PACK-" + userId + "-" + sequentialNumber;
    }
}