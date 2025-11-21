// package apap.ti._5.tour_package_2306219575_be.restcontroller;

// import apap.ti._5.tour_package_2306219575_be.model.Package;
// import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.CreatePackageRequestDTO;
// import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.UpdatePackageRequestDTO;
// import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;
// import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.PackageDetailResponseDTO;
// import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.PackageResponseDTO;
// import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.ProcessPackageResponseDTO;
// import apap.ti._5.tour_package_2306219575_be.restservice.PackageRestService;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.mockito.junit.jupiter.MockitoExtension;
// import org.springframework.http.HttpStatus;
// import org.springframework.http.ResponseEntity;

// import java.time.LocalDateTime;
// import java.util.Arrays;
// import java.util.List;

// import static org.junit.jupiter.api.Assertions.*;
// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.ArgumentMatchers.eq;
// import static org.mockito.Mockito.*;

// @ExtendWith(MockitoExtension.class)
// class PackageRestControllerTest {

//     @Mock
//     private PackageRestService packageRestService;

//     @InjectMocks
//     private PackageRestController packageRestController;

//     private Package testPackage;
//     private CreatePackageRequestDTO createDTO;
//     private UpdatePackageRequestDTO updateDTO;
//     private PackageResponseDTO packageResponseDTO;
//     private PackageDetailResponseDTO packageDetailResponseDTO;
//     private ProcessPackageResponseDTO processPackageResponseDTO;

//     @BeforeEach
//     void setUp() {
//         // Setup test data
//         testPackage = Package.builder()
//                 .id("PACK-USER123-001")
//                 .packageName("Test Package")
//                 .userId("user123")
//                 .quota(10)
//                 .startDate(LocalDateTime.of(2024, 1, 1, 0, 0))
//                 .endDate(LocalDateTime.of(2024, 1, 10, 0, 0))
//                 .price(5000000L)
//                 .status("Pending")
//                 .build();

//         createDTO = new CreatePackageRequestDTO();
//         createDTO.setPackageName("Test Package");
//         createDTO.setUserId("user123");
//         createDTO.setQuota(10);
//         createDTO.setStartDate(LocalDateTime.of(2024, 1, 1, 0, 0));
//         createDTO.setEndDate(LocalDateTime.of(2024, 1, 10, 0, 0));

//         updateDTO = new UpdatePackageRequestDTO();
//         updateDTO.setPackageName("Updated Package");
//         updateDTO.setQuota(15);
//         updateDTO.setStartDate(LocalDateTime.of(2024, 1, 1, 0, 0));
//         updateDTO.setEndDate(LocalDateTime.of(2024, 1, 15, 0, 0));

//         packageResponseDTO = PackageResponseDTO.builder()
//                 .id("PACK-USER123-001")
//                 .packageName("Test Package")
//                 .userId("user123")
//                 .quota(10)
//                 .startDate(LocalDateTime.of(2024, 1, 1, 0, 0))
//                 .endDate(LocalDateTime.of(2024, 1, 10, 0, 0))
//                 .totalPrice(5000000L)
//                 .status("Pending")
//                 .build();

//         packageDetailResponseDTO = PackageDetailResponseDTO.builder()
//                 .id("PACK-USER123-001")
//                 .packageName("Test Package")
//                 .userId("user123")
//                 .quota(10)
//                 .startDate(LocalDateTime.of(2024, 1, 1, 0, 0))
//                 .endDate(LocalDateTime.of(2024, 1, 10, 0, 0))
//                 .totalPrice(5000000L)
//                 .status("Pending")
//                 .listPlan(Arrays.asList())
//                 .build();

//         processPackageResponseDTO = ProcessPackageResponseDTO.builder()
//                 .packageId("PACK-USER123-001")
//                 .packageName("Test Package")
//                 .status("Approved")
//                 .message("Package approved successfully")
//                 .build();
//     }

//     // ===== CREATE PACKAGE TESTS =====
    
//     @Test
//     void testCreatePackage_Success() {
//         when(packageRestService.createPackage(any(CreatePackageRequestDTO.class)))
//                 .thenReturn(testPackage);

//         ResponseEntity<BaseResponseDTO<Package>> response = packageRestController.createPackage(createDTO);

