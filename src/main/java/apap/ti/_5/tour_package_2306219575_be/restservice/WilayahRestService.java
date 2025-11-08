package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.restdto.response.wilayah.ProvinceResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.wilayah.RegencyResponseDTO;

import java.util.List;

public interface WilayahRestService {
    List<ProvinceResponseDTO> getProvinces();
    List<RegencyResponseDTO> getRegencies(String provinceCode);
}