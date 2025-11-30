package apap.ti._5.tour_package_2306219575_be.restcontroller;

import apap.ti._5.tour_package_2306219575_be.model.Package;
import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.ConfirmPaymentRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.CreatePackageRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.UpdatePackageRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.PackageDetailResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.PackageResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.ProcessPackageResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restservice.PackageRestService;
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

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PackageRestControllerTest {

    @Mock
    private PackageRestService packageRestService;

    @InjectMocks
    private PackageRestController packageRestController;

    private Package testPackage;
    private PackageResponseDTO packageResponse;
    private PackageDetailResponseDTO packageDetail;
    private CreatePackageRequestDTO createRequest;
    private UpdatePackageRequestDTO updateRequest;
    private ProcessPackageResponseDTO processResponse;
    private ConfirmPaymentRequestDTO confirmPaymentRequest;

    @BeforeEach
    void setUp() {
        String packageId = "PKG-001";
        String userId = UUID.randomUUID().toString();

        testPackage = Package.builder()
                .id(packageId)
                .packageName("Bali Tour Package")
                .userId(userId)
                .quota(10)
                .startDate(LocalDateTime.of(2024, 6, 1, 8, 0))
                .endDate(LocalDateTime.of(2024, 6, 7, 20, 0))
                .price(5000000L)
                .status("Pending")
                .build();

        packageResponse = PackageResponseDTO.builder()
                .id(packageId)
                .packageName("Bali Tour Package")
                .userId(userId)
                .quota(10)
                .startDate(LocalDateTime.of(2024, 6, 1, 8, 0))
                .endDate(LocalDateTime.of(2024, 6, 7, 20, 0))
                .status("Pending")
                .totalPrice(5000000L)
                .build();

        packageDetail = PackageDetailResponseDTO.builder()
                .id(packageId)
                .packageName("Bali Tour Package")
                .userId(userId)
                .quota(10)
                .startDate(LocalDateTime.of(2024, 6, 1, 8, 0))
                .endDate(LocalDateTime.of(2024, 6, 7, 20, 0))
                .status("Pending")
                .totalPrice(5000000L)
                .listPlan(Arrays.asList())
                .build();

        createRequest = new CreatePackageRequestDTO();
        createRequest.setPackageName("Bali Tour Package");
        createRequest.setQuota(10);
        createRequest.setStartDate(LocalDateTime.of(2024, 6, 1, 8, 0));
        createRequest.setEndDate(LocalDateTime.of(2024, 6, 7, 20, 0));

        updateRequest = new UpdatePackageRequestDTO();
        updateRequest.setPackageName("Updated Bali Tour");
        updateRequest.setQuota(15);
        updateRequest.setStartDate(LocalDateTime.of(2024, 7, 1, 8, 0));
        updateRequest.setEndDate(LocalDateTime.of(2024, 7, 7, 20, 0));

        processResponse = ProcessPackageResponseDTO.builder()
                .packageId(packageId)
                .packageName("Bali Tour Package")
                .status("Waiting for Payment")
                .message("Package processed successfully")
                .build();

        confirmPaymentRequest = new ConfirmPaymentRequestDTO();
        confirmPaymentRequest.setServiceReferenceId(packageId);
        confirmPaymentRequest.setCustomerId(userId);
    }

    // ==================== CREATE PACKAGE TESTS ====================
    @Nested
    @DisplayName("createPackage Tests")
    class CreatePackageTests {

        @Test
        @DisplayName("Should create package successfully")
        void createPackage_Success() {
            when(packageRestService.createPackage(any(CreatePackageRequestDTO.class)))
                    .thenReturn(testPackage);

            ResponseEntity<BaseResponseDTO<Package>> response = 
                    packageRestController.createPackage(createRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            assertEquals(HttpStatus.CREATED.value(), response.getBody().getStatus());
            assertEquals("Package created successfully", response.getBody().getMessage());
            assertEquals("PKG-001", response.getBody().getData().getId());
            assertNotNull(response.getBody().getTimestamp());

            verify(packageRestService, times(1)).createPackage(any(CreatePackageRequestDTO.class));
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when IllegalArgumentException")
        void createPackage_BadRequest() {
            when(packageRestService.createPackage(any(CreatePackageRequestDTO.class)))
                    .thenThrow(new IllegalArgumentException("Invalid package data"));

            ResponseEntity<BaseResponseDTO<Package>> response = 
                    packageRestController.createPackage(createRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
            assertEquals("Invalid package data", response.getBody().getMessage());
            assertNull(response.getBody().getData());

            verify(packageRestService, times(1)).createPackage(any(CreatePackageRequestDTO.class));
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void createPackage_InternalServerError() {
            when(packageRestService.createPackage(any(CreatePackageRequestDTO.class)))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseEntity<BaseResponseDTO<Package>> response = 
                    packageRestController.createPackage(createRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("Failed to create package"));
            assertNull(response.getBody().getData());

            verify(packageRestService, times(1)).createPackage(any(CreatePackageRequestDTO.class));
        }
    }

    // ==================== GET ALL PACKAGES TESTS ====================
    @Nested
    @DisplayName("getAllPackages Tests")
    class GetAllPackagesTests {

        @Test
        @DisplayName("Should get all packages successfully")
        void getAllPackages_Success() {
            List<PackageResponseDTO> packages = Arrays.asList(packageResponse);
            when(packageRestService.getAllPackages()).thenReturn(packages);

            ResponseEntity<BaseResponseDTO<List<PackageResponseDTO>>> response = 
                    packageRestController.getAllPackages();

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Successfully retrieved all packages", response.getBody().getMessage());
            assertEquals(1, response.getBody().getData().size());

            verify(packageRestService, times(1)).getAllPackages();
        }

        @Test
        @DisplayName("Should return empty list when no packages")
        void getAllPackages_Empty() {
            when(packageRestService.getAllPackages()).thenReturn(Arrays.asList());

            ResponseEntity<BaseResponseDTO<List<PackageResponseDTO>>> response = 
                    packageRestController.getAllPackages();

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertTrue(response.getBody().getData().isEmpty());

            verify(packageRestService, times(1)).getAllPackages();
        }

        @Test
        @DisplayName("Should return NOT_FOUND when IllegalArgumentException")
        void getAllPackages_NotFound() {
            when(packageRestService.getAllPackages())
                    .thenThrow(new IllegalArgumentException("No packages found"));

            ResponseEntity<BaseResponseDTO<List<PackageResponseDTO>>> response = 
                    packageRestController.getAllPackages();

            assertNotNull(response);
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
            assertEquals("No packages found", response.getBody().getMessage());

            verify(packageRestService, times(1)).getAllPackages();
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void getAllPackages_InternalServerError() {
            when(packageRestService.getAllPackages())
                    .thenThrow(new RuntimeException("Database error"));

            ResponseEntity<BaseResponseDTO<List<PackageResponseDTO>>> response = 
                    packageRestController.getAllPackages();

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("Failed to retrieve packages"));

            verify(packageRestService, times(1)).getAllPackages();
        }
    }

    // ==================== GET PACKAGE BY ID TESTS ====================
    @Nested
    @DisplayName("getPackageById Tests")
    class GetPackageByIdTests {

        @Test
        @DisplayName("Should get package by ID successfully")
        void getPackageById_Success() {
            when(packageRestService.getPackageById("PKG-001")).thenReturn(packageDetail);

            ResponseEntity<BaseResponseDTO<PackageDetailResponseDTO>> response = 
                    packageRestController.getPackageById("PKG-001");

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Successfully retrieved package details", response.getBody().getMessage());
            assertEquals("PKG-001", response.getBody().getData().getId());

            verify(packageRestService, times(1)).getPackageById("PKG-001");
        }

        @Test
        @DisplayName("Should return NOT_FOUND when package not found")
        void getPackageById_NotFound() {
            when(packageRestService.getPackageById("INVALID"))
                    .thenThrow(new IllegalArgumentException("Package not found"));

            ResponseEntity<BaseResponseDTO<PackageDetailResponseDTO>> response = 
                    packageRestController.getPackageById("INVALID");

            assertNotNull(response);
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
            assertEquals("Package not found", response.getBody().getMessage());
            assertNull(response.getBody().getData());

            verify(packageRestService, times(1)).getPackageById("INVALID");
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void getPackageById_InternalServerError() {
            when(packageRestService.getPackageById(anyString()))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseEntity<BaseResponseDTO<PackageDetailResponseDTO>> response = 
                    packageRestController.getPackageById("PKG-001");

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("Failed to retrieve package details"));

            verify(packageRestService, times(1)).getPackageById("PKG-001");
        }
    }

    // ==================== DELETE PACKAGE TESTS ====================
    @Nested
    @DisplayName("deletePackage Tests")
    class DeletePackageTests {

        @Test
        @DisplayName("Should delete package successfully")
        void deletePackage_Success() {
            when(packageRestService.deletePackage("PKG-001")).thenReturn(testPackage);

            ResponseEntity<BaseResponseDTO<Package>> response = 
                    packageRestController.deletePackage("PKG-001");

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Package deleted successfully", response.getBody().getMessage());
            assertEquals("PKG-001", response.getBody().getData().getId());

            verify(packageRestService, times(1)).deletePackage("PKG-001");
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when IllegalArgumentException")
        void deletePackage_BadRequest() {
            when(packageRestService.deletePackage("INVALID"))
                    .thenThrow(new IllegalArgumentException("Package not found"));

            ResponseEntity<BaseResponseDTO<Package>> response = 
                    packageRestController.deletePackage("INVALID");

            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Package not found", response.getBody().getMessage());

            verify(packageRestService, times(1)).deletePackage("INVALID");
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void deletePackage_InternalServerError() {
            when(packageRestService.deletePackage(anyString()))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseEntity<BaseResponseDTO<Package>> response = 
                    packageRestController.deletePackage("PKG-001");

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("Failed to delete package"));

            verify(packageRestService, times(1)).deletePackage("PKG-001");
        }
    }

    // ==================== GET PACKAGE FOR EDIT TESTS ====================
    @Nested
    @DisplayName("getPackageForEdit Tests")
    class GetPackageForEditTests {

        @Test
        @DisplayName("Should get package for edit successfully")
        void getPackageForEdit_Success() {
            when(packageRestService.getPackageById("PKG-001")).thenReturn(packageDetail);

            ResponseEntity<BaseResponseDTO<PackageDetailResponseDTO>> response = 
                    packageRestController.getPackageForEdit("PKG-001");

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Successfully retrieved package for editing", response.getBody().getMessage());
            assertEquals("PKG-001", response.getBody().getData().getId());

            verify(packageRestService, times(1)).getPackageById("PKG-001");
        }

        @Test
        @DisplayName("Should return NOT_FOUND when package not found")
        void getPackageForEdit_NotFound() {
            when(packageRestService.getPackageById("INVALID"))
                    .thenThrow(new IllegalArgumentException("Package not found"));

            ResponseEntity<BaseResponseDTO<PackageDetailResponseDTO>> response = 
                    packageRestController.getPackageForEdit("INVALID");

            assertNotNull(response);
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
            assertEquals("Package not found", response.getBody().getMessage());

            verify(packageRestService, times(1)).getPackageById("INVALID");
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void getPackageForEdit_InternalServerError() {
            when(packageRestService.getPackageById(anyString()))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseEntity<BaseResponseDTO<PackageDetailResponseDTO>> response = 
                    packageRestController.getPackageForEdit("PKG-001");

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("Failed to retrieve package"));

            verify(packageRestService, times(1)).getPackageById("PKG-001");
        }
    }

    // ==================== UPDATE PACKAGE TESTS ====================
    @Nested
    @DisplayName("updatePackage Tests")
    class UpdatePackageTests {

        @Test
        @DisplayName("Should update package successfully")
        void updatePackage_Success() {
            Package updatedPackage = Package.builder()
                    .id("PKG-001")
                    .packageName("Updated Bali Tour")
                    .quota(15)
                    .build();
            when(packageRestService.updatePackage(eq("PKG-001"), any(UpdatePackageRequestDTO.class)))
                    .thenReturn(updatedPackage);

            ResponseEntity<BaseResponseDTO<Package>> response = 
                    packageRestController.updatePackage("PKG-001", updateRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Package updated successfully", response.getBody().getMessage());
            assertEquals("Updated Bali Tour", response.getBody().getData().getPackageName());

            verify(packageRestService, times(1)).updatePackage(eq("PKG-001"), any(UpdatePackageRequestDTO.class));
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when IllegalArgumentException")
        void updatePackage_BadRequest() {
            when(packageRestService.updatePackage(anyString(), any(UpdatePackageRequestDTO.class)))
                    .thenThrow(new IllegalArgumentException("Invalid update data"));

            ResponseEntity<BaseResponseDTO<Package>> response = 
                    packageRestController.updatePackage("PKG-001", updateRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Invalid update data", response.getBody().getMessage());

            verify(packageRestService, times(1)).updatePackage(anyString(), any(UpdatePackageRequestDTO.class));
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void updatePackage_InternalServerError() {
            when(packageRestService.updatePackage(anyString(), any(UpdatePackageRequestDTO.class)))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseEntity<BaseResponseDTO<Package>> response = 
                    packageRestController.updatePackage("PKG-001", updateRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("Failed to update package"));

            verify(packageRestService, times(1)).updatePackage(anyString(), any(UpdatePackageRequestDTO.class));
        }
    }

    // ==================== PROCESS PACKAGE TESTS ====================
    @Nested
    @DisplayName("processPackage Tests")
    class ProcessPackageTests {

        @Test
        @DisplayName("Should process package successfully")
        void processPackage_Success() {
            when(packageRestService.processPackage("PKG-001")).thenReturn(processResponse);

            ResponseEntity<BaseResponseDTO<ProcessPackageResponseDTO>> response = 
                    packageRestController.processPackage("PKG-001");

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Package processed successfully", response.getBody().getMessage());
            assertEquals("PKG-001", response.getBody().getData().getPackageId());
            assertEquals("Waiting for Payment", response.getBody().getData().getStatus());

            verify(packageRestService, times(1)).processPackage("PKG-001");
        }

        @Test
        @DisplayName("Should return NOT_FOUND when package not found")
        void processPackage_NotFound() {
            when(packageRestService.processPackage("INVALID"))
                    .thenThrow(new IllegalArgumentException("Package not found"));

            ResponseEntity<BaseResponseDTO<ProcessPackageResponseDTO>> response = 
                    packageRestController.processPackage("INVALID");

            assertNotNull(response);
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
            assertEquals("Package not found", response.getBody().getMessage());
            assertNull(response.getBody().getData());

            verify(packageRestService, times(1)).processPackage("INVALID");
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when IllegalStateException")
        void processPackage_BadRequest() {
            when(packageRestService.processPackage("PKG-001"))
                    .thenThrow(new IllegalStateException("Package already processed"));

            ResponseEntity<BaseResponseDTO<ProcessPackageResponseDTO>> response = 
                    packageRestController.processPackage("PKG-001");

            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Package already processed", response.getBody().getMessage());
            assertNull(response.getBody().getData());

            verify(packageRestService, times(1)).processPackage("PKG-001");
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void processPackage_InternalServerError() {
            when(packageRestService.processPackage(anyString()))
                    .thenThrow(new RuntimeException("Service unavailable"));

            ResponseEntity<BaseResponseDTO<ProcessPackageResponseDTO>> response = 
                    packageRestController.processPackage("PKG-001");

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertEquals("An error occurred while processing package", response.getBody().getMessage());

            verify(packageRestService, times(1)).processPackage("PKG-001");
        }
    }

    // ==================== GET PROCESSED PACKAGES BY USER ID TESTS ====================
    @Nested
    @DisplayName("getProcessedPackagesByUserId Tests")
    class GetProcessedPackagesByUserIdTests {

        @Test
        @DisplayName("Should get processed packages by user ID successfully")
        void getProcessedPackagesByUserId_Success() {
            List<PackageResponseDTO> packages = Arrays.asList(packageResponse);
            when(packageRestService.getProcessedPackagesByUserId(anyString())).thenReturn(packages);

            ResponseEntity<BaseResponseDTO<List<PackageResponseDTO>>> response = 
                    packageRestController.getProcessedPackagesByUserId("user-123");

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Successfully retrieved processed packages for user", response.getBody().getMessage());
            assertEquals(1, response.getBody().getData().size());

            verify(packageRestService, times(1)).getProcessedPackagesByUserId("user-123");
        }

        @Test
        @DisplayName("Should return empty list when no processed packages")
        void getProcessedPackagesByUserId_Empty() {
            when(packageRestService.getProcessedPackagesByUserId(anyString())).thenReturn(Arrays.asList());

            ResponseEntity<BaseResponseDTO<List<PackageResponseDTO>>> response = 
                    packageRestController.getProcessedPackagesByUserId("user-123");

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertTrue(response.getBody().getData().isEmpty());

            verify(packageRestService, times(1)).getProcessedPackagesByUserId("user-123");
        }

        @Test
        @DisplayName("Should return NOT_FOUND when user not found")
        void getProcessedPackagesByUserId_NotFound() {
            when(packageRestService.getProcessedPackagesByUserId("invalid-user"))
                    .thenThrow(new IllegalArgumentException("User not found"));

            ResponseEntity<BaseResponseDTO<List<PackageResponseDTO>>> response = 
                    packageRestController.getProcessedPackagesByUserId("invalid-user");

            assertNotNull(response);
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
            assertEquals("User not found", response.getBody().getMessage());

            verify(packageRestService, times(1)).getProcessedPackagesByUserId("invalid-user");
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void getProcessedPackagesByUserId_InternalServerError() {
            when(packageRestService.getProcessedPackagesByUserId(anyString()))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseEntity<BaseResponseDTO<List<PackageResponseDTO>>> response = 
                    packageRestController.getProcessedPackagesByUserId("user-123");

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("Failed to retrieve processed packages"));

            verify(packageRestService, times(1)).getProcessedPackagesByUserId("user-123");
        }
    }

    // ==================== CONFIRM PAYMENT TESTS ====================
    @Nested
    @DisplayName("confirmPayment Tests")
    class ConfirmPaymentTests {

        @Test
        @DisplayName("Should confirm payment successfully")
        void confirmPayment_Success() {
            Package confirmedPackage = Package.builder()
                    .id("PKG-001")
                    .packageName("Bali Tour Package")
                    .status("Payment Confirmed")
                    .userId(confirmPaymentRequest.getCustomerId())
                    .build();
            when(packageRestService.confirmPayment(any(ConfirmPaymentRequestDTO.class)))
                    .thenReturn(confirmedPackage);

            ResponseEntity<BaseResponseDTO<Package>> response = 
                    packageRestController.confirmPayment(confirmPaymentRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Payment confirmed successfully", response.getBody().getMessage());
            assertEquals("Payment Confirmed", response.getBody().getData().getStatus());

            verify(packageRestService, times(1)).confirmPayment(any(ConfirmPaymentRequestDTO.class));
        }

        @Test
        @DisplayName("Should return NOT_FOUND when package not found")
        void confirmPayment_NotFound() {
            when(packageRestService.confirmPayment(any(ConfirmPaymentRequestDTO.class)))
                    .thenThrow(new IllegalArgumentException("Package not found"));

            ResponseEntity<BaseResponseDTO<Package>> response = 
                    packageRestController.confirmPayment(confirmPaymentRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
            assertEquals("Package not found", response.getBody().getMessage());

            verify(packageRestService, times(1)).confirmPayment(any(ConfirmPaymentRequestDTO.class));
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when IllegalStateException")
        void confirmPayment_BadRequest() {
            when(packageRestService.confirmPayment(any(ConfirmPaymentRequestDTO.class)))
                    .thenThrow(new IllegalStateException("Payment already confirmed"));

            ResponseEntity<BaseResponseDTO<Package>> response = 
                    packageRestController.confirmPayment(confirmPaymentRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Payment already confirmed", response.getBody().getMessage());

            verify(packageRestService, times(1)).confirmPayment(any(ConfirmPaymentRequestDTO.class));
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void confirmPayment_InternalServerError() {
            when(packageRestService.confirmPayment(any(ConfirmPaymentRequestDTO.class)))
                    .thenThrow(new RuntimeException("Payment service unavailable"));

            ResponseEntity<BaseResponseDTO<Package>> response = 
                    packageRestController.confirmPayment(confirmPaymentRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("Failed to confirm payment"));

            verify(packageRestService, times(1)).confirmPayment(any(ConfirmPaymentRequestDTO.class));
        }
    }
}