//         assertEquals(HttpStatus.CREATED, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(201, response.getBody().getStatus());
//         assertEquals("Package created successfully", response.getBody().getMessage());
//         assertEquals(testPackage, response.getBody().getData());
//         assertNotNull(response.getBody().getTimestamp());

//         verify(packageRestService, times(1)).createPackage(any(CreatePackageRequestDTO.class));
//     }

//     @Test
//     void testCreatePackage_IllegalArgumentException() {
//         when(packageRestService.createPackage(any(CreatePackageRequestDTO.class)))
//                 .thenThrow(new IllegalArgumentException("Package name is required"));

//         ResponseEntity<BaseResponseDTO<Package>> response = packageRestController.createPackage(createDTO);

//         assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(400, response.getBody().getStatus());
//         assertEquals("Package name is required", response.getBody().getMessage());
//         assertNull(response.getBody().getData());
//         assertNotNull(response.getBody().getTimestamp());

//         verify(packageRestService, times(1)).createPackage(any(CreatePackageRequestDTO.class));
//     }

//     @Test
//     void testCreatePackage_RuntimeException() {
//         when(packageRestService.createPackage(any(CreatePackageRequestDTO.class)))
//                 .thenThrow(new RuntimeException("Database connection failed"));

//         ResponseEntity<BaseResponseDTO<Package>> response = packageRestController.createPackage(createDTO);

//         assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(500, response.getBody().getStatus());
//         assertTrue(response.getBody().getMessage().contains("Failed to create package"));
//         assertNull(response.getBody().getData());
//         assertNotNull(response.getBody().getTimestamp());

//         verify(packageRestService, times(1)).createPackage(any(CreatePackageRequestDTO.class));
//     }

//     // ===== GET ALL PACKAGES TESTS =====
    
//     @Test
//     void testGetAllPackages_Success() {
//         List<PackageResponseDTO> packages = Arrays.asList(packageResponseDTO);
//         when(packageRestService.getAllPackages()).thenReturn(packages);

//         ResponseEntity<BaseResponseDTO<List<PackageResponseDTO>>> response = 
//                 packageRestController.getAllPackages();

//         assertEquals(HttpStatus.OK, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(200, response.getBody().getStatus());
//         assertEquals("Successfully retrieved all packages", response.getBody().getMessage());
//         assertEquals(1, response.getBody().getData().size());
//         assertNotNull(response.getBody().getTimestamp());

//         verify(packageRestService, times(1)).getAllPackages();
//     }

//     @Test
//     void testGetAllPackages_IllegalArgumentException() {
//         when(packageRestService.getAllPackages())
//                 .thenThrow(new IllegalArgumentException("No packages found"));

//         ResponseEntity<BaseResponseDTO<List<PackageResponseDTO>>> response = 
//                 packageRestController.getAllPackages();

//         assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(404, response.getBody().getStatus());
//         assertEquals("No packages found", response.getBody().getMessage());
//         assertNull(response.getBody().getData());
//         assertNotNull(response.getBody().getTimestamp());

//         verify(packageRestService, times(1)).getAllPackages();
//     }

//     @Test
//     void testGetAllPackages_RuntimeException() {
//         when(packageRestService.getAllPackages())
//                 .thenThrow(new RuntimeException("Database error"));

//         ResponseEntity<BaseResponseDTO<List<PackageResponseDTO>>> response = 
//                 packageRestController.getAllPackages();

//         assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(500, response.getBody().getStatus());
//         assertTrue(response.getBody().getMessage().contains("Failed to retrieve packages"));
//         assertNull(response.getBody().getData());
//         assertNotNull(response.getBody().getTimestamp());

//         verify(packageRestService, times(1)).getAllPackages();
//     }

//     // ===== GET PACKAGE BY ID TESTS =====
    
//     @Test
//     void testGetPackageById_Success() {
//         when(packageRestService.getPackageById("PACK-USER123-001"))
//                 .thenReturn(packageDetailResponseDTO);

//         ResponseEntity<BaseResponseDTO<PackageDetailResponseDTO>> response = 
//                 packageRestController.getPackageById("PACK-USER123-001");

