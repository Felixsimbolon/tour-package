package apap.ti._5.tour_package_2306219575_be.restcontroller;

import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.wilayah.ProvinceResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.wilayah.RegencyResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restservice.WilayahRestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WilayahRestControllerTest {

    @Mock
    private WilayahRestService wilayahRestService;

    @InjectMocks
    private WilayahRestController wilayahRestController;

    @Nested
    @DisplayName("GET /api/wilayah/provinces - Get Provinces")
    class GetProvincesTest {

        private List<ProvinceResponseDTO> mockProvinces;

        @BeforeEach
        void setUp() {
            ProvinceResponseDTO province1 = ProvinceResponseDTO.builder()
                    .code("11")
                    .name("ACEH")
                    .build();

            ProvinceResponseDTO province2 = ProvinceResponseDTO.builder()
                    .code("12")
                    .name("SUMATERA UTARA")
                    .build();

            ProvinceResponseDTO province3 = ProvinceResponseDTO.builder()
                    .code("31")
                    .name("DKI JAKARTA")
                    .build();

            mockProvinces = Arrays.asList(province1, province2, province3);
        }

        @Test
        @DisplayName("Should return list of provinces successfully")
        void getProvinces_Success() {
            // Arrange
            when(wilayahRestService.getProvinces()).thenReturn(mockProvinces);

            // Act
            ResponseEntity<BaseResponseDTO<List<ProvinceResponseDTO>>> response = 
                    wilayahRestController.getProvinces();

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
            assertEquals("Provinces retrieved successfully", response.getBody().getMessage());
            assertNotNull(response.getBody().getData());
            assertEquals(3, response.getBody().getData().size());
            assertNotNull(response.getBody().getTimestamp());
            
            // Verify data content
            assertEquals("11", response.getBody().getData().get(0).getCode());
            assertEquals("ACEH", response.getBody().getData().get(0).getName());
            assertEquals("12", response.getBody().getData().get(1).getCode());
            assertEquals("SUMATERA UTARA", response.getBody().getData().get(1).getName());

            verify(wilayahRestService).getProvinces();
        }

        @Test
        @DisplayName("Should return empty list when no provinces exist")
        void getProvinces_EmptyList() {
            // Arrange
            when(wilayahRestService.getProvinces()).thenReturn(Collections.emptyList());

            // Act
            ResponseEntity<BaseResponseDTO<List<ProvinceResponseDTO>>> response = 
                    wilayahRestController.getProvinces();

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
            assertTrue(response.getBody().getData().isEmpty());

            verify(wilayahRestService).getProvinces();
        }

        @Test
        @DisplayName("Should return error when service throws exception")
        void getProvinces_ServiceException() {
            // Arrange
            when(wilayahRestService.getProvinces())
                    .thenThrow(new RuntimeException("External API connection failed"));

            // Act
            ResponseEntity<BaseResponseDTO<List<ProvinceResponseDTO>>> response = 
                    wilayahRestController.getProvinces();

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getBody().getStatus());
            assertTrue(response.getBody().getMessage().contains("Failed to retrieve provinces"));
            assertTrue(response.getBody().getMessage().contains("External API connection failed"));
            assertNull(response.getBody().getData());
            assertNotNull(response.getBody().getTimestamp());

            verify(wilayahRestService).getProvinces();
        }

        @Test
        @DisplayName("Should return error when service throws null pointer exception")
        void getProvinces_NullPointerException() {
            // Arrange
            when(wilayahRestService.getProvinces())
                    .thenThrow(new NullPointerException("Null response from API"));

            // Act
            ResponseEntity<BaseResponseDTO<List<ProvinceResponseDTO>>> response = 
                    wilayahRestController.getProvinces();

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getBody().getStatus());
            assertTrue(response.getBody().getMessage().contains("Failed to retrieve provinces"));

            verify(wilayahRestService).getProvinces();
        }
    }

    @Nested
    @DisplayName("GET /api/wilayah/regencies/{provinceCode} - Get Regencies")
    class GetRegenciesTest {

        private String provinceCode;
        private List<RegencyResponseDTO> mockRegencies;

        @BeforeEach
        void setUp() {
            provinceCode = "31";

            RegencyResponseDTO regency1 = RegencyResponseDTO.builder()
                    .code("3171")
                    .name("KOTA JAKARTA SELATAN")
                    .build();

            RegencyResponseDTO regency2 = RegencyResponseDTO.builder()
                    .code("3172")
                    .name("KOTA JAKARTA TIMUR")
                    .build();

            RegencyResponseDTO regency3 = RegencyResponseDTO.builder()
                    .code("3173")
                    .name("KOTA JAKARTA PUSAT")
                    .build();

            RegencyResponseDTO regency4 = RegencyResponseDTO.builder()
                    .code("3174")
                    .name("KOTA JAKARTA BARAT")
                    .build();

            RegencyResponseDTO regency5 = RegencyResponseDTO.builder()
                    .code("3175")
                    .name("KOTA JAKARTA UTARA")
                    .build();

            mockRegencies = Arrays.asList(regency1, regency2, regency3, regency4, regency5);
        }

        @Test
        @DisplayName("Should return list of regencies for valid province code")
        void getRegencies_Success() {
            // Arrange
            when(wilayahRestService.getRegencies(provinceCode)).thenReturn(mockRegencies);

            // Act
            ResponseEntity<BaseResponseDTO<List<RegencyResponseDTO>>> response = 
                    wilayahRestController.getRegencies(provinceCode);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
            assertEquals("Regencies retrieved successfully", response.getBody().getMessage());
            assertNotNull(response.getBody().getData());
            assertEquals(5, response.getBody().getData().size());
            assertNotNull(response.getBody().getTimestamp());

            // Verify data content
            assertEquals("3171", response.getBody().getData().get(0).getCode());
            assertEquals("KOTA JAKARTA SELATAN", response.getBody().getData().get(0).getName());

            verify(wilayahRestService).getRegencies(provinceCode);
        }

        @Test
        @DisplayName("Should return empty list when province has no regencies")
        void getRegencies_EmptyList() {
            // Arrange
            when(wilayahRestService.getRegencies(provinceCode)).thenReturn(Collections.emptyList());

            // Act
            ResponseEntity<BaseResponseDTO<List<RegencyResponseDTO>>> response = 
                    wilayahRestController.getRegencies(provinceCode);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
            assertTrue(response.getBody().getData().isEmpty());

            verify(wilayahRestService).getRegencies(provinceCode);
        }

        @Test
        @DisplayName("Should return error when service throws exception for invalid province code")
        void getRegencies_InvalidProvinceCode() {
            // Arrange
            String invalidCode = "99";
            when(wilayahRestService.getRegencies(invalidCode))
                    .thenThrow(new RuntimeException("Province not found"));

            // Act
            ResponseEntity<BaseResponseDTO<List<RegencyResponseDTO>>> response = 
                    wilayahRestController.getRegencies(invalidCode);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getBody().getStatus());
            assertTrue(response.getBody().getMessage().contains("Failed to retrieve regencies"));
            assertTrue(response.getBody().getMessage().contains("Province not found"));
            assertNull(response.getBody().getData());
            assertNotNull(response.getBody().getTimestamp());

            verify(wilayahRestService).getRegencies(invalidCode);
        }

        @Test
        @DisplayName("Should return error when external API is unavailable")
        void getRegencies_ExternalApiError() {
            // Arrange
            when(wilayahRestService.getRegencies(provinceCode))
                    .thenThrow(new RuntimeException("Connection timeout"));

            // Act
            ResponseEntity<BaseResponseDTO<List<RegencyResponseDTO>>> response = 
                    wilayahRestController.getRegencies(provinceCode);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getBody().getStatus());
            assertTrue(response.getBody().getMessage().contains("Failed to retrieve regencies"));
            assertTrue(response.getBody().getMessage().contains("Connection timeout"));

            verify(wilayahRestService).getRegencies(provinceCode);
        }

        @Test
        @DisplayName("Should handle different province codes correctly")
        void getRegencies_DifferentProvinceCodes() {
            // Arrange
            String acehCode = "11";
            RegencyResponseDTO acehRegency = RegencyResponseDTO.builder()
                    .code("1101")
                    .name("KABUPATEN SIMEULUE")
                    .build();
            List<RegencyResponseDTO> acehRegencies = Collections.singletonList(acehRegency);

            when(wilayahRestService.getRegencies(acehCode)).thenReturn(acehRegencies);

            // Act
            ResponseEntity<BaseResponseDTO<List<RegencyResponseDTO>>> response = 
                    wilayahRestController.getRegencies(acehCode);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(1, response.getBody().getData().size());
            assertEquals("1101", response.getBody().getData().get(0).getCode());
            assertEquals("KABUPATEN SIMEULUE", response.getBody().getData().get(0).getName());

            verify(wilayahRestService).getRegencies(acehCode);
        }

        @Test
        @DisplayName("Should handle null pointer exception from service")
        void getRegencies_NullPointerException() {
            // Arrange
            when(wilayahRestService.getRegencies(provinceCode))
                    .thenThrow(new NullPointerException("Null response"));

            // Act
            ResponseEntity<BaseResponseDTO<List<RegencyResponseDTO>>> response = 
                    wilayahRestController.getRegencies(provinceCode);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getBody().getStatus());
            assertTrue(response.getBody().getMessage().contains("Failed to retrieve regencies"));

            verify(wilayahRestService).getRegencies(provinceCode);
        }
    }
}
