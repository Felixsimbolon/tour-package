package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.restdto.response.wilayah.ProvinceResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.wilayah.RegencyResponseDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class WilayahRestServiceImpl implements WilayahRestService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public WilayahRestServiceImpl(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<ProvinceResponseDTO> getProvinces() {
        List<ProvinceResponseDTO> provinces = new ArrayList<>();
        try {
            String provincesUrl = "https://wilayah.id/api/provinces.json";
            String provincesResponse = restTemplate.getForObject(provincesUrl, String.class);
            JsonNode provincesNode = objectMapper.readTree(provincesResponse);
            JsonNode provincesData = provincesNode.get("data");
            
            for (JsonNode province : provincesData) {
                ProvinceResponseDTO dto = ProvinceResponseDTO.builder()
                        .code(province.get("code").asText())
                        .name(province.get("name").asText())
                        .build();
                provinces.add(dto);
            }
        } catch (Exception e) {
            System.err.println("Error fetching provinces: " + e.getMessage());
            throw new RuntimeException("Failed to fetch provinces from external API");
        }
        return provinces;
    }

    @Override
    public List<RegencyResponseDTO> getRegencies(String provinceCode) {
        List<RegencyResponseDTO> regencies = new ArrayList<>();
        try {
            String regenciesUrl = "https://wilayah.id/api/regencies/" + provinceCode + ".json";
            String regenciesResponse = restTemplate.getForObject(regenciesUrl, String.class);
            JsonNode regenciesNode = objectMapper.readTree(regenciesResponse);
            JsonNode regenciesData = regenciesNode.get("data");
            
            for (JsonNode regency : regenciesData) {
                RegencyResponseDTO dto = RegencyResponseDTO.builder()
                        .code(regency.get("code").asText())
                        .name(regency.get("name").asText())
                        .build();
                regencies.add(dto);
            }
        } catch (Exception e) {
            System.err.println("Error fetching regencies for province " + provinceCode + ": " + e.getMessage());
            throw new RuntimeException("Failed to fetch regencies from external API");
        }
        return regencies;
    }
}