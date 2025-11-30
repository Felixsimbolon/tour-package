package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.Package;
import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.ConfirmPaymentRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.CreatePackageRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.UpdatePackageRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.PackageDetailResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.PackageResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.ProcessPackageResponseDTO;

import java.util.List;

public interface PackageRestService {
    Package createPackage(CreatePackageRequestDTO requestDTO);
    List<PackageResponseDTO> getAllPackages();
    PackageDetailResponseDTO getPackageById(String id);
    Package deletePackage(String id);
    Package updatePackage(String id, UpdatePackageRequestDTO requestDTO);
    // New method for processing package
    ProcessPackageResponseDTO processPackage(String packageId);
    // New method for payment confirmation (called by external Billing service)
    Package confirmPayment(ConfirmPaymentRequestDTO requestDTO);
    // Get all processed packages for specific user (called by external Billing service)
    List<PackageResponseDTO> getProcessedPackagesByUserId(String userId);
    // Public endpoint - get all packages without authentication
    List<Package> getAllPackagesPublic();
}