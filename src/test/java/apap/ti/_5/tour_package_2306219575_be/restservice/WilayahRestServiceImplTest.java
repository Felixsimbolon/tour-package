package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.restdto.response.wilayah.ProvinceResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.wilayah.RegencyResponseDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WilayahRestServiceImplTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private WilayahRestServiceImpl wilayahRestService;

    private String validProvincesJson;
    private String validRegenciesJson;

    @BeforeEach
    void setUp() {
        // Valid JSON response for provinces
        validProvincesJson = """
                {
                    "data": [
                        {
                            "code": "11",
                            "name": "ACEH"
                        },
                        {
                            "code": "12",
                            "name": "SUMATERA UTARA"
                        },
                        {
                            "code": "31",
                            "name": "DKI JAKARTA"
                        }
                    ]
                }
                """;

        // Valid JSON response for regencies
        validRegenciesJson = """
                {
                    "data": [
                        {
                            "code": "31.01",
                            "name": "KABUPATEN KEPULAUAN SERIBU"
                        },
                        {
                            "code": "31.71",
                            "name": "KOTA JAKARTA SELATAN"
                        },
                        {
                            "code": "31.72",
                            "name": "KOTA JAKARTA TIMUR"
                        }
                    ]
                }
                """;
    }

    @Nested
    @DisplayName("getProvinces Tests")
    class GetProvincesTests {

        @Test
        @DisplayName("Should return list of provinces when API call succeeds")
        void testGetProvincesSuccess() throws Exception {
            // Arrange
            String provincesUrl = "https://wilayah.id/api/provinces.json";
            when(restTemplate.getForObject(provincesUrl, String.class)).thenReturn(validProvincesJson);
            
            ObjectMapper realObjectMapper = new ObjectMapper();
            when(objectMapper.readTree(validProvincesJson)).thenReturn(realObjectMapper.readTree(validProvincesJson));

            // Act
            List<ProvinceResponseDTO> result = wilayahRestService.getProvinces();

            // Assert
            assertNotNull(result);
            assertEquals(3, result.size());

            // Verify first province
            ProvinceResponseDTO firstProvince = result.get(0);
            assertEquals("11", firstProvince.getCode());
            assertEquals("ACEH", firstProvince.getName());

            // Verify second province
            ProvinceResponseDTO secondProvince = result.get(1);
            assertEquals("12", secondProvince.getCode());
            assertEquals("SUMATERA UTARA", secondProvince.getName());

            // Verify third province
            ProvinceResponseDTO thirdProvince = result.get(2);
            assertEquals("31", thirdProvince.getCode());
            assertEquals("DKI JAKARTA", thirdProvince.getName());

            verify(restTemplate, times(1)).getForObject(provincesUrl, String.class);
            verify(objectMapper, times(1)).readTree(validProvincesJson);
        }

        @Test
        @DisplayName("Should return empty list when API returns empty data")
        void testGetProvincesWithEmptyData() throws Exception {
            // Arrange
            String emptyJson = """
                    {
                        "data": []
                    }
                    """;
            String provincesUrl = "https://wilayah.id/api/provinces.json";
            when(restTemplate.getForObject(provincesUrl, String.class)).thenReturn(emptyJson);
            
            ObjectMapper realObjectMapper = new ObjectMapper();
            when(objectMapper.readTree(emptyJson)).thenReturn(realObjectMapper.readTree(emptyJson));

            // Act
            List<ProvinceResponseDTO> result = wilayahRestService.getProvinces();

            // Assert
            assertNotNull(result);
            assertEquals(0, result.size());

            verify(restTemplate, times(1)).getForObject(provincesUrl, String.class);
        }

        @Test
        @DisplayName("Should throw RuntimeException when RestTemplate throws exception")
        void testGetProvincesRestTemplateException() {
            // Arrange
            String provincesUrl = "https://wilayah.id/api/provinces.json";
            when(restTemplate.getForObject(provincesUrl, String.class))
                    .thenThrow(new RestClientException("Connection timeout"));

            // Act & Assert
            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                    wilayahRestService.getProvinces());
            
            assertEquals("Failed to fetch provinces from external API", exception.getMessage());
            verify(restTemplate, times(1)).getForObject(provincesUrl, String.class);
        }

        @Test
        @DisplayName("Should throw RuntimeException when ObjectMapper throws exception")
        void testGetProvincesObjectMapperException() throws Exception {
            // Arrange
            String provincesUrl = "https://wilayah.id/api/provinces.json";
            when(restTemplate.getForObject(provincesUrl, String.class)).thenReturn(validProvincesJson);
            when(objectMapper.readTree(validProvincesJson))
                    .thenThrow(new RuntimeException("JSON parsing error"));

            // Act & Assert
            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                    wilayahRestService.getProvinces());
            
            assertEquals("Failed to fetch provinces from external API", exception.getMessage());
            verify(restTemplate, times(1)).getForObject(provincesUrl, String.class);
            verify(objectMapper, times(1)).readTree(validProvincesJson);
        }

        @Test
        @DisplayName("Should handle single province data")
        void testGetProvincesWithSingleProvince() throws Exception {
            // Arrange
            String singleProvinceJson = """
                    {
                        "data": [
                            {
                                "code": "11",
                                "name": "ACEH"
                            }
                        ]
                    }
                    """;
            String provincesUrl = "https://wilayah.id/api/provinces.json";
            when(restTemplate.getForObject(provincesUrl, String.class)).thenReturn(singleProvinceJson);
            
            ObjectMapper realObjectMapper = new ObjectMapper();
            when(objectMapper.readTree(singleProvinceJson)).thenReturn(realObjectMapper.readTree(singleProvinceJson));

            // Act
            List<ProvinceResponseDTO> result = wilayahRestService.getProvinces();

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("11", result.get(0).getCode());
            assertEquals("ACEH", result.get(0).getName());

            verify(restTemplate, times(1)).getForObject(provincesUrl, String.class);
        }

        @Test
        @DisplayName("Should handle provinces with special characters in names")
        void testGetProvincesWithSpecialCharacters() throws Exception {
            // Arrange
            String specialCharsJson = """
                    {
                        "data": [
                            {
                                "code": "34",
                                "name": "DAERAH ISTIMEWA YOGYAKARTA"
                            },
                            {
                                "code": "36",
                                "name": "BANTEN"
                            }
                        ]
                    }
                    """;
            String provincesUrl = "https://wilayah.id/api/provinces.json";
            when(restTemplate.getForObject(provincesUrl, String.class)).thenReturn(specialCharsJson);
            
            ObjectMapper realObjectMapper = new ObjectMapper();
            when(objectMapper.readTree(specialCharsJson)).thenReturn(realObjectMapper.readTree(specialCharsJson));

            // Act
            List<ProvinceResponseDTO> result = wilayahRestService.getProvinces();

            // Assert
            assertNotNull(result);
            assertEquals(2, result.size());
            assertEquals("DAERAH ISTIMEWA YOGYAKARTA", result.get(0).getName());

            verify(restTemplate, times(1)).getForObject(provincesUrl, String.class);
        }

        @Test
        @DisplayName("Should throw RuntimeException when API returns null")
        void testGetProvincesWithNullResponse() {
            // Arrange
            String provincesUrl = "https://wilayah.id/api/provinces.json";
            when(restTemplate.getForObject(provincesUrl, String.class)).thenReturn(null);

            // Act & Assert
            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                    wilayahRestService.getProvinces());
            
            assertEquals("Failed to fetch provinces from external API", exception.getMessage());
            verify(restTemplate, times(1)).getForObject(provincesUrl, String.class);
        }

        @Test
        @DisplayName("Should handle large number of provinces")
        void testGetProvincesWithManyProvinces() throws Exception {
            // Arrange - Simulate all 38 provinces of Indonesia
            StringBuilder jsonBuilder = new StringBuilder("{\"data\": [");
            for (int i = 1; i <= 38; i++) {
                if (i > 1) jsonBuilder.append(",");
                jsonBuilder.append(String.format(
                    "{\"code\": \"%d\", \"name\": \"PROVINCE %d\"}", i, i
                ));
            }
            jsonBuilder.append("]}");
            String manyProvincesJson = jsonBuilder.toString();
            
            String provincesUrl = "https://wilayah.id/api/provinces.json";
            when(restTemplate.getForObject(provincesUrl, String.class)).thenReturn(manyProvincesJson);
            
            ObjectMapper realObjectMapper = new ObjectMapper();
            when(objectMapper.readTree(manyProvincesJson)).thenReturn(realObjectMapper.readTree(manyProvincesJson));

            // Act
            List<ProvinceResponseDTO> result = wilayahRestService.getProvinces();

            // Assert
            assertNotNull(result);
            assertEquals(38, result.size());

            verify(restTemplate, times(1)).getForObject(provincesUrl, String.class);
        }
    }

    @Nested
    @DisplayName("getRegencies Tests")
    class GetRegenciesTests {

        @Test
        @DisplayName("Should return list of regencies when API call succeeds")
        void testGetRegenciesSuccess() throws Exception {
            // Arrange
            String provinceCode = "31";
            String regenciesUrl = "https://wilayah.id/api/regencies/31.json";
            when(restTemplate.getForObject(regenciesUrl, String.class)).thenReturn(validRegenciesJson);
            
            ObjectMapper realObjectMapper = new ObjectMapper();
            when(objectMapper.readTree(validRegenciesJson)).thenReturn(realObjectMapper.readTree(validRegenciesJson));

            // Act
            List<RegencyResponseDTO> result = wilayahRestService.getRegencies(provinceCode);

            // Assert
            assertNotNull(result);
            assertEquals(3, result.size());

            // Verify first regency
            RegencyResponseDTO firstRegency = result.get(0);
            assertEquals("31.01", firstRegency.getCode());
            assertEquals("KABUPATEN KEPULAUAN SERIBU", firstRegency.getName());

            // Verify second regency
            RegencyResponseDTO secondRegency = result.get(1);
            assertEquals("31.71", secondRegency.getCode());
            assertEquals("KOTA JAKARTA SELATAN", secondRegency.getName());

            // Verify third regency
            RegencyResponseDTO thirdRegency = result.get(2);
            assertEquals("31.72", thirdRegency.getCode());
            assertEquals("KOTA JAKARTA TIMUR", thirdRegency.getName());

            verify(restTemplate, times(1)).getForObject(regenciesUrl, String.class);
            verify(objectMapper, times(1)).readTree(validRegenciesJson);
        }

        @Test
        @DisplayName("Should return empty list when API returns empty data")
        void testGetRegenciesWithEmptyData() throws Exception {
            // Arrange
            String emptyJson = """
                    {
                        "data": []
                    }
                    """;
            String provinceCode = "31";
            String regenciesUrl = "https://wilayah.id/api/regencies/31.json";
            when(restTemplate.getForObject(regenciesUrl, String.class)).thenReturn(emptyJson);
            
            ObjectMapper realObjectMapper = new ObjectMapper();
            when(objectMapper.readTree(emptyJson)).thenReturn(realObjectMapper.readTree(emptyJson));

            // Act
            List<RegencyResponseDTO> result = wilayahRestService.getRegencies(provinceCode);

            // Assert
            assertNotNull(result);
            assertEquals(0, result.size());

            verify(restTemplate, times(1)).getForObject(regenciesUrl, String.class);
        }

        @Test
        @DisplayName("Should throw RuntimeException when RestTemplate throws exception")
        void testGetRegenciesRestTemplateException() {
            // Arrange
            String provinceCode = "31";
            String regenciesUrl = "https://wilayah.id/api/regencies/31.json";
            when(restTemplate.getForObject(regenciesUrl, String.class))
                    .thenThrow(new RestClientException("Connection timeout"));

            // Act & Assert
            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                    wilayahRestService.getRegencies(provinceCode));
            
            assertEquals("Failed to fetch regencies from external API", exception.getMessage());
            verify(restTemplate, times(1)).getForObject(regenciesUrl, String.class);
        }

        @Test
        @DisplayName("Should throw RuntimeException when ObjectMapper throws exception")
        void testGetRegenciesObjectMapperException() throws Exception {
            // Arrange
            String provinceCode = "31";
            String regenciesUrl = "https://wilayah.id/api/regencies/31.json";
            when(restTemplate.getForObject(regenciesUrl, String.class)).thenReturn(validRegenciesJson);
            when(objectMapper.readTree(validRegenciesJson))
                    .thenThrow(new RuntimeException("JSON parsing error"));

            // Act & Assert
            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                    wilayahRestService.getRegencies(provinceCode));
            
            assertEquals("Failed to fetch regencies from external API", exception.getMessage());
            verify(restTemplate, times(1)).getForObject(regenciesUrl, String.class);
            verify(objectMapper, times(1)).readTree(validRegenciesJson);
        }

        @Test
        @DisplayName("Should handle single regency data")
        void testGetRegenciesWithSingleRegency() throws Exception {
            // Arrange
            String singleRegencyJson = """
                    {
                        "data": [
                            {
                                "code": "31.71",
                                "name": "KOTA JAKARTA SELATAN"
                            }
                        ]
                    }
                    """;
            String provinceCode = "31";
            String regenciesUrl = "https://wilayah.id/api/regencies/31.json";
            when(restTemplate.getForObject(regenciesUrl, String.class)).thenReturn(singleRegencyJson);
            
            ObjectMapper realObjectMapper = new ObjectMapper();
            when(objectMapper.readTree(singleRegencyJson)).thenReturn(realObjectMapper.readTree(singleRegencyJson));

            // Act
            List<RegencyResponseDTO> result = wilayahRestService.getRegencies(provinceCode);

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("31.71", result.get(0).getCode());
            assertEquals("KOTA JAKARTA SELATAN", result.get(0).getName());

            verify(restTemplate, times(1)).getForObject(regenciesUrl, String.class);
        }

        @Test
        @DisplayName("Should handle different province codes")
        void testGetRegenciesWithDifferentProvinceCodes() throws Exception {
            // Arrange
            String provinceCode11 = "11"; // Aceh
            String regenciesUrl11 = "https://wilayah.id/api/regencies/11.json";
            String acehRegenciesJson = """
                    {
                        "data": [
                            {
                                "code": "11.01",
                                "name": "KABUPATEN ACEH SELATAN"
                            },
                            {
                                "code": "11.02",
                                "name": "KABUPATEN ACEH TENGGARA"
                            }
                        ]
                    }
                    """;
            
            when(restTemplate.getForObject(regenciesUrl11, String.class)).thenReturn(acehRegenciesJson);
            ObjectMapper realObjectMapper = new ObjectMapper();
            when(objectMapper.readTree(acehRegenciesJson)).thenReturn(realObjectMapper.readTree(acehRegenciesJson));

            // Act
            List<RegencyResponseDTO> result = wilayahRestService.getRegencies(provinceCode11);

            // Assert
            assertNotNull(result);
            assertEquals(2, result.size());
            assertEquals("11.01", result.get(0).getCode());
            assertEquals("KABUPATEN ACEH SELATAN", result.get(0).getName());

            verify(restTemplate, times(1)).getForObject(regenciesUrl11, String.class);
        }

        @Test
        @DisplayName("Should throw RuntimeException when API returns null")
        void testGetRegenciesWithNullResponse() {
            // Arrange
            String provinceCode = "31";
            String regenciesUrl = "https://wilayah.id/api/regencies/31.json";
            when(restTemplate.getForObject(regenciesUrl, String.class)).thenReturn(null);

            // Act & Assert
            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                    wilayahRestService.getRegencies(provinceCode));
            
            assertEquals("Failed to fetch regencies from external API", exception.getMessage());
            verify(restTemplate, times(1)).getForObject(regenciesUrl, String.class);
        }

        @Test
        @DisplayName("Should handle regencies with KABUPATEN prefix")
        void testGetRegenciesWithKabupatenPrefix() throws Exception {
            // Arrange
            String regenciesJson = """
                    {
                        "data": [
                            {
                                "code": "12.01",
                                "name": "KABUPATEN NIAS"
                            },
                            {
                                "code": "12.02",
                                "name": "KABUPATEN MANDAILING NATAL"
                            }
                        ]
                    }
                    """;
            String provinceCode = "12";
            String regenciesUrl = "https://wilayah.id/api/regencies/12.json";
            when(restTemplate.getForObject(regenciesUrl, String.class)).thenReturn(regenciesJson);
            
            ObjectMapper realObjectMapper = new ObjectMapper();
            when(objectMapper.readTree(regenciesJson)).thenReturn(realObjectMapper.readTree(regenciesJson));

            // Act
            List<RegencyResponseDTO> result = wilayahRestService.getRegencies(provinceCode);

            // Assert
            assertNotNull(result);
            assertEquals(2, result.size());
            assertTrue(result.get(0).getName().startsWith("KABUPATEN"));
            assertTrue(result.get(1).getName().startsWith("KABUPATEN"));

            verify(restTemplate, times(1)).getForObject(regenciesUrl, String.class);
        }

        @Test
        @DisplayName("Should handle regencies with KOTA prefix")
        void testGetRegenciesWithKotaPrefix() throws Exception {
            // Arrange
            String regenciesJson = """
                    {
                        "data": [
                            {
                                "code": "31.71",
                                "name": "KOTA JAKARTA SELATAN"
                            },
                            {
                                "code": "31.72",
                                "name": "KOTA JAKARTA TIMUR"
                            },
                            {
                                "code": "31.73",
                                "name": "KOTA JAKARTA PUSAT"
                            }
                        ]
                    }
                    """;
            String provinceCode = "31";
            String regenciesUrl = "https://wilayah.id/api/regencies/31.json";
            when(restTemplate.getForObject(regenciesUrl, String.class)).thenReturn(regenciesJson);
            
            ObjectMapper realObjectMapper = new ObjectMapper();
            when(objectMapper.readTree(regenciesJson)).thenReturn(realObjectMapper.readTree(regenciesJson));

            // Act
            List<RegencyResponseDTO> result = wilayahRestService.getRegencies(provinceCode);

            // Assert
            assertNotNull(result);
            assertEquals(3, result.size());
            assertTrue(result.get(0).getName().startsWith("KOTA"));
            assertTrue(result.get(1).getName().startsWith("KOTA"));
            assertTrue(result.get(2).getName().startsWith("KOTA"));

            verify(restTemplate, times(1)).getForObject(regenciesUrl, String.class);
        }

        @Test
        @DisplayName("Should handle province code with leading zeros")
        void testGetRegenciesWithLeadingZeros() throws Exception {
            // Arrange
            String provinceCode = "01"; // Hypothetical code with leading zero
            String regenciesUrl = "https://wilayah.id/api/regencies/01.json";
            String regenciesJson = """
                    {
                        "data": [
                            {
                                "code": "01.01",
                                "name": "KABUPATEN TEST"
                            }
                        ]
                    }
                    """;
            
            when(restTemplate.getForObject(regenciesUrl, String.class)).thenReturn(regenciesJson);
            ObjectMapper realObjectMapper = new ObjectMapper();
            when(objectMapper.readTree(regenciesJson)).thenReturn(realObjectMapper.readTree(regenciesJson));

            // Act
            List<RegencyResponseDTO> result = wilayahRestService.getRegencies(provinceCode);

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("01.01", result.get(0).getCode());

            verify(restTemplate, times(1)).getForObject(regenciesUrl, String.class);
        }

        @Test
        @DisplayName("Should handle large number of regencies")
        void testGetRegenciesWithManyRegencies() throws Exception {
            // Arrange - Some provinces have many regencies
            StringBuilder jsonBuilder = new StringBuilder("{\"data\": [");
            for (int i = 1; i <= 30; i++) {
                if (i > 1) jsonBuilder.append(",");
                jsonBuilder.append(String.format(
                    "{\"code\": \"12.%02d\", \"name\": \"KABUPATEN TEST %d\"}", i, i
                ));
            }
            jsonBuilder.append("]}");
            String manyRegenciesJson = jsonBuilder.toString();
            
            String provinceCode = "12";
            String regenciesUrl = "https://wilayah.id/api/regencies/12.json";
            when(restTemplate.getForObject(regenciesUrl, String.class)).thenReturn(manyRegenciesJson);
            
            ObjectMapper realObjectMapper = new ObjectMapper();
            when(objectMapper.readTree(manyRegenciesJson)).thenReturn(realObjectMapper.readTree(manyRegenciesJson));

            // Act
            List<RegencyResponseDTO> result = wilayahRestService.getRegencies(provinceCode);

            // Assert
            assertNotNull(result);
            assertEquals(30, result.size());

            verify(restTemplate, times(1)).getForObject(regenciesUrl, String.class);
        }

        @Test
        @DisplayName("Should handle HTTP 404 error gracefully")
        void testGetRegenciesWithInvalidProvinceCode() {
            // Arrange
            String invalidProvinceCode = "99"; // Non-existent province code
            String regenciesUrl = "https://wilayah.id/api/regencies/99.json";
            when(restTemplate.getForObject(regenciesUrl, String.class))
                    .thenThrow(new RestClientException("404 Not Found"));

            // Act & Assert
            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                    wilayahRestService.getRegencies(invalidProvinceCode));
            
            assertEquals("Failed to fetch regencies from external API", exception.getMessage());
            verify(restTemplate, times(1)).getForObject(regenciesUrl, String.class);
        }
    }
}