//         assertEquals(HttpStatus.OK, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(200, response.getBody().getStatus());
//         assertEquals("Successfully retrieved package details", response.getBody().getMessage());
//         assertEquals(packageDetailResponseDTO, response.getBody().getData());
//         assertNotNull(response.getBody().getTimestamp());

//         verify(packageRestService, times(1)).getPackageById("PACK-USER123-001");
//     }

//     @Test
//     void testGetPackageById_IllegalArgumentException() {
//         when(packageRestService.getPackageById("INVALID-ID"))
//                 .thenThrow(new IllegalArgumentException("Package not found with id: INVALID-ID"));

//         ResponseEntity<BaseResponseDTO<PackageDetailResponseDTO>> response = 
//                 packageRestController.getPackageById("INVALID-ID");

//         assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(404, response.getBody().getStatus());
//         assertEquals("Package not found with id: INVALID-ID", response.getBody().getMessage());
//         assertNull(response.getBody().getData());
//         assertNotNull(response.getBody().getTimestamp());

//         verify(packageRestService, times(1)).getPackageById("INVALID-ID");
//     }

//     @Test
//     void testGetPackageById_RuntimeException() {
//         when(packageRestService.getPackageById("PACK-USER123-001"))
//                 .thenThrow(new RuntimeException("Unexpected error"));

//         ResponseEntity<BaseResponseDTO<PackageDetailResponseDTO>> response = 
//                 packageRestController.getPackageById("PACK-USER123-001");

//         assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(500, response.getBody().getStatus());
//         assertTrue(response.getBody().getMessage().contains("Failed to retrieve package details"));
//         assertNull(response.getBody().getData());
//         assertNotNull(response.getBody().getTimestamp());

//         verify(packageRestService, times(1)).getPackageById("PACK-USER123-001");
//     }

//     // ===== DELETE PACKAGE TESTS =====
    
//     @Test
//     void testDeletePackage_Success() {
//         Package deletedPackage = Package.builder()
//                 .id("PACK-USER123-001")
//                 .packageName("Test Package")
//                 .userId("user123")
//                 .quota(10)
//                 .startDate(LocalDateTime.of(2024, 1, 1, 0, 0))
//                 .endDate(LocalDateTime.of(2024, 1, 10, 0, 0))
//                 .price(0L)
//                 .status("Deleted")
//                 .build();

//         when(packageRestService.deletePackage("PACK-USER123-001"))
//                 .thenReturn(deletedPackage);

//         ResponseEntity<BaseResponseDTO<Package>> response = 
//                 packageRestController.deletePackage("PACK-USER123-001");

//         assertEquals(HttpStatus.OK, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(200, response.getBody().getStatus());
//         assertEquals("Package deleted successfully", response.getBody().getMessage());
//         assertEquals(deletedPackage, response.getBody().getData());
//         assertNotNull(response.getBody().getTimestamp());

//         verify(packageRestService, times(1)).deletePackage("PACK-USER123-001");
//     }

//     @Test
//     void testDeletePackage_IllegalArgumentException() {
//         when(packageRestService.deletePackage("PACK-USER123-001"))
//                 .thenThrow(new IllegalArgumentException("Only packages with status 'Pending' can be deleted"));

//         ResponseEntity<BaseResponseDTO<Package>> response = 
//                 packageRestController.deletePackage("PACK-USER123-001");

//         assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(400, response.getBody().getStatus());
//         assertEquals("Only packages with status 'Pending' can be deleted", response.getBody().getMessage());
//         assertNull(response.getBody().getData());
//         assertNotNull(response.getBody().getTimestamp());

//         verify(packageRestService, times(1)).deletePackage("PACK-USER123-001");
//     }

//     @Test
//     void testDeletePackage_RuntimeException() {
//         when(packageRestService.deletePackage("PACK-USER123-001"))
//                 .thenThrow(new RuntimeException("Database error"));

//         ResponseEntity<BaseResponseDTO<Package>> response = 
//                 packageRestController.deletePackage("PACK-USER123-001");

