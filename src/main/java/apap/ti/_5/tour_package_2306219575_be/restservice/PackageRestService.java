package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.Package;
import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.CreatePackageRequestDTO;

public interface PackageRestService {
    Package createPackage(CreatePackageRequestDTO requestDTO);
}
