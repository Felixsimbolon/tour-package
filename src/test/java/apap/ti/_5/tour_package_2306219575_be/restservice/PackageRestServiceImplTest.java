package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.*;
import apap.ti._5.tour_package_2306219575_be.model.Package;
import apap.ti._5.tour_package_2306219575_be.repository.*;
import apap.ti._5.tour_package_2306219575_be.restdto.external.BillResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.ConfirmPaymentRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.CreatePackageRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.UpdatePackageRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.PackageDetailResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.PackageResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.ProcessPackageResponseDTO;
import apap.ti._5.tour_package_2306219575_be.security.jwt.JwtUserDetails;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PackageRestServiceImplTest {

    @Mock
    private PackageDb packageDb;

    @Mock
    private PlanDb planDb;

    @Mock
    private OrderedQuantityDb orderedQuantityDb;

    @Mock
    private ActivityDb activityDb;

    @Mock
    private ExternalApiService externalApiService;

    @Mock
    private UserDb userDb;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private PackageRestServiceImpl packageRestService;

    private UUID testUserId;
    private UUID testCustomerUserId;
    private JwtUserDetails customerUserDetails;
    private JwtUserDetails vendorUserDetails;
    private JwtUserDetails superadminUserDetails;
    private Role customerRole;
    private Role vendorRole;
    private EndUser customerUser;
    private EndUser vendorUser;

    @BeforeEach
    void setUp() {
        testUserId = UUID.randomUUID();
        testCustomerUserId = UUID.randomUUID();

        // Setup roles
        customerRole = Role.builder().id(1L).roleName("Customer").build();
        vendorRole = Role.builder().id(2L).roleName("Tour Package Vendor").build();

        // Setup users
        customerUser = EndUser.builder()
                .id(testCustomerUserId)
                .username("customer1")
                .name("Customer One")
                .email("customer@test.com")
                .role(customerRole)
                .saldo(1000000L)
                .build();

        vendorUser = EndUser.builder()
                .id(testUserId)
                .username("vendor1")
                .name("Vendor One")
                .email("vendor@test.com")
                .role(vendorRole)
                .build();

        // Setup JwtUserDetails for different roles
        customerUserDetails = new JwtUserDetails(
                testCustomerUserId, "customer1", "customer@test.com", "Customer One", "Customer");
        vendorUserDetails = new JwtUserDetails(
                testUserId, "vendor1", "vendor@test.com", "Vendor One", "Tour Package Vendor");
        superadminUserDetails = new JwtUserDetails(
                UUID.randomUUID(), "admin", "admin@test.com", "Super Admin", "Superadmin");
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void mockSecurityContext(JwtUserDetails userDetails) {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        SecurityContextHolder.setContext(securityContext);
    }

    private Package createTestPackage(String id, String userId, String status) {
        return Package.builder()
                .id(id)
                .packageName("Test Package")
                .userId(userId)
                .quota(10)
                .startDate(LocalDateTime.now().plusDays(1))
                .endDate(LocalDateTime.now().plusDays(5))
                .price(0L)
                .status(status)
                .listPlan(new ArrayList<>())
                .build();
    }

    private Plan createTestPlan(Package pkg, String status) {
        return Plan.builder()
                .id(UUID.randomUUID())
                .packageEntity(pkg)
                .planName("Test Plan")
                .activityType("Flight")
                .price(100000L)
                .startDate(LocalDateTime.now().plusDays(1))
                .endDate(LocalDateTime.now().plusDays(2))
                .startLocation("Jakarta")
                .endLocation("Bali")
                .status(status)
                .orderedQuantities(new ArrayList<>())
                .build();
    }

    private Activity createTestActivity() {
        return Activity.builder()
                .id("ACT-001")
                .activityName("Flight to Bali")
                .activityItem("Airplane")
                .activityType("Flight")
                .capacity(100)
                .price(500000L)
                .startDate(LocalDateTime.now().plusDays(1))
                .endDate(LocalDateTime.now().plusDays(2))
                .startLocation("Jakarta")
                .endLocation("Bali")
                .createdBy(testUserId)
                .isDeleted(false)
                .build();
    }

    // ==================== CREATE PACKAGE TESTS ====================
    @Nested
    @DisplayName("createPackage Tests")
    class CreatePackageTests {

        @Test
        @DisplayName("Should create package successfully with valid data")
        void createPackage_Success() {
            // Arrange
            mockSecurityContext(customerUserDetails);
            CreatePackageRequestDTO requestDTO = new CreatePackageRequestDTO();
            requestDTO.setPackageName("Bali Tour Package");
            requestDTO.setQuota(10);
            requestDTO.setStartDate(LocalDateTime.now().plusDays(1));
            requestDTO.setEndDate(LocalDateTime.now().plusDays(5));

            when(packageDb.countByDatePattern(anyString())).thenReturn(0L);
            when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // Act
            Package result = packageRestService.createPackage(requestDTO);

            // Assert
            assertNotNull(result);
            assertEquals("Bali Tour Package", result.getPackageName());
            assertEquals(testCustomerUserId.toString(), result.getUserId());
            assertEquals(10, result.getQuota());
            assertEquals("Pending", result.getStatus());
            assertEquals(0L, result.getPrice());
            assertTrue(result.getId().startsWith("PKG-"));
            verify(packageDb).save(any(Package.class));
        }

        @Test
        @DisplayName("Should throw exception when package name is null")
        void createPackage_NullPackageName_ThrowsException() {
            // Arrange
            mockSecurityContext(customerUserDetails);
            CreatePackageRequestDTO requestDTO = new CreatePackageRequestDTO();
            requestDTO.setPackageName(null);
            requestDTO.setQuota(10);
            requestDTO.setStartDate(LocalDateTime.now().plusDays(1));
            requestDTO.setEndDate(LocalDateTime.now().plusDays(5));

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.createPackage(requestDTO)
            );
            assertEquals("Package name is required", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when package name is empty")
        void createPackage_EmptyPackageName_ThrowsException() {
            // Arrange
            mockSecurityContext(customerUserDetails);
            CreatePackageRequestDTO requestDTO = new CreatePackageRequestDTO();
            requestDTO.setPackageName("   ");
            requestDTO.setQuota(10);
            requestDTO.setStartDate(LocalDateTime.now().plusDays(1));
            requestDTO.setEndDate(LocalDateTime.now().plusDays(5));

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.createPackage(requestDTO)
            );
            assertEquals("Package name is required", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when quota is null")
        void createPackage_NullQuota_ThrowsException() {
            // Arrange
            mockSecurityContext(customerUserDetails);
            CreatePackageRequestDTO requestDTO = new CreatePackageRequestDTO();
            requestDTO.setPackageName("Test Package");
            requestDTO.setQuota(null);
            requestDTO.setStartDate(LocalDateTime.now().plusDays(1));
            requestDTO.setEndDate(LocalDateTime.now().plusDays(5));

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.createPackage(requestDTO)
            );
            assertEquals("Quota must be greater than 0", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when quota is zero or negative")
        void createPackage_ZeroQuota_ThrowsException() {
            // Arrange
            mockSecurityContext(customerUserDetails);
            CreatePackageRequestDTO requestDTO = new CreatePackageRequestDTO();
            requestDTO.setPackageName("Test Package");
            requestDTO.setQuota(0);
            requestDTO.setStartDate(LocalDateTime.now().plusDays(1));
            requestDTO.setEndDate(LocalDateTime.now().plusDays(5));

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.createPackage(requestDTO)
            );
            assertEquals("Quota must be greater than 0", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when start date is null")
        void createPackage_NullStartDate_ThrowsException() {
            // Arrange
            mockSecurityContext(customerUserDetails);
            CreatePackageRequestDTO requestDTO = new CreatePackageRequestDTO();
            requestDTO.setPackageName("Test Package");
            requestDTO.setQuota(10);
            requestDTO.setStartDate(null);
            requestDTO.setEndDate(LocalDateTime.now().plusDays(5));

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.createPackage(requestDTO)
            );
            assertEquals("Start date is required", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when end date is null")
        void createPackage_NullEndDate_ThrowsException() {
            // Arrange
            mockSecurityContext(customerUserDetails);
            CreatePackageRequestDTO requestDTO = new CreatePackageRequestDTO();
            requestDTO.setPackageName("Test Package");
            requestDTO.setQuota(10);
            requestDTO.setStartDate(LocalDateTime.now().plusDays(1));
            requestDTO.setEndDate(null);

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.createPackage(requestDTO)
            );
            assertEquals("End date is required", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when start date is in the past")
        void createPackage_PastStartDate_ThrowsException() {
            // Arrange
            mockSecurityContext(customerUserDetails);
            CreatePackageRequestDTO requestDTO = new CreatePackageRequestDTO();
            requestDTO.setPackageName("Test Package");
            requestDTO.setQuota(10);
            requestDTO.setStartDate(LocalDateTime.now().minusDays(1));
            requestDTO.setEndDate(LocalDateTime.now().plusDays(5));

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.createPackage(requestDTO)
            );
            assertEquals("Start date must be in the future or present", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when end date is before start date")
        void createPackage_EndDateBeforeStartDate_ThrowsException() {
            // Arrange
            mockSecurityContext(customerUserDetails);
            CreatePackageRequestDTO requestDTO = new CreatePackageRequestDTO();
            requestDTO.setPackageName("Test Package");
            requestDTO.setQuota(10);
            requestDTO.setStartDate(LocalDateTime.now().plusDays(5));
            requestDTO.setEndDate(LocalDateTime.now().plusDays(1));

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.createPackage(requestDTO)
            );
            assertEquals("End date must be after start date", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when end date equals start date")
        void createPackage_EndDateEqualsStartDate_ThrowsException() {
            // Arrange
            mockSecurityContext(customerUserDetails);
            LocalDateTime sameDate = LocalDateTime.now().plusDays(5);
            CreatePackageRequestDTO requestDTO = new CreatePackageRequestDTO();
            requestDTO.setPackageName("Test Package");
            requestDTO.setQuota(10);
            requestDTO.setStartDate(sameDate);
            requestDTO.setEndDate(sameDate);

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.createPackage(requestDTO)
            );
            assertEquals("End date must be after start date", exception.getMessage());
        }
    }

    // ==================== GET ALL PACKAGES TESTS ====================
    @Nested
    @DisplayName("getAllPackages Tests")
    class GetAllPackagesTests {

        @Test
        @DisplayName("Should return all packages for Superadmin")
        void getAllPackages_Superadmin_ReturnsAll() {
            // Arrange
            mockSecurityContext(superadminUserDetails);
            Package pkg1 = createTestPackage("PKG-001", testCustomerUserId.toString(), "Pending");
            Package pkg2 = createTestPackage("PKG-002", testUserId.toString(), "Pending");
            when(packageDb.findAllNotDeletedSortedByStartDate()).thenReturn(Arrays.asList(pkg1, pkg2));

            // Act
            List<PackageResponseDTO> result = packageRestService.getAllPackages();

            // Assert
            assertNotNull(result);
            assertEquals(2, result.size());
        }

        @Test
        @DisplayName("Should return all packages for Vendor")
        void getAllPackages_Vendor_ReturnsAll() {
            // Arrange
            mockSecurityContext(vendorUserDetails);
            Package pkg1 = createTestPackage("PKG-001", testCustomerUserId.toString(), "Pending");
            Package pkg2 = createTestPackage("PKG-002", testUserId.toString(), "Pending");
            when(packageDb.findAllNotDeletedSortedByStartDate()).thenReturn(Arrays.asList(pkg1, pkg2));

            // Act
            List<PackageResponseDTO> result = packageRestService.getAllPackages();

            // Assert
            assertNotNull(result);
            assertEquals(2, result.size());
        }


        @Test
        @DisplayName("Should throw exception when no packages found")
        void getAllPackages_NoPackages_ThrowsException() {
            // Arrange
            mockSecurityContext(superadminUserDetails);
            when(packageDb.findAllNotDeletedSortedByStartDate()).thenReturn(Collections.emptyList());

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.getAllPackages()
            );
            assertEquals("No packages found", exception.getMessage());
        }
    }

    // ==================== GET PACKAGE BY ID TESTS ====================
    @Nested
    @DisplayName("getPackageById Tests")
    class GetPackageByIdTests {

        @Test
        @DisplayName("Should return package detail for Superadmin")
        void getPackageById_Superadmin_Success() {
            // Arrange
            mockSecurityContext(superadminUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Pending");
            when(packageDb.findByIdWithPlansNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            // Act
            PackageDetailResponseDTO result = packageRestService.getPackageById("PKG-001");

            // Assert
            assertNotNull(result);
            assertEquals("PKG-001", result.getId());
        }

        @Test
        @DisplayName("Should return package detail for Customer viewing own package")
        void getPackageById_CustomerOwnPackage_Success() {
            // Arrange
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Pending");
            when(packageDb.findByIdWithPlansNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            // Act
            PackageDetailResponseDTO result = packageRestService.getPackageById("PKG-001");

            // Assert
            assertNotNull(result);
            assertEquals("PKG-001", result.getId());
        }

        @Test
        @DisplayName("Should return package detail for Customer viewing vendor package")
        void getPackageById_CustomerViewingVendorPackage_Success() {
            // Arrange
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testUserId.toString(), "Pending");
            when(packageDb.findByIdWithPlansNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(userDb.findByIdNotDeleted(testUserId)).thenReturn(Optional.of(vendorUser));

            // Act
            PackageDetailResponseDTO result = packageRestService.getPackageById("PKG-001");

            // Assert
            assertNotNull(result);
            assertEquals("PKG-001", result.getId());
        }

        @Test
        @DisplayName("Should throw exception when Customer tries to view another Customer's package")
        void getPackageById_CustomerViewingOtherCustomerPackage_ThrowsException() {
            // Arrange
            mockSecurityContext(customerUserDetails);
            UUID otherCustomerId = UUID.randomUUID();
            Package pkg = createTestPackage("PKG-001", otherCustomerId.toString(), "Pending");
            EndUser otherCustomer = EndUser.builder()
                    .id(otherCustomerId)
                    .role(customerRole)
                    .build();
            when(packageDb.findByIdWithPlansNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(userDb.findByIdNotDeleted(otherCustomerId)).thenReturn(Optional.of(otherCustomer));

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.getPackageById("PKG-001")
            );
            assertEquals("You are not authorized to view this package", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when package not found")
        void getPackageById_NotFound_ThrowsException() {
            // Arrange
            mockSecurityContext(superadminUserDetails);
            when(packageDb.findByIdWithPlansNotDeleted("PKG-999")).thenReturn(Optional.empty());

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.getPackageById("PKG-999")
            );
            assertEquals("Package not found with id: PKG-999", exception.getMessage());
        }
    }

    // ==================== DELETE PACKAGE TESTS ====================
    @Nested
    @DisplayName("deletePackage Tests")
    class DeletePackageTests {

        @Test
        @DisplayName("Should delete package successfully for owner")
        void deletePackage_OwnerSuccess() {
            // Arrange
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Pending");
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(Collections.emptyList());
            when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // Act
            Package result = packageRestService.deletePackage("PKG-001");

            // Assert
            assertNotNull(result);
            assertEquals("Deleted", result.getStatus());
            assertEquals(0L, result.getPrice());
        }

        @Test
        @DisplayName("Should delete package with plans cascade")
        void deletePackage_WithPlansCascade_Success() {
            // Arrange
            mockSecurityContext(superadminUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Pending");
            OrderedQuantity oq = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(plan)
                    .orderedQuota(5)
                    .deleted(false)
                    .build();

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(Collections.singletonList(plan));
            when(orderedQuantityDb.findByPlanIdNotDeleted(plan.getId())).thenReturn(Collections.singletonList(oq));
            when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(i -> i.getArgument(0));
            when(planDb.save(any(Plan.class))).thenAnswer(i -> i.getArgument(0));
            when(packageDb.save(any(Package.class))).thenAnswer(i -> i.getArgument(0));

            // Act
            Package result = packageRestService.deletePackage("PKG-001");

            // Assert
            assertNotNull(result);
            assertEquals("Deleted", result.getStatus());
            verify(orderedQuantityDb).save(any(OrderedQuantity.class));
            verify(planDb).save(any(Plan.class));
        }

        @Test
        @DisplayName("Should throw exception when Customer tries to delete another's package")
        void deletePackage_CustomerNotOwner_ThrowsException() {
            // Arrange
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testUserId.toString(), "Pending");
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.deletePackage("PKG-001")
            );
            assertEquals("You are not authorized to delete this package", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when package status is not Pending")
        void deletePackage_NotPending_ThrowsException() {
            // Arrange
            mockSecurityContext(superadminUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Processed");
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.deletePackage("PKG-001")
            );
            assertEquals("Only packages with status 'Pending' can be deleted", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when package not found")
        void deletePackage_NotFound_ThrowsException() {
            // Arrange
            mockSecurityContext(superadminUserDetails);
            when(packageDb.findByIdNotDeleted("PKG-999")).thenReturn(Optional.empty());

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.deletePackage("PKG-999")
            );
            assertEquals("Package not found with id: PKG-999", exception.getMessage());
        }
    }

    // ==================== UPDATE PACKAGE TESTS ====================
    @Nested
    @DisplayName("updatePackage Tests")
    class UpdatePackageTests {

        @Test
        @DisplayName("Should update package successfully for owner")
        void updatePackage_OwnerSuccess() {
            // Arrange
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Pending");
            UpdatePackageRequestDTO requestDTO = new UpdatePackageRequestDTO();
            requestDTO.setPackageName("Updated Package Name");
            requestDTO.setQuota(20);
            requestDTO.setStartDate(LocalDateTime.now().plusDays(2));
            requestDTO.setEndDate(LocalDateTime.now().plusDays(10));

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(packageDb.save(any(Package.class))).thenAnswer(i -> i.getArgument(0));

            // Act
            Package result = packageRestService.updatePackage("PKG-001", requestDTO);

            // Assert
            assertNotNull(result);
            assertEquals("Updated Package Name", result.getPackageName());
            assertEquals(20, result.getQuota());
        }

        @Test
        @DisplayName("Should throw exception when Customer tries to update another's package")
        void updatePackage_CustomerNotOwner_ThrowsException() {
            // Arrange
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testUserId.toString(), "Pending");
            UpdatePackageRequestDTO requestDTO = new UpdatePackageRequestDTO();
            requestDTO.setPackageName("Updated");
            requestDTO.setQuota(10);
            requestDTO.setStartDate(LocalDateTime.now().plusDays(1));
            requestDTO.setEndDate(LocalDateTime.now().plusDays(5));

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.updatePackage("PKG-001", requestDTO)
            );
            assertEquals("You are not authorized to update this package", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when package status is not Pending")
        void updatePackage_NotPending_ThrowsException() {
            // Arrange
            mockSecurityContext(superadminUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Processed");
            UpdatePackageRequestDTO requestDTO = new UpdatePackageRequestDTO();
            requestDTO.setPackageName("Updated");
            requestDTO.setQuota(10);
            requestDTO.setStartDate(LocalDateTime.now().plusDays(1));
            requestDTO.setEndDate(LocalDateTime.now().plusDays(5));

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.updatePackage("PKG-001", requestDTO)
            );
            assertEquals("Only packages with status 'Pending' can be edited", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when package has active plans")
        void updatePackage_HasActivePlans_ThrowsException() {
            // Arrange
            mockSecurityContext(superadminUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Pending");
            Plan activePlan = createTestPlan(pkg, "Pending");
            pkg.setListPlan(Collections.singletonList(activePlan));

            UpdatePackageRequestDTO requestDTO = new UpdatePackageRequestDTO();
            requestDTO.setPackageName("Updated");
            requestDTO.setQuota(10);
            requestDTO.setStartDate(LocalDateTime.now().plusDays(1));
            requestDTO.setEndDate(LocalDateTime.now().plusDays(5));

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.updatePackage("PKG-001", requestDTO)
            );
            assertEquals("Cannot edit package that has associated plans", exception.getMessage());
        }

        @Test
        @DisplayName("Should allow update when all plans are deleted")
        void updatePackage_AllPlansDeleted_Success() {
            // Arrange
            mockSecurityContext(superadminUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Pending");
            Plan deletedPlan = createTestPlan(pkg, "Deleted");
            pkg.setListPlan(Collections.singletonList(deletedPlan));

            UpdatePackageRequestDTO requestDTO = new UpdatePackageRequestDTO();
            requestDTO.setPackageName("Updated Package");
            requestDTO.setQuota(15);
            requestDTO.setStartDate(LocalDateTime.now().plusDays(1));
            requestDTO.setEndDate(LocalDateTime.now().plusDays(5));

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(packageDb.save(any(Package.class))).thenAnswer(i -> i.getArgument(0));

            // Act
            Package result = packageRestService.updatePackage("PKG-001", requestDTO);

            // Assert
            assertNotNull(result);
            assertEquals("Updated Package", result.getPackageName());
        }

        @Test
        @DisplayName("Should throw exception when package name is null")
        void updatePackage_NullPackageName_ThrowsException() {
            // Arrange
            mockSecurityContext(superadminUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Pending");
            UpdatePackageRequestDTO requestDTO = new UpdatePackageRequestDTO();
            requestDTO.setPackageName(null);
            requestDTO.setQuota(10);
            requestDTO.setStartDate(LocalDateTime.now().plusDays(1));
            requestDTO.setEndDate(LocalDateTime.now().plusDays(5));

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.updatePackage("PKG-001", requestDTO)
            );
            assertEquals("Package name is required", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when start date is in the past")
        void updatePackage_PastStartDate_ThrowsException() {
            // Arrange
            mockSecurityContext(superadminUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Pending");
            UpdatePackageRequestDTO requestDTO = new UpdatePackageRequestDTO();
            requestDTO.setPackageName("Updated");
            requestDTO.setQuota(10);
            requestDTO.setStartDate(LocalDateTime.now().minusDays(1));
            requestDTO.setEndDate(LocalDateTime.now().plusDays(5));

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.updatePackage("PKG-001", requestDTO)
            );
            assertEquals("Start date must be in the future or present", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when end date is before start date")
        void updatePackage_EndDateBeforeStartDate_ThrowsException() {
            // Arrange
            mockSecurityContext(superadminUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Pending");
            UpdatePackageRequestDTO requestDTO = new UpdatePackageRequestDTO();
            requestDTO.setPackageName("Updated");
            requestDTO.setQuota(10);
            requestDTO.setStartDate(LocalDateTime.now().plusDays(5));
            requestDTO.setEndDate(LocalDateTime.now().plusDays(1));

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.updatePackage("PKG-001", requestDTO)
            );
            assertEquals("End date cannot be before start date", exception.getMessage());
        }
    }

    // ==================== PROCESS PACKAGE TESTS ====================
    @Nested
    @DisplayName("processPackage Tests")
    class ProcessPackageTests {

        @Test
        @DisplayName("Should process package successfully")
        void processPackage_Success() {
            // Arrange
            Package pkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Pending");
            pkg.setPrice(1000000L);
            Plan fulfilledPlan = createTestPlan(pkg, "Fulfilled");
            Activity activity = createTestActivity();
            OrderedQuantity oq = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(fulfilledPlan)
                    .activity(activity)
                    .orderedQuota(10)
                    .deleted(false)
                    .build();
            fulfilledPlan.setOrderedQuantities(Collections.singletonList(oq));

            BillResponseDTO billResponse = new BillResponseDTO();
            billResponse.setId(UUID.randomUUID());

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(Collections.singletonList(fulfilledPlan));
            when(planDb.findByPackageIdWithOrderedQuantities("PKG-001")).thenReturn(Collections.singletonList(fulfilledPlan));
            when(activityDb.save(any(Activity.class))).thenAnswer(i -> i.getArgument(0));
            when(externalApiService.createBill(anyString(), anyString(), anyString(), any(BigDecimal.class), anyString()))
                    .thenReturn(billResponse);
            when(packageDb.save(any(Package.class))).thenAnswer(i -> i.getArgument(0));

            // Act
            ProcessPackageResponseDTO result = packageRestService.processPackage("PKG-001");

            // Assert
            assertNotNull(result);
            assertEquals("PKG-001", result.getPackageId());
            assertEquals("Waiting for Payment", result.getStatus());
            verify(externalApiService).createBill(anyString(), eq("TourPackage"), eq("PKG-001"), any(), anyString());
        }

        @Test
        @DisplayName("Should throw exception when package is already processed")
        void processPackage_AlreadyProcessed_ThrowsException() {
            // Arrange
            Package pkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Processed");
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            // Act & Assert
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> packageRestService.processPackage("PKG-001")
            );
            assertEquals("Package is already processed", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when package has no plans")
        void processPackage_NoPlans_ThrowsException() {
            // Arrange
            Package pkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Pending");
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(Collections.emptyList());

            // Act & Assert
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> packageRestService.processPackage("PKG-001")
            );
            assertEquals("Package has no plans to process", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when not all plans are fulfilled")
        void processPackage_NotAllPlansFulfilled_ThrowsException() {
            // Arrange
            Package pkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Pending");
            Plan fulfilledPlan = createTestPlan(pkg, "Fulfilled");
            Plan unfulfilledPlan = createTestPlan(pkg, "Unfulfilled");

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(Arrays.asList(fulfilledPlan, unfulfilledPlan));

            // Act & Assert
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> packageRestService.processPackage("PKG-001")
            );
            assertTrue(exception.getMessage().contains("not fulfilled"));
        }

        @Test
        @DisplayName("Should throw exception when activity capacity is insufficient")
        void processPackage_InsufficientCapacity_ThrowsException() {
            // Arrange
            Package pkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Pending");
            Plan fulfilledPlan = createTestPlan(pkg, "Fulfilled");
            Activity activity = createTestActivity();
            activity.setCapacity(5); // Only 5 capacity
            OrderedQuantity oq = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(fulfilledPlan)
                    .activity(activity)
                    .orderedQuota(10) // But needs 10
                    .deleted(false)
                    .build();
            fulfilledPlan.setOrderedQuantities(Collections.singletonList(oq));

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(Collections.singletonList(fulfilledPlan));
            when(planDb.findByPackageIdWithOrderedQuantities("PKG-001")).thenReturn(Collections.singletonList(fulfilledPlan));

            // Act & Assert
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> packageRestService.processPackage("PKG-001")
            );
            assertTrue(exception.getMessage().contains("Insufficient capacity"));
        }

        @Test
        @DisplayName("Should throw exception when bill creation fails")
        void processPackage_BillCreationFails_ThrowsException() {
            // Arrange
            Package pkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Pending");
            pkg.setPrice(1000000L);
            Plan fulfilledPlan = createTestPlan(pkg, "Fulfilled");
            fulfilledPlan.setOrderedQuantities(Collections.emptyList());

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(Collections.singletonList(fulfilledPlan));
            when(planDb.findByPackageIdWithOrderedQuantities("PKG-001")).thenReturn(Collections.singletonList(fulfilledPlan));
            when(externalApiService.createBill(anyString(), anyString(), anyString(), any(BigDecimal.class), anyString()))
                    .thenReturn(null);

            // Act & Assert
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> packageRestService.processPackage("PKG-001")
            );
            assertEquals("Failed to create bill. Please try again later.", exception.getMessage());
        }

        @Test
        @DisplayName("Should skip deleted ordered quantities when processing")
        void processPackage_SkipsDeletedOrderedQuantities() {
            // Arrange
            Package pkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Pending");
            pkg.setPrice(500000L);
            Plan fulfilledPlan = createTestPlan(pkg, "Fulfilled");
            Activity activity = createTestActivity();
            OrderedQuantity activeOq = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(fulfilledPlan)
                    .activity(activity)
                    .orderedQuota(10)
                    .deleted(false)
                    .build();
            OrderedQuantity deletedOq = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(fulfilledPlan)
                    .activity(activity)
                    .orderedQuota(50)
                    .deleted(true) // Deleted - should be skipped
                    .build();
            fulfilledPlan.setOrderedQuantities(Arrays.asList(activeOq, deletedOq));

            BillResponseDTO billResponse = new BillResponseDTO();
            billResponse.setId(UUID.randomUUID());

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(Collections.singletonList(fulfilledPlan));
            when(planDb.findByPackageIdWithOrderedQuantities("PKG-001")).thenReturn(Collections.singletonList(fulfilledPlan));
            when(activityDb.save(any(Activity.class))).thenAnswer(i -> i.getArgument(0));
            when(externalApiService.createBill(anyString(), anyString(), anyString(), any(BigDecimal.class), anyString()))
                    .thenReturn(billResponse);
            when(packageDb.save(any(Package.class))).thenAnswer(i -> i.getArgument(0));

            // Act
            ProcessPackageResponseDTO result = packageRestService.processPackage("PKG-001");

            // Assert
            assertNotNull(result);
            // Activity capacity should only be reduced by 10 (activeOq), not 60
            assertEquals(90, activity.getCapacity());
        }
    }

    // ==================== CONFIRM PAYMENT TESTS ====================
    @Nested
    @DisplayName("confirmPayment Tests")
    class ConfirmPaymentTests {

        @Test
        @DisplayName("Should confirm payment successfully")
        void confirmPayment_Success() {
            // Arrange
            String packageId = "PKG-001";
            Package pkg = createTestPackage(packageId, testCustomerUserId.toString(), "Waiting for Payment");
            pkg.setPrice(500000L);

            ConfirmPaymentRequestDTO requestDTO = new ConfirmPaymentRequestDTO();
            requestDTO.setServiceReferenceId(packageId);
            requestDTO.setCustomerId(testCustomerUserId.toString());

            when(packageDb.findByIdNotDeleted(packageId)).thenReturn(Optional.of(pkg));
            when(userDb.findById(testCustomerUserId)).thenReturn(Optional.of(customerUser));
            when(userDb.save(any(EndUser.class))).thenAnswer(i -> i.getArgument(0));
            when(packageDb.save(any(Package.class))).thenAnswer(i -> i.getArgument(0));

            // Act
            Package result = packageRestService.confirmPayment(requestDTO);

            // Assert
            assertNotNull(result);
            assertEquals("Payment Confirmed", result.getStatus());
            assertEquals(500000L, customerUser.getSaldo()); // 1000000 - 500000
        }

        @Test
        @DisplayName("Should throw exception when package not found")
        void confirmPayment_PackageNotFound_ThrowsException() {
            // Arrange
            String packageId = "PKG-NOTFOUND";
            ConfirmPaymentRequestDTO requestDTO = new ConfirmPaymentRequestDTO();
            requestDTO.setServiceReferenceId(packageId);
            requestDTO.setCustomerId(testCustomerUserId.toString());

            when(packageDb.findByIdNotDeleted(packageId)).thenReturn(Optional.empty());

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.confirmPayment(requestDTO)
            );
            assertTrue(exception.getMessage().contains("Package not found"));
        }

        @Test
        @DisplayName("Should throw exception when package status is not Waiting for Payment")
        void confirmPayment_WrongStatus_ThrowsException() {
            // Arrange
            String packageId = "PKG-001";
            Package pkg = createTestPackage(packageId, testCustomerUserId.toString(), "Pending");

            ConfirmPaymentRequestDTO requestDTO = new ConfirmPaymentRequestDTO();
            requestDTO.setServiceReferenceId(packageId);
            requestDTO.setCustomerId(testCustomerUserId.toString());

            when(packageDb.findByIdNotDeleted(packageId)).thenReturn(Optional.of(pkg));

            // Act & Assert
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> packageRestService.confirmPayment(requestDTO)
            );
            assertTrue(exception.getMessage().contains("must be 'Waiting for Payment'"));
        }

        @Test
        @DisplayName("Should throw exception when customer not found")
        void confirmPayment_CustomerNotFound_ThrowsException() {
            // Arrange
            String packageId = "PKG-001";
            Package pkg = createTestPackage(packageId, testCustomerUserId.toString(), "Waiting for Payment");
            pkg.setPrice(500000L);

            ConfirmPaymentRequestDTO requestDTO = new ConfirmPaymentRequestDTO();
            requestDTO.setServiceReferenceId(packageId);
            requestDTO.setCustomerId(testCustomerUserId.toString());

            when(packageDb.findByIdNotDeleted(packageId)).thenReturn(Optional.of(pkg));
            when(userDb.findById(testCustomerUserId)).thenReturn(Optional.empty());

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.confirmPayment(requestDTO)
            );
            assertTrue(exception.getMessage().contains("Customer not found"));
        }

        @Test
        @DisplayName("Should throw exception when insufficient balance")
        void confirmPayment_InsufficientBalance_ThrowsException() {
            // Arrange
            String packageId = "PKG-001";
            Package pkg = createTestPackage(packageId, testCustomerUserId.toString(), "Waiting for Payment");
            pkg.setPrice(2000000L); // More than customer saldo (1000000)

            ConfirmPaymentRequestDTO requestDTO = new ConfirmPaymentRequestDTO();
            requestDTO.setServiceReferenceId(packageId);
            requestDTO.setCustomerId(testCustomerUserId.toString());

            when(packageDb.findByIdNotDeleted(packageId)).thenReturn(Optional.of(pkg));
            when(userDb.findById(testCustomerUserId)).thenReturn(Optional.of(customerUser));

            // Act & Assert
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> packageRestService.confirmPayment(requestDTO)
            );
            assertTrue(exception.getMessage().contains("Insufficient balance"));
        }

        @Test
        @DisplayName("Should throw exception when customer saldo is null")
        void confirmPayment_NullSaldo_ThrowsException() {
            // Arrange
            String packageId = "PKG-001";
            Package pkg = createTestPackage(packageId, testCustomerUserId.toString(), "Waiting for Payment");
            pkg.setPrice(500000L);

            EndUser customerWithNullSaldo = EndUser.builder()
                    .id(testCustomerUserId)
                    .username("customer1")
                    .saldo(null)
                    .build();

            ConfirmPaymentRequestDTO requestDTO = new ConfirmPaymentRequestDTO();
            requestDTO.setServiceReferenceId(packageId);
            requestDTO.setCustomerId(testCustomerUserId.toString());

            when(packageDb.findByIdNotDeleted(packageId)).thenReturn(Optional.of(pkg));
            when(userDb.findById(testCustomerUserId)).thenReturn(Optional.of(customerWithNullSaldo));

            // Act & Assert
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> packageRestService.confirmPayment(requestDTO)
            );
            assertTrue(exception.getMessage().contains("Insufficient balance"));
        }

        @Test
        @DisplayName("Should throw exception when package does not belong to customer")
        void confirmPayment_PackageNotBelongToCustomer_ThrowsException() {
            // Arrange
            String packageId = "PKG-001";
            String differentUserId = UUID.randomUUID().toString();
            Package pkg = createTestPackage(packageId, differentUserId, "Waiting for Payment");
            pkg.setPrice(500000L);

            ConfirmPaymentRequestDTO requestDTO = new ConfirmPaymentRequestDTO();
            requestDTO.setServiceReferenceId(packageId);
            requestDTO.setCustomerId(testCustomerUserId.toString()); // Different from package owner

            when(packageDb.findByIdNotDeleted(packageId)).thenReturn(Optional.of(pkg));

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.confirmPayment(requestDTO)
            );
            assertTrue(exception.getMessage().contains("does not belong to customer"));
        }
    }

    // ==================== GET PROCESSED PACKAGES BY USER ID TESTS ====================
    @Nested
    @DisplayName("getProcessedPackagesByUserId Tests")
    class GetProcessedPackagesByUserIdTests {

        @Test
        @DisplayName("Should return processed packages for user")
        void getProcessedPackagesByUserId_Success() {
            // Arrange
            Package processedPkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Waiting for Payment");
            processedPkg.setBillId(UUID.randomUUID());
            Package confirmedPkg = createTestPackage("PKG-002", testCustomerUserId.toString(), "Payment Confirmed");
            confirmedPkg.setBillId(UUID.randomUUID());

            when(packageDb.findAll()).thenReturn(Arrays.asList(processedPkg, confirmedPkg));

            // Act
            List<PackageResponseDTO> result = packageRestService.getProcessedPackagesByUserId(testCustomerUserId.toString());

            // Assert
            assertNotNull(result);
            assertEquals(2, result.size());
        }

        @Test
        @DisplayName("Should exclude pending packages")
        void getProcessedPackagesByUserId_ExcludesPending() {
            // Arrange
            Package processedPkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Waiting for Payment");
            processedPkg.setBillId(UUID.randomUUID());
            Package pendingPkg = createTestPackage("PKG-002", testCustomerUserId.toString(), "Pending");
            pendingPkg.setBillId(null);

            when(packageDb.findAll()).thenReturn(Arrays.asList(processedPkg, pendingPkg));

            // Act
            List<PackageResponseDTO> result = packageRestService.getProcessedPackagesByUserId(testCustomerUserId.toString());

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("PKG-001", result.get(0).getId());
        }

        @Test
        @DisplayName("Should exclude packages without billId")
        void getProcessedPackagesByUserId_ExcludesNullBillId() {
            // Arrange
            Package withBillId = createTestPackage("PKG-001", testCustomerUserId.toString(), "Payment Confirmed");
            withBillId.setBillId(UUID.randomUUID());
            Package withoutBillId = createTestPackage("PKG-002", testCustomerUserId.toString(), "Payment Confirmed");
            withoutBillId.setBillId(null);

            when(packageDb.findAll()).thenReturn(Arrays.asList(withBillId, withoutBillId));

            // Act
            List<PackageResponseDTO> result = packageRestService.getProcessedPackagesByUserId(testCustomerUserId.toString());

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Should only return packages for specified user")
        void getProcessedPackagesByUserId_FiltersbyUserId() {
            // Arrange
            Package userPkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Waiting for Payment");
            userPkg.setBillId(UUID.randomUUID());
            Package otherUserPkg = createTestPackage("PKG-002", testUserId.toString(), "Waiting for Payment");
            otherUserPkg.setBillId(UUID.randomUUID());

            when(packageDb.findAll()).thenReturn(Arrays.asList(userPkg, otherUserPkg));

            // Act
            List<PackageResponseDTO> result = packageRestService.getProcessedPackagesByUserId(testCustomerUserId.toString());

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("PKG-001", result.get(0).getId());
        }

        @Test
        @DisplayName("Should throw exception when no processed packages found")
        void getProcessedPackagesByUserId_NoPackages_ThrowsException() {
            // Arrange
            when(packageDb.findAll()).thenReturn(Collections.emptyList());

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> packageRestService.getProcessedPackagesByUserId(testCustomerUserId.toString())
            );
            assertTrue(exception.getMessage().contains("No processed packages found"));
        }
    }

    // ==================== HELPER METHOD TESTS (tested indirectly through other tests) ====================
    @Nested
    @DisplayName("convertToPackageDetailResponseDTO Tests")
    class ConvertToPackageDetailResponseDTOTests {

        @Test
        @DisplayName("Should correctly convert package with plans and ordered quantities")
        void convertToPackageDetailResponseDTO_WithPlansAndOQ() {
            // Arrange
            mockSecurityContext(superadminUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Pending");
            Plan activePlan = createTestPlan(pkg, "Fulfilled");
            activePlan.setPrice(100000L);
            Plan deletedPlan = createTestPlan(pkg, "Deleted");
            deletedPlan.setPrice(50000L);

            Activity activity = createTestActivity();
            OrderedQuantity activeOq = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(activePlan)
                    .activity(activity)
                    .deleted(false)
                    .build();
            OrderedQuantity deletedOq = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(activePlan)
                    .activity(activity)
                    .deleted(true)
                    .build();
            activePlan.setOrderedQuantities(Arrays.asList(activeOq, deletedOq));

            pkg.setListPlan(Arrays.asList(activePlan, deletedPlan));

            when(packageDb.findByIdWithPlansNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            // Act
            PackageDetailResponseDTO result = packageRestService.getPackageById("PKG-001");

            // Assert
            assertNotNull(result);
            assertEquals(1, result.getListPlan().size()); // Only active plan
            assertEquals(100000L, result.getTotalPrice()); // Only active plan price
            assertEquals(1, result.getListPlan().get(0).getListActivity().size()); // Only active OQ
        }

        @Test
        @DisplayName("Should handle package with no plans")
        void convertToPackageDetailResponseDTO_NoPlans() {
            // Arrange
            mockSecurityContext(superadminUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerUserId.toString(), "Pending");
            pkg.setListPlan(null);

            when(packageDb.findByIdWithPlansNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            // Act
            PackageDetailResponseDTO result = packageRestService.getPackageById("PKG-001");

            // Assert
            assertNotNull(result);
            assertTrue(result.getListPlan().isEmpty());
            assertEquals(0L, result.getTotalPrice());
        }
    }
}