//         assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(500, response.getBody().getStatus());
//         assertTrue(response.getBody().getMessage().contains("Failed to delete package"));
//         assertNull(response.getBody().getData());
//         assertNotNull(response.getBody().getTimestamp());

//         verify(packageRestService, times(1)).deletePackage("PACK-USER123-001");
//     }

//     // ===== GET PACKAGE FOR EDIT TESTS =====
    
//     @Test
//     void testGetPackageForEdit_Success() {
//         when(packageRestService.getPackageById("PACK-USER123-001"))
//                 .thenReturn(packageDetailResponseDTO);

//         ResponseEntity<BaseResponseDTO<PackageDetailResponseDTO>> response = 
//                 packageRestController.getPackageForEdit("PACK-USER123-001");

//         assertEquals(HttpStatus.OK, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(200, response.getBody().getStatus());
//         assertEquals("Successfully retrieved package for editing", response.getBody().getMessage());
//         assertEquals(packageDetailResponseDTO, response.getBody().getData());
//         assertNotNull(response.getBody().getTimestamp());

//         verify(packageRestService, times(1)).getPackageById("PACK-USER123-001");
//     }

//     @Test
//     void testGetPackageForEdit_IllegalArgumentException() {
//         when(packageRestService.getPackageById("INVALID-ID"))
//                 .thenThrow(new IllegalArgumentException("Package not found with id: INVALID-ID"));

//         ResponseEntity<BaseResponseDTO<PackageDetailResponseDTO>> response = 
//                 packageRestController.getPackageForEdit("INVALID-ID");

//         assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(404, response.getBody().getStatus());
//         assertEquals("Package not found with id: INVALID-ID", response.getBody().getMessage());
//         assertNull(response.getBody().getData());
//         assertNotNull(response.getBody().getTimestamp());

//         verify(packageRestService, times(1)).getPackageById("INVALID-ID");
//     }

//     @Test
//     void testGetPackageForEdit_RuntimeException() {
//         when(packageRestService.getPackageById("PACK-USER123-001"))
//                 .thenThrow(new RuntimeException("Server error"));

//         ResponseEntity<BaseResponseDTO<PackageDetailResponseDTO>> response = 
//                 packageRestController.getPackageForEdit("PACK-USER123-001");

//         assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(500, response.getBody().getStatus());
//         assertTrue(response.getBody().getMessage().contains("Failed to retrieve package"));
//         assertNull(response.getBody().getData());
//         assertNotNull(response.getBody().getTimestamp());

//         verify(packageRestService, times(1)).getPackageById("PACK-USER123-001");
//     }

//     // ===== UPDATE PACKAGE TESTS =====
    
//     @Test
//     void testUpdatePackage_Success() {
//         Package updatedPackage = Package.builder()
//                 .id("PACK-USER123-001")
//                 .packageName("Updated Package")
//                 .userId("user123")
//                 .quota(15)
//                 .startDate(LocalDateTime.of(2024, 1, 1, 0, 0))
//                 .endDate(LocalDateTime.of(2024, 1, 15, 0, 0))
//                 .price(6000000L)
//                 .status("Pending")
//                 .build();

//         when(packageRestService.updatePackage(eq("PACK-USER123-001"), any(UpdatePackageRequestDTO.class)))
//                 .thenReturn(updatedPackage);

//         ResponseEntity<BaseResponseDTO<Package>> response = 
//                 packageRestController.updatePackage("PACK-USER123-001", updateDTO);

//         assertEquals(HttpStatus.OK, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(200, response.getBody().getStatus());
//         assertEquals("Package updated successfully", response.getBody().getMessage());
//         assertEquals(updatedPackage, response.getBody().getData());
//         assertNotNull(response.getBody().getTimestamp());

//         verify(packageRestService, times(1))
//                 .updatePackage(eq("PACK-USER123-001"), any(UpdatePackageRequestDTO.class));
//     }

//     @Test
//     void testUpdatePackage_IllegalArgumentException() {
//         when(packageRestService.updatePackage(eq("PACK-USER123-001"), any(UpdatePackageRequestDTO.class)))
//                 .thenThrow(new IllegalArgumentException("Package name is required"));

//         ResponseEntity<BaseResponseDTO<Package>> response = 
//                 packageRestController.updatePackage("PACK-USER123-001", updateDTO);

//         assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(400, response.getBody().getStatus());
//         assertEquals("Package name is required", response.getBody().getMessage());
//         assertNull(response.getBody().getData());
//         assertNotNull(response.getBody().getTimestamp());

//         verify(packageRestService, times(1))
//                 .updatePackage(eq("PACK-USER123-001"), any(UpdatePackageRequestDTO.class));
//     }

//     @Test
//     void testUpdatePackage_RuntimeException() {
//         when(packageRestService.updatePackage(eq("PACK-USER123-001"), any(UpdatePackageRequestDTO.class)))
//                 .thenThrow(new RuntimeException("Database error"));

//         ResponseEntity<BaseResponseDTO<Package>> response = 
//                 packageRestController.updatePackage("PACK-USER123-001", updateDTO);

//         assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(500, response.getBody().getStatus());
//         assertTrue(response.getBody().getMessage().contains("Failed to update package"));
//         assertNull(response.getBody().getData());
//         assertNotNull(response.getBody().getTimestamp());

//         verify(packageRestService, times(1))
//                 .updatePackage(eq("PACK-USER123-001"), any(UpdatePackageRequestDTO.class));
//     }

//     // ===== PROCESS PACKAGE TESTS =====
    
//     @Test
//     void testProcessPackage_Success() {
//         when(packageRestService.processPackage("PACK-USER123-001"))
//                 .thenReturn(processPackageResponseDTO);

//         ResponseEntity<BaseResponseDTO<ProcessPackageResponseDTO>> response = 
//                 packageRestController.processPackage("PACK-USER123-001");

//         assertEquals(HttpStatus.OK, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(200, response.getBody().getStatus());
//         assertEquals("Package processed successfully", response.getBody().getMessage());
//         assertEquals(processPackageResponseDTO, response.getBody().getData());
//         assertNotNull(response.getBody().getTimestamp());

//         verify(packageRestService, times(1)).processPackage("PACK-USER123-001");
//     }

//     @Test
//     void testProcessPackage_IllegalArgumentException() {
//         when(packageRestService.processPackage("INVALID-ID"))
//                 .thenThrow(new IllegalArgumentException("Package not found with id: INVALID-ID"));

//         ResponseEntity<BaseResponseDTO<ProcessPackageResponseDTO>> response = 
//                 packageRestController.processPackage("INVALID-ID");

//         assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(404, response.getBody().getStatus());
//         assertEquals("Package not found with id: INVALID-ID", response.getBody().getMessage());
//         assertNull(response.getBody().getData());
//         assertNotNull(response.getBody().getTimestamp());

//         verify(packageRestService, times(1)).processPackage("INVALID-ID");
//     }

//     @Test
//     void testProcessPackage_IllegalStateException() {
//         when(packageRestService.processPackage("PACK-USER123-001"))
//                 .thenThrow(new IllegalStateException("Can only process packages with status 'Pending'"));

//         ResponseEntity<BaseResponseDTO<ProcessPackageResponseDTO>> response = 
//                 packageRestController.processPackage("PACK-USER123-001");

//         assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(400, response.getBody().getStatus());
//         assertEquals("Can only process packages with status 'Pending'", response.getBody().getMessage());
//         assertNull(response.getBody().getData());
//         assertNotNull(response.getBody().getTimestamp());

//         verify(packageRestService, times(1)).processPackage("PACK-USER123-001");
//     }

//     @Test
//     void testProcessPackage_RuntimeException() {
//         when(packageRestService.processPackage("PACK-USER123-001"))
//                 .thenThrow(new RuntimeException("Unexpected error"));

//         ResponseEntity<BaseResponseDTO<ProcessPackageResponseDTO>> response = 
//                 packageRestController.processPackage("PACK-USER123-001");

//         assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(500, response.getBody().getStatus());
//         assertEquals("An error occurred while processing package", response.getBody().getMessage());
//         assertNull(response.getBody().getData());
//         assertNotNull(response.getBody().getTimestamp());

//         verify(packageRestService, times(1)).processPackage("PACK-USER123-001");
//     }
// }
