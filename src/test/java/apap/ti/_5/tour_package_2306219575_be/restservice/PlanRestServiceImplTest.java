package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.*;
import apap.ti._5.tour_package_2306219575_be.model.Package;
import apap.ti._5.tour_package_2306219575_be.repository.*;
import apap.ti._5.tour_package_2306219575_be.restdto.request.plan.CreatePlanRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.plan.UpdatePlanRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.*;
import apap.ti._5.tour_package_2306219575_be.security.jwt.JwtUserDetails;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlanRestServiceImplTest {

    @Mock private PlanDb planDb;
    @Mock private PackageDb packageDb;
    @Mock private OrderedQuantityDb orderedQuantityDb;
    @Mock private Authentication authentication;
    @Mock private SecurityContext securityContext;

    @InjectMocks
    private PlanRestServiceImpl planRestService;

    private UUID testCustomerId;
    private UUID testVendorId;
    private JwtUserDetails customerUserDetails;
    private JwtUserDetails vendorUserDetails;
    private JwtUserDetails superadminUserDetails;
    
    private LocalDateTime baseStartDate;
    private LocalDateTime baseEndDate;

    @BeforeEach
    void setUp() {
        testCustomerId = UUID.randomUUID();
        testVendorId = UUID.randomUUID();
        
        // Use fixed dates for consistency
        baseStartDate = LocalDateTime.now().plusDays(1).withNano(0);
        baseEndDate = LocalDateTime.now().plusDays(10).withNano(0);

        // JwtUserDetails menggunakan constructor, bukan builder
        customerUserDetails = new JwtUserDetails(testCustomerId, "customer", "customer@test.com", "Customer Name", "Customer");
        vendorUserDetails = new JwtUserDetails(testVendorId, "vendor", "vendor@test.com", "Vendor Name", "Tour Package Vendor");
        superadminUserDetails = new JwtUserDetails(UUID.randomUUID(), "admin", "admin@test.com", "Admin Name", "Superadmin");
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void mockSecurityContext(JwtUserDetails userDetails) {
        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
        lenient().when(authentication.getPrincipal()).thenReturn(userDetails);
        SecurityContextHolder.setContext(securityContext);
    }

    private Package createTestPackage(String id, String userId, String status) {
        Package pkg = new Package();
        pkg.setId(id);
        pkg.setUserId(userId);
        pkg.setStatus(status);
        pkg.setQuota(100);
        pkg.setPrice(0L);
        pkg.setPackageName("Test Package");
        pkg.setStartDate(LocalDateTime.now().withNano(0));
        pkg.setEndDate(LocalDateTime.now().plusDays(15).withNano(0));
        pkg.setListPlan(new ArrayList<>());
        return pkg;
    }

    private Plan createTestPlan(Package pkg, String status) {
        Plan plan = new Plan();
        plan.setId(UUID.randomUUID());
        plan.setPackageEntity(pkg);
        plan.setPlanName("Test Plan");
        plan.setActivityType("Tour");
        plan.setStartDate(baseStartDate);
        plan.setEndDate(baseStartDate.plusDays(1));
        plan.setStartLocation("Jakarta");
        plan.setEndLocation("Bandung");
        plan.setStatus(status);
        plan.setPrice(100000L);
        // Hapus plan.setDeleted(false); - Plan tidak punya field deleted
        plan.setOrderedQuantities(new ArrayList<>());
        return plan;
    }

    private CreatePlanRequestDTO createValidRequest(Package pkg) {
        CreatePlanRequestDTO request = new CreatePlanRequestDTO();
        request.setPlanName("New Plan");
        request.setActivityType("Tour");
        request.setStartDate(pkg.getStartDate().plusDays(1));
        request.setEndDate(pkg.getStartDate().plusDays(2));
        request.setStartLocation("Jakarta");
        request.setEndLocation("Bandung");
        return request;
    }

    // ==================== CREATE PLAN TESTS ====================
    @Nested
    @DisplayName("createPlan Tests")
    class CreatePlanTests {

        @Test
        @DisplayName("Should create plan successfully as Customer")
        void createPlan_AsCustomer_Success() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            CreatePlanRequestDTO request = createValidRequest(pkg);

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.save(any(Plan.class))).thenAnswer(invocation -> {
                Plan p = invocation.getArgument(0);
                p.setId(UUID.randomUUID());
                return p;
            });

            CreatePlanResponseDTO result = planRestService.createPlan("PKG-001", request);

            assertNotNull(result);
            assertEquals("New Plan", result.getPlanName());
            assertEquals("Tour", result.getActivityType());
            assertEquals("Unfulfilled", result.getStatus());
            assertEquals(0L, result.getPrice());
            assertEquals("PKG-001", result.getPackageId());
            verify(planDb).save(any(Plan.class));
        }

        @Test
        @DisplayName("Should throw exception when Customer accesses other's package")
        void createPlan_CustomerAccessOthersPackage_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", "other-user-id", "Pending");
            CreatePlanRequestDTO request = createValidRequest(pkg);

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.createPlan("PKG-001", request));
            assertTrue(ex.getMessage().contains("Customer can only create plans in their own packages"));
        }

        @Test
        @DisplayName("Should allow Vendor to create plan for any package")
        void createPlan_AsVendor_Success() {
            mockSecurityContext(vendorUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            CreatePlanRequestDTO request = createValidRequest(pkg);

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.save(any(Plan.class))).thenAnswer(invocation -> {
                Plan p = invocation.getArgument(0);
                p.setId(UUID.randomUUID());
                return p;
            });

            CreatePlanResponseDTO result = planRestService.createPlan("PKG-001", request);
            
            assertNotNull(result);
            assertEquals("Tour", result.getActivityType());
        }

        @Test
        @DisplayName("Should throw exception when package not found")
        void createPlan_PackageNotFound_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            CreatePlanRequestDTO request = new CreatePlanRequestDTO();

            when(packageDb.findByIdNotDeleted("PKG-999")).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.createPlan("PKG-999", request));
            assertTrue(ex.getMessage().contains("Package not found"));
        }

        @Test
        @DisplayName("Should throw exception when package not Pending")
        void createPlan_PackageNotPending_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Processed");
            CreatePlanRequestDTO request = createValidRequest(pkg);

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.createPlan("PKG-001", request));
            assertTrue(ex.getMessage().contains("Pending"));
        }

        @Test
        @DisplayName("Should throw exception when planName is null")
        void createPlan_NullPlanName_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            
            CreatePlanRequestDTO request = new CreatePlanRequestDTO();
            request.setPlanName(null);
            request.setActivityType("Tour");

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.createPlan("PKG-001", request));
            assertTrue(ex.getMessage().contains("Plan name is required"));
        }

        @Test
        @DisplayName("Should throw exception when activityType is null")
        void createPlan_NullActivityType_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            
            CreatePlanRequestDTO request = new CreatePlanRequestDTO();
            request.setPlanName("Test Plan");
            request.setActivityType(null);

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.createPlan("PKG-001", request));
            assertTrue(ex.getMessage().contains("Activity type is required"));
        }

        @Test
        @DisplayName("Should throw exception when startDate is null")
        void createPlan_NullStartDate_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            
            CreatePlanRequestDTO request = new CreatePlanRequestDTO();
            request.setPlanName("Test Plan");
            request.setActivityType("Tour");
            request.setStartDate(null);

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.createPlan("PKG-001", request));
            assertTrue(ex.getMessage().contains("Start date is required"));
        }

        @Test
        @DisplayName("Should throw exception when endDate is null")
        void createPlan_NullEndDate_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            
            CreatePlanRequestDTO request = new CreatePlanRequestDTO();
            request.setPlanName("Test Plan");
            request.setActivityType("Tour");
            request.setStartDate(pkg.getStartDate().plusDays(1));
            request.setEndDate(null);

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.createPlan("PKG-001", request));
            assertTrue(ex.getMessage().contains("End date is required"));
        }

        @Test
        @DisplayName("Should throw exception when startLocation is null")
        void createPlan_NullStartLocation_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            
            CreatePlanRequestDTO request = new CreatePlanRequestDTO();
            request.setPlanName("Test Plan");
            request.setActivityType("Tour");
            request.setStartDate(pkg.getStartDate().plusDays(1));
            request.setEndDate(pkg.getStartDate().plusDays(2));
            request.setStartLocation(null);

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.createPlan("PKG-001", request));
            assertTrue(ex.getMessage().contains("Start location is required"));
        }

        @Test
        @DisplayName("Should throw exception when endLocation is null")
        void createPlan_NullEndLocation_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            
            CreatePlanRequestDTO request = new CreatePlanRequestDTO();
            request.setPlanName("Test Plan");
            request.setActivityType("Tour");
            request.setStartDate(pkg.getStartDate().plusDays(1));
            request.setEndDate(pkg.getStartDate().plusDays(2));
            request.setStartLocation("Jakarta");
            request.setEndLocation(null);

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.createPlan("PKG-001", request));
            assertTrue(ex.getMessage().contains("End location is required"));
        }

        @Test
        @DisplayName("Should throw exception when endDate before startDate")
        void createPlan_EndDateBeforeStartDate_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            
            CreatePlanRequestDTO request = new CreatePlanRequestDTO();
            request.setPlanName("Test Plan");
            request.setActivityType("Tour");
            request.setStartDate(pkg.getStartDate().plusDays(5));
            request.setEndDate(pkg.getStartDate().plusDays(2)); // Before start
            request.setStartLocation("Jakarta");
            request.setEndLocation("Bandung");

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.createPlan("PKG-001", request));
            assertTrue(ex.getMessage().contains("End date cannot be before start date"));
        }

        @Test
        @DisplayName("Should throw exception when startDate before package startDate")
        void createPlan_StartDateBeforePackageStartDate_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            pkg.setStartDate(LocalDateTime.now().plusDays(5));
            
            CreatePlanRequestDTO request = new CreatePlanRequestDTO();
            request.setPlanName("Test Plan");
            request.setActivityType("Tour");
            request.setStartDate(LocalDateTime.now().plusDays(1)); // Before package start
            request.setEndDate(LocalDateTime.now().plusDays(2));
            request.setStartLocation("Jakarta");
            request.setEndLocation("Bandung");

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.createPlan("PKG-001", request));
            assertTrue(ex.getMessage().contains("Plan start date cannot be before package start date"));
        }

        @Test
        @DisplayName("Should throw exception when endDate after package endDate")
        void createPlan_EndDateAfterPackageEndDate_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            pkg.setEndDate(LocalDateTime.now().plusDays(5));
            
            CreatePlanRequestDTO request = new CreatePlanRequestDTO();
            request.setPlanName("Test Plan");
            request.setActivityType("Tour");
            request.setStartDate(pkg.getStartDate().plusDays(1));
            request.setEndDate(LocalDateTime.now().plusDays(10)); // After package end
            request.setStartLocation("Jakarta");
            request.setEndLocation("Bandung");

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.createPlan("PKG-001", request));
            assertTrue(ex.getMessage().contains("Plan end date cannot be after package end date"));
        }

    }

    // ==================== GET PLANS BY PACKAGE ID TESTS ====================
    @Nested
    @DisplayName("getPlansByPackageId Tests")
    class GetPlansByPackageIdTests {

        @Test
        @DisplayName("Should get plans as Customer for own package")
        void getPlansByPackageId_AsCustomer_OwnPackage_Success() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan1 = createTestPlan(pkg, "Unfulfilled");
            Plan plan2 = createTestPlan(pkg, "Fulfilled");

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(Arrays.asList(plan1, plan2));

            List<PlanListResponseDTO> result = planRestService.getPlansByPackageId("PKG-001");

            assertNotNull(result);
            assertEquals(2, result.size());
            verify(planDb).findByPackageIdNotDeleted("PKG-001");
        }

        @Test
        @DisplayName("Should throw exception when Customer accesses other's package")
        void getPlansByPackageId_CustomerAccessOthersPackage_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", "other-user-id", "Pending");

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.getPlansByPackageId("PKG-001"));
            assertTrue(ex.getMessage().contains("not authorized"));
        }

        @Test
        @DisplayName("Should allow Superadmin to access any package")
        void getPlansByPackageId_AsSuperadmin_Success() {
            mockSecurityContext(superadminUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(plan));

            List<PlanListResponseDTO> result = planRestService.getPlansByPackageId("PKG-001");

            assertNotNull(result);
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Should allow Vendor to access any package")
        void getPlansByPackageId_AsVendor_Success() {
            mockSecurityContext(vendorUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(plan));

            List<PlanListResponseDTO> result = planRestService.getPlansByPackageId("PKG-001");

            assertNotNull(result);
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Should throw exception when package not found")
        void getPlansByPackageId_PackageNotFound_ThrowsException() {
            mockSecurityContext(customerUserDetails);

            when(packageDb.findByIdNotDeleted("PKG-999")).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.getPlansByPackageId("PKG-999"));
            assertTrue(ex.getMessage().contains("Package not found"));
        }

        @Test
        @DisplayName("Should return empty list when no plans")
        void getPlansByPackageId_EmptyList_ReturnsEmptyList() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(Collections.emptyList());

            List<PlanListResponseDTO> result = planRestService.getPlansByPackageId("PKG-001");

            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    // ==================== GET PLAN BY ID TESTS ====================
    @Nested
    @DisplayName("getPlanById Tests")
    class GetPlanByIdTests {

        @Test
        @DisplayName("Should get plan by ID successfully")
        void getPlanById_Success() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));

            PlanDetailResponseDTO result = planRestService.getPlanById(plan.getId());

            assertNotNull(result);
            assertEquals(plan.getId(), result.getId());
            assertEquals("Test Plan", result.getPlanName());
            assertEquals("Tour", result.getActivityType());
        }

        @Test
        @DisplayName("Should throw exception when plan not found")
        void getPlanById_NotFound_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            UUID randomId = UUID.randomUUID();

            when(planDb.findByIdNotDeleted(randomId)).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.getPlanById(randomId));
            assertTrue(ex.getMessage().contains("Plan not found"));
        }

        @Test
        @DisplayName("Should throw exception when Customer accesses other's plan")
        void getPlanById_CustomerAccessOthersPlan_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", "other-user-id", "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.getPlanById(plan.getId()));
            assertTrue(ex.getMessage().contains("not authorized"));
        }

        @Test
        @DisplayName("Should allow Superadmin to access any plan")
        void getPlanById_AsSuperadmin_Success() {
            mockSecurityContext(superadminUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));

            PlanDetailResponseDTO result = planRestService.getPlanById(plan.getId());

            assertNotNull(result);
            assertEquals(plan.getId(), result.getId());
        }

       

        @Test
        @DisplayName("Should handle null ordered quantities list")
        void getPlanById_NullOrderedQuantities_HandlesCorrectly() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setOrderedQuantities(null);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));

            PlanDetailResponseDTO result = planRestService.getPlanById(plan.getId());

            assertNotNull(result);
            assertNull(result.getOrderedQuantities());
        }

        
    }
    // ...existing code...


    // ==================== GET PLAN FOR EDIT TESTS ====================
    @Nested
    @DisplayName("getPlanForEdit Tests")
    class GetPlanForEditTests {

        @Test
        @DisplayName("Should get plan for edit as Customer for own package")
        void getPlanForEdit_AsCustomer_OwnPackage_Success() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));

            PlanDetailResponseDTO result = planRestService.getPlanForEdit(plan.getId());

            assertNotNull(result);
            assertEquals(plan.getId(), result.getId());
            assertEquals("Test Plan", result.getPlanName());
        }

        @Test
        @DisplayName("Should throw exception when Customer accesses other's plan for edit")
        void getPlanForEdit_CustomerAccessOthersPlan_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", "other-user-id", "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.getPlanForEdit(plan.getId()));
            assertTrue(ex.getMessage().contains("Customer can only edit plans from their own packages"));
        }

        @Test
        @DisplayName("Should allow Vendor to get any plan for edit")
        void getPlanForEdit_AsVendor_Success() {
            mockSecurityContext(vendorUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));

            PlanDetailResponseDTO result = planRestService.getPlanForEdit(plan.getId());

            assertNotNull(result);
            assertEquals(plan.getId(), result.getId());
        }

        @Test
        @DisplayName("Should throw exception when plan not found")
        void getPlanForEdit_NotFound_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            UUID randomId = UUID.randomUUID();

            when(planDb.findByIdNotDeleted(randomId)).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.getPlanForEdit(randomId));
            assertTrue(ex.getMessage().contains("Plan not found"));
        }
    }

    // ==================== UPDATE PLAN TESTS ====================
    @Nested
    @DisplayName("updatePlan Tests")
    class UpdatePlanTests {

        private UpdatePlanRequestDTO createValidUpdateRequest(Package pkg) {
            UpdatePlanRequestDTO request = new UpdatePlanRequestDTO();
            request.setPlanName("Updated Plan");
            request.setStartDate(pkg.getStartDate().plusDays(1));
            request.setEndDate(pkg.getStartDate().plusDays(3));
            request.setStartLocation("Surabaya");
            request.setEndLocation("Malang");
            return request;
        }

        @Test
        @DisplayName("Should update plan successfully")
        void updatePlan_Success() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setOrderedQuantities(new ArrayList<>());
            UpdatePlanRequestDTO request = createValidUpdateRequest(pkg);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));

            PlanDetailResponseDTO result = planRestService.updatePlan(plan.getId(), request);

            assertNotNull(result);
            assertEquals("Updated Plan", result.getPlanName());
            assertEquals("Surabaya", result.getStartLocation());
            assertEquals("Malang", result.getEndLocation());
        }

        @Test
        @DisplayName("Should throw exception when Customer updates other's plan")
        void updatePlan_CustomerAccessOthersPlan_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", "other-user-id", "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            UpdatePlanRequestDTO request = createValidUpdateRequest(pkg);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.updatePlan(plan.getId(), request));
            assertTrue(ex.getMessage().contains("Customer can only update plans from their own packages"));
        }

        @Test
        @DisplayName("Should throw exception when plan not found")
        void updatePlan_PlanNotFound_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            UUID randomId = UUID.randomUUID();
            UpdatePlanRequestDTO request = new UpdatePlanRequestDTO();

            when(planDb.findByIdNotDeleted(randomId)).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.updatePlan(randomId, request));
            assertTrue(ex.getMessage().contains("Plan not found"));
        }

        @Test
        @DisplayName("Should throw exception when package not Pending")
        void updatePlan_PackageNotPending_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Processed");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            UpdatePlanRequestDTO request = createValidUpdateRequest(pkg);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.updatePlan(plan.getId(), request));
            assertTrue(ex.getMessage().contains("Pending"));
        }

        @Test
        @DisplayName("Should throw exception when plan not Unfulfilled")
        void updatePlan_PlanNotUnfulfilled_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Fulfilled");
            UpdatePlanRequestDTO request = createValidUpdateRequest(pkg);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.updatePlan(plan.getId(), request));
            assertTrue(ex.getMessage().contains("Unfulfilled"));
        }

        @Test
        @DisplayName("Should throw exception when plan has active ordered quantities")
        void updatePlan_HasActiveOrderedQuantities_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            
            Activity activity = new Activity();
            activity.setId("ACT-001");
            activity.setActivityName("Tour");
            activity.setStartDate(baseStartDate);
            activity.setEndDate(baseStartDate.plusHours(4));

            OrderedQuantity activeOq = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(plan)
                    .activity(activity)
                    .orderedQuota(10)
                    .quota(50)
                    .price(100000L)
                    .startDate(activity.getStartDate())
                    .endDate(activity.getEndDate())
                    .deleted(false)
                    .build();
            plan.setOrderedQuantities(List.of(activeOq));

            UpdatePlanRequestDTO request = createValidUpdateRequest(pkg);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.updatePlan(plan.getId(), request));
            assertTrue(ex.getMessage().contains("Cannot update plan that has ordered quantities"));
        }

        @Test
        @DisplayName("Should allow update when ordered quantities are all deleted")
        void updatePlan_AllOrderedQuantitiesDeleted_Success() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            
            Activity activity = new Activity();
            activity.setId("ACT-001");
            activity.setActivityName("Tour");
            activity.setStartDate(baseStartDate);
            activity.setEndDate(baseStartDate.plusHours(4));

            OrderedQuantity deletedOq = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(plan)
                    .activity(activity)
                    .orderedQuota(10)
                    .quota(50)
                    .price(100000L)
                    .startDate(activity.getStartDate())
                    .endDate(activity.getEndDate())
                    .deleted(true) // Deleted
                    .build();
            plan.setOrderedQuantities(List.of(deletedOq));

            UpdatePlanRequestDTO request = createValidUpdateRequest(pkg);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));

            PlanDetailResponseDTO result = planRestService.updatePlan(plan.getId(), request);

            assertNotNull(result);
            assertEquals("Updated Plan", result.getPlanName());
        }

        @Test
        @DisplayName("Should throw exception when planName is null")
        void updatePlan_NullPlanName_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setOrderedQuantities(new ArrayList<>());

            UpdatePlanRequestDTO request = new UpdatePlanRequestDTO();
            request.setPlanName(null);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.updatePlan(plan.getId(), request));
            assertTrue(ex.getMessage().contains("Plan name is required"));
        }

        @Test
        @DisplayName("Should throw exception when startDate is null")
        void updatePlan_NullStartDate_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setOrderedQuantities(new ArrayList<>());

            UpdatePlanRequestDTO request = new UpdatePlanRequestDTO();
            request.setPlanName("Updated Plan");
            request.setStartDate(null);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.updatePlan(plan.getId(), request));
            assertTrue(ex.getMessage().contains("Start date is required"));
        }

        @Test
        @DisplayName("Should throw exception when endDate is null")
        void updatePlan_NullEndDate_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setOrderedQuantities(new ArrayList<>());

            UpdatePlanRequestDTO request = new UpdatePlanRequestDTO();
            request.setPlanName("Updated Plan");
            request.setStartDate(pkg.getStartDate().plusDays(1));
            request.setEndDate(null);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.updatePlan(plan.getId(), request));
            assertTrue(ex.getMessage().contains("End date is required"));
        }

        @Test
        @DisplayName("Should throw exception when startLocation is null")
        void updatePlan_NullStartLocation_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setOrderedQuantities(new ArrayList<>());

            UpdatePlanRequestDTO request = new UpdatePlanRequestDTO();
            request.setPlanName("Updated Plan");
            request.setStartDate(pkg.getStartDate().plusDays(1));
            request.setEndDate(pkg.getStartDate().plusDays(2));
            request.setStartLocation(null);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.updatePlan(plan.getId(), request));
            assertTrue(ex.getMessage().contains("Start location is required"));
        }

        @Test
        @DisplayName("Should throw exception when endLocation is null")
        void updatePlan_NullEndLocation_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setOrderedQuantities(new ArrayList<>());

            UpdatePlanRequestDTO request = new UpdatePlanRequestDTO();
            request.setPlanName("Updated Plan");
            request.setStartDate(pkg.getStartDate().plusDays(1));
            request.setEndDate(pkg.getStartDate().plusDays(2));
            request.setStartLocation("Jakarta");
            request.setEndLocation(null);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.updatePlan(plan.getId(), request));
            assertTrue(ex.getMessage().contains("End location is required"));
        }

        @Test
        @DisplayName("Should throw exception when endDate before startDate")
        void updatePlan_EndDateBeforeStartDate_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setOrderedQuantities(new ArrayList<>());

            UpdatePlanRequestDTO request = new UpdatePlanRequestDTO();
            request.setPlanName("Updated Plan");
            request.setStartDate(pkg.getStartDate().plusDays(5));
            request.setEndDate(pkg.getStartDate().plusDays(2)); // Before start
            request.setStartLocation("Jakarta");
            request.setEndLocation("Bandung");

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.updatePlan(plan.getId(), request));
            assertTrue(ex.getMessage().contains("End date cannot be before start date"));
        }

        @Test
        @DisplayName("Should throw exception when startDate before package startDate")
        void updatePlan_StartDateBeforePackageStartDate_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            pkg.setStartDate(LocalDateTime.now().plusDays(5));
            pkg.setEndDate(LocalDateTime.now().plusDays(20));
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setOrderedQuantities(new ArrayList<>());

            UpdatePlanRequestDTO request = new UpdatePlanRequestDTO();
            request.setPlanName("Updated Plan");
            request.setStartDate(LocalDateTime.now().plusDays(1)); // Before package start
            request.setEndDate(LocalDateTime.now().plusDays(2));
            request.setStartLocation("Jakarta");
            request.setEndLocation("Bandung");

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.updatePlan(plan.getId(), request));
            assertTrue(ex.getMessage().contains("Plan start date cannot be before package start date"));
        }

        @Test
        @DisplayName("Should throw exception when endDate after package endDate")
        void updatePlan_EndDateAfterPackageEndDate_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            pkg.setEndDate(LocalDateTime.now().plusDays(5));
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setOrderedQuantities(new ArrayList<>());

            UpdatePlanRequestDTO request = new UpdatePlanRequestDTO();
            request.setPlanName("Updated Plan");
            request.setStartDate(pkg.getStartDate().plusDays(1));
            request.setEndDate(LocalDateTime.now().plusDays(10)); // After package end
            request.setStartLocation("Jakarta");
            request.setEndLocation("Bandung");

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.updatePlan(plan.getId(), request));
            assertTrue(ex.getMessage().contains("Plan end date cannot be after package end date"));
        }

        @Test
        @DisplayName("Should throw exception for Accommodation with different locations")
        void updatePlan_AccommodationDifferentLocations_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setActivityType("Accommodation");
            plan.setOrderedQuantities(new ArrayList<>());

            UpdatePlanRequestDTO request = new UpdatePlanRequestDTO();
            request.setPlanName("Hotel Stay");
            request.setStartDate(pkg.getStartDate().plusDays(1));
            request.setEndDate(pkg.getStartDate().plusDays(2));
            request.setStartLocation("Bali");
            request.setEndLocation("Jakarta"); // Different from start

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.updatePlan(plan.getId(), request));
            assertTrue(ex.getMessage().contains("Accommodation"));
        }

        @Test
        @DisplayName("Should update Accommodation plan with same locations")
        void updatePlan_AccommodationSameLocations_Success() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setActivityType("Accommodation");
            plan.setOrderedQuantities(new ArrayList<>());

            UpdatePlanRequestDTO request = new UpdatePlanRequestDTO();
            request.setPlanName("Hotel Stay");
            request.setStartDate(pkg.getStartDate().plusDays(1));
            request.setEndDate(pkg.getStartDate().plusDays(2));
            request.setStartLocation("Bali");
            request.setEndLocation("Bali"); // Same as start

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));

            PlanDetailResponseDTO result = planRestService.updatePlan(plan.getId(), request);

            assertNotNull(result);
            assertEquals("Bali", result.getStartLocation());
            assertEquals("Bali", result.getEndLocation());
        }
    }

    // ==================== DELETE PLAN TESTS ====================
    @Nested
    @DisplayName("deletePlan Tests")
    class DeletePlanTests {

        @Test
        @DisplayName("Should delete plan successfully")
        void deletePlan_Success() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setOrderedQuantities(new ArrayList<>());

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(orderedQuantityDb.findByPlanIdNotDeleted(plan.getId())).thenReturn(Collections.emptyList());
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(Collections.emptyList());
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            PlanDetailResponseDTO result = planRestService.deletePlan(plan.getId());

            assertNotNull(result);
            assertEquals("Deleted", result.getStatus());
            assertEquals(0L, result.getPrice());
        }

        @Test
        @DisplayName("Should throw exception when Customer deletes other's plan")
        void deletePlan_CustomerAccessOthersPlan_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", "other-user-id", "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.deletePlan(plan.getId()));
            assertTrue(ex.getMessage().contains("Customer can only delete plans from their own packages"));
        }

        @Test
        @DisplayName("Should throw exception when plan not found")
        void deletePlan_PlanNotFound_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            UUID randomId = UUID.randomUUID();

            when(planDb.findByIdNotDeleted(randomId)).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.deletePlan(randomId));
            assertTrue(ex.getMessage().contains("Plan not found"));
        }

        @Test
        @DisplayName("Should throw exception when package not Pending")
        void deletePlan_PackageNotPending_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Processed");
            Plan plan = createTestPlan(pkg, "Unfulfilled");

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.deletePlan(plan.getId()));
            assertTrue(ex.getMessage().contains("Pending"));
        }

        @Test
        @DisplayName("Should delete plan with ordered quantities and update package price")
        void deletePlan_WithOrderedQuantities_CascadeDelete() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            pkg.setPrice(200000L);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setPrice(100000L);

            Activity activity = new Activity();
            activity.setId("ACT-001");
            activity.setActivityName("Tour");
            activity.setStartDate(baseStartDate);
            activity.setEndDate(baseStartDate.plusHours(4));

            OrderedQuantity oq = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(plan)
                    .activity(activity)
                    .orderedQuota(10)
                    .quota(50)
                    .price(10000L)
                    .startDate(activity.getStartDate())
                    .endDate(activity.getEndDate())
                    .deleted(false)
                    .build();
            plan.setOrderedQuantities(List.of(oq));

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(orderedQuantityDb.findByPlanIdNotDeleted(plan.getId())).thenReturn(List.of(oq));
            when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(Collections.emptyList());
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            PlanDetailResponseDTO result = planRestService.deletePlan(plan.getId());

            assertNotNull(result);
            assertEquals("Deleted", result.getStatus());
            verify(orderedQuantityDb).save(argThat(savedOq -> savedOq.getDeleted()));
        }

        @Test
        @DisplayName("Should allow Vendor to delete any plan")
        void deletePlan_AsVendor_Success() {
            mockSecurityContext(vendorUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setOrderedQuantities(new ArrayList<>());

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(orderedQuantityDb.findByPlanIdNotDeleted(plan.getId())).thenReturn(Collections.emptyList());
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(Collections.emptyList());
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            PlanDetailResponseDTO result = planRestService.deletePlan(plan.getId());

            assertNotNull(result);
            assertEquals("Deleted", result.getStatus());
        }
    }

    // ==================== GET CREATE PLAN FORM TESTS ====================
    @Nested
    @DisplayName("getCreatePlanForm Tests")
    class GetCreatePlanFormTests {

        @Test
        @DisplayName("Should get create plan form as Customer for own package")
        void getCreatePlanForm_AsCustomer_OwnPackage_Success() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            CreatePlanResponseDTO result = planRestService.getCreatePlanForm("PKG-001");

            assertNotNull(result);
            assertEquals("PKG-001", result.getPackageId());
        }

        @Test
        @DisplayName("Should throw exception when Customer accesses other's package form")
        void getCreatePlanForm_CustomerAccessOthersPackage_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", "other-user-id", "Pending");

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.getCreatePlanForm("PKG-001"));
            assertTrue(ex.getMessage().contains("Customer can only create plans in their own packages"));
        }

        @Test
        @DisplayName("Should allow Vendor to get create plan form for any package")
        void getCreatePlanForm_AsVendor_Success() {
            mockSecurityContext(vendorUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            CreatePlanResponseDTO result = planRestService.getCreatePlanForm("PKG-001");

            assertNotNull(result);
            assertEquals("PKG-001", result.getPackageId());
        }

        @Test
        @DisplayName("Should throw exception when package not found")
        void getCreatePlanForm_PackageNotFound_ThrowsException() {
            mockSecurityContext(customerUserDetails);

            when(packageDb.findByIdNotDeleted("PKG-999")).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.getCreatePlanForm("PKG-999"));
            assertTrue(ex.getMessage().contains("Package not found"));
        }

        @Test
        @DisplayName("Should throw exception when package not Pending")
        void getCreatePlanForm_PackageNotPending_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Processed");

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.getCreatePlanForm("PKG-001"));
            assertTrue(ex.getMessage().contains("Pending"));
        }

        @Test
        @DisplayName("Should allow Superadmin to get create plan form for any package")
        void getCreatePlanForm_AsSuperadmin_Success() {
            mockSecurityContext(superadminUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            CreatePlanResponseDTO result = planRestService.getCreatePlanForm("PKG-001");

            assertNotNull(result);
            assertEquals("PKG-001", result.getPackageId());
        }
    }
    // ...existing code...

    // ==================== ADDITIONAL TESTS FOR 100% COVERAGE ====================
    @Nested
    @DisplayName("Additional Coverage Tests")
    class AdditionalCoverageTests {

        // ========== createPlan additional branches ==========
        @Test
        @DisplayName("Should throw exception for Accommodation with different locations")
        void createPlan_AccommodationDifferentLocations_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            
            CreatePlanRequestDTO request = new CreatePlanRequestDTO();
            request.setPlanName("Hotel Stay");
            request.setActivityType("Accommodation");
            request.setStartDate(pkg.getStartDate().plusDays(1));
            request.setEndDate(pkg.getStartDate().plusDays(2));
            request.setStartLocation("Bali");
            request.setEndLocation("Jakarta"); // Different location

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.createPlan("PKG-001", request));
            assertTrue(ex.getMessage().contains("start location and end location must be the same"));
        }

        @Test
        @DisplayName("Should allow Superadmin to create plan for any package")
        void createPlan_AsSuperadmin_Success() {
            mockSecurityContext(superadminUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            CreatePlanRequestDTO request = createValidRequest(pkg);

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.save(any(Plan.class))).thenAnswer(invocation -> {
                Plan p = invocation.getArgument(0);
                p.setId(UUID.randomUUID());
                return p;
            });

            CreatePlanResponseDTO result = planRestService.createPlan("PKG-001", request);

            assertNotNull(result);
            assertEquals("New Plan", result.getPlanName());
        }

        @Test
        @DisplayName("Should throw exception when planName is empty string")
        void createPlan_EmptyPlanName_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            
            CreatePlanRequestDTO request = new CreatePlanRequestDTO();
            request.setPlanName("   "); // Empty/whitespace
            request.setActivityType("Tour");

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.createPlan("PKG-001", request));
            assertTrue(ex.getMessage().contains("Plan name is required"));
        }

        @Test
        @DisplayName("Should throw exception when activityType is empty string")
        void createPlan_EmptyActivityType_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            
            CreatePlanRequestDTO request = new CreatePlanRequestDTO();
            request.setPlanName("Test Plan");
            request.setActivityType("   "); // Empty/whitespace

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.createPlan("PKG-001", request));
            assertTrue(ex.getMessage().contains("Activity type is required"));
        }

        @Test
        @DisplayName("Should throw exception when startLocation is empty string")
        void createPlan_EmptyStartLocation_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            
            CreatePlanRequestDTO request = new CreatePlanRequestDTO();
            request.setPlanName("Test Plan");
            request.setActivityType("Tour");
            request.setStartDate(pkg.getStartDate().plusDays(1));
            request.setEndDate(pkg.getStartDate().plusDays(2));
            request.setStartLocation("   "); // Empty/whitespace

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.createPlan("PKG-001", request));
            assertTrue(ex.getMessage().contains("Start location is required"));
        }

        @Test
        @DisplayName("Should throw exception when endLocation is empty string")
        void createPlan_EmptyEndLocation_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            
            CreatePlanRequestDTO request = new CreatePlanRequestDTO();
            request.setPlanName("Test Plan");
            request.setActivityType("Tour");
            request.setStartDate(pkg.getStartDate().plusDays(1));
            request.setEndDate(pkg.getStartDate().plusDays(2));
            request.setStartLocation("Jakarta");
            request.setEndLocation("   "); // Empty/whitespace

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.createPlan("PKG-001", request));
            assertTrue(ex.getMessage().contains("End location is required"));
        }

        // ========== getPlansByPackageId additional branches ==========
        @Test
        @DisplayName("Should correctly count activities in plan list response")
        void getPlansByPackageId_CorrectActivitiesCount() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            
            // Add ordered quantities with mixed deleted status
            Activity activity = new Activity();
            activity.setId("ACT-001");
            activity.setActivityName("Tour");
            activity.setStartDate(baseStartDate);
            activity.setEndDate(baseStartDate.plusHours(4));

            OrderedQuantity activeOq1 = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(plan)
                    .activity(activity)
                    .orderedQuota(10)
                    .quota(50)
                    .price(100000L)
                    .startDate(activity.getStartDate())
                    .endDate(activity.getEndDate())
                    .deleted(false)
                    .build();

            OrderedQuantity activeOq2 = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(plan)
                    .activity(activity)
                    .orderedQuota(5)
                    .quota(50)
                    .price(50000L)
                    .startDate(activity.getStartDate())
                    .endDate(activity.getEndDate())
                    .deleted(false)
                    .build();

            OrderedQuantity deletedOq = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(plan)
                    .activity(activity)
                    .orderedQuota(3)
                    .quota(50)
                    .price(30000L)
                    .startDate(activity.getStartDate())
                    .endDate(activity.getEndDate())
                    .deleted(true)
                    .build();

            plan.setOrderedQuantities(Arrays.asList(activeOq1, activeOq2, deletedOq));

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(plan));

            List<PlanListResponseDTO> result = planRestService.getPlansByPackageId("PKG-001");

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(2, result.get(0).getActivitiesCount()); // Only non-deleted
        }

        @Test
        @DisplayName("Should return zero activities count when orderedQuantities is null")
        void getPlansByPackageId_NullOrderedQuantities_ZeroCount() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setOrderedQuantities(null);

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(plan));

            List<PlanListResponseDTO> result = planRestService.getPlansByPackageId("PKG-001");

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(0, result.get(0).getActivitiesCount());
        }

        // ========== getPlanById additional branches ==========
        @Test
        @DisplayName("Should return empty list when all ordered quantities are deleted")
        void getPlanById_AllOrderedQuantitiesDeleted_ReturnsEmptyList() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            
            Activity activity = new Activity();
            activity.setId("ACT-001");
            activity.setActivityName("Tour");
            activity.setStartDate(baseStartDate);
            activity.setEndDate(baseStartDate.plusHours(4));

            OrderedQuantity deletedOq = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(plan)
                    .activity(activity)
                    .orderedQuota(10)
                    .quota(50)
                    .price(100000L)
                    .startDate(activity.getStartDate())
                    .endDate(activity.getEndDate())
                    .deleted(true)
                    .build();

            plan.setOrderedQuantities(List.of(deletedOq));

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));

            PlanDetailResponseDTO result = planRestService.getPlanById(plan.getId());

            assertNotNull(result);
            assertNotNull(result.getOrderedQuantities());
            assertTrue(result.getOrderedQuantities().isEmpty());
        }

        @Test
        @DisplayName("Should return empty ordered quantities list when list is empty")
        void getPlanById_EmptyOrderedQuantities_ReturnsEmptyList() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setOrderedQuantities(new ArrayList<>()); // Empty list, not null

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));

            PlanDetailResponseDTO result = planRestService.getPlanById(plan.getId());

            assertNotNull(result);
            assertNull(result.getOrderedQuantities()); // Empty list results in null based on implementation
        }

        // ========== updatePlan additional branches ==========
        @Test
        @DisplayName("Should throw exception when planName is empty string in update")
        void updatePlan_EmptyPlanName_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setOrderedQuantities(new ArrayList<>());

            UpdatePlanRequestDTO request = new UpdatePlanRequestDTO();
            request.setPlanName("   "); // Empty/whitespace

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.updatePlan(plan.getId(), request));
            assertTrue(ex.getMessage().contains("Plan name is required"));
        }

        @Test
        @DisplayName("Should throw exception when startLocation is empty string in update")
        void updatePlan_EmptyStartLocation_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setOrderedQuantities(new ArrayList<>());

            UpdatePlanRequestDTO request = new UpdatePlanRequestDTO();
            request.setPlanName("Updated Plan");
            request.setStartDate(pkg.getStartDate().plusDays(1));
            request.setEndDate(pkg.getStartDate().plusDays(2));
            request.setStartLocation("   "); // Empty/whitespace

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.updatePlan(plan.getId(), request));
            assertTrue(ex.getMessage().contains("Start location is required"));
        }

        @Test
        @DisplayName("Should throw exception when endLocation is empty string in update")
        void updatePlan_EmptyEndLocation_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setOrderedQuantities(new ArrayList<>());

            UpdatePlanRequestDTO request = new UpdatePlanRequestDTO();
            request.setPlanName("Updated Plan");
            request.setStartDate(pkg.getStartDate().plusDays(1));
            request.setEndDate(pkg.getStartDate().plusDays(2));
            request.setStartLocation("Jakarta");
            request.setEndLocation("   "); // Empty/whitespace

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> planRestService.updatePlan(plan.getId(), request));
            assertTrue(ex.getMessage().contains("End location is required"));
        }

        @Test
        @DisplayName("Should allow Vendor to update any plan")
        void updatePlan_AsVendor_Success() {
            mockSecurityContext(vendorUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setOrderedQuantities(new ArrayList<>());

            UpdatePlanRequestDTO request = new UpdatePlanRequestDTO();
            request.setPlanName("Updated Plan");
            request.setStartDate(pkg.getStartDate().plusDays(1));
            request.setEndDate(pkg.getStartDate().plusDays(3));
            request.setStartLocation("Surabaya");
            request.setEndLocation("Malang");

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));

            PlanDetailResponseDTO result = planRestService.updatePlan(plan.getId(), request);

            assertNotNull(result);
            assertEquals("Updated Plan", result.getPlanName());
        }

        @Test
        @DisplayName("Should allow Superadmin to update any plan")
        void updatePlan_AsSuperadmin_Success() {
            mockSecurityContext(superadminUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setOrderedQuantities(new ArrayList<>());

            UpdatePlanRequestDTO request = new UpdatePlanRequestDTO();
            request.setPlanName("Updated Plan");
            request.setStartDate(pkg.getStartDate().plusDays(1));
            request.setEndDate(pkg.getStartDate().plusDays(3));
            request.setStartLocation("Surabaya");
            request.setEndLocation("Malang");

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));

            PlanDetailResponseDTO result = planRestService.updatePlan(plan.getId(), request);

            assertNotNull(result);
            assertEquals("Updated Plan", result.getPlanName());
        }

        // @Test
        // @DisplayName("Should update plan when orderedQuantities is null")
        // void updatePlan_NullOrderedQuantities_Success() {
        //     mockSecurityContext(customerUserDetails);
        //     Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
        //     Plan plan = createTestPlan(pkg, "Unfulfilled");
        //     plan.setOrderedQuantities(null); // null, not empty list

        //     UpdatePlanRequestDTO request = new UpdatePlanRequestDTO();
        //     request.setPlanName("Updated Plan");
        //     request.setStartDate(pkg.getStartDate().plusDays(1));
        //     request.setEndDate(pkg.getStartDate().plusDays(3));
        //     request.setStartLocation("Surabaya");
        //     request.setEndLocation("Malang");

        //     when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
        //     when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
        //     when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));

        //     // Should not throw NullPointerException
        //     PlanDetailResponseDTO result = planRestService.updatePlan(plan.getId(), request);

        //     assertNotNull(result);
        //     assertEquals("Updated Plan", result.getPlanName());
        // }

        // ========== deletePlan additional branches ==========
        @Test
        @DisplayName("Should delete plan with multiple ordered quantities")
        void deletePlan_MultipleOrderedQuantities_CascadeDelete() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            pkg.setPrice(300000L);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setPrice(200000L);

            Activity activity1 = new Activity();
            activity1.setId("ACT-001");
            activity1.setActivityName("Tour 1");
            activity1.setStartDate(baseStartDate);
            activity1.setEndDate(baseStartDate.plusHours(4));

            Activity activity2 = new Activity();
            activity2.setId("ACT-002");
            activity2.setActivityName("Tour 2");
            activity2.setStartDate(baseStartDate);
            activity2.setEndDate(baseStartDate.plusHours(4));

            OrderedQuantity oq1 = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(plan)
                    .activity(activity1)
                    .orderedQuota(10)
                    .quota(50)
                    .price(100000L)
                    .startDate(activity1.getStartDate())
                    .endDate(activity1.getEndDate())
                    .deleted(false)
                    .build();

            OrderedQuantity oq2 = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(plan)
                    .activity(activity2)
                    .orderedQuota(5)
                    .quota(30)
                    .price(100000L)
                    .startDate(activity2.getStartDate())
                    .endDate(activity2.getEndDate())
                    .deleted(false)
                    .build();

            plan.setOrderedQuantities(Arrays.asList(oq1, oq2));

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(orderedQuantityDb.findByPlanIdNotDeleted(plan.getId())).thenReturn(Arrays.asList(oq1, oq2));
            when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(Collections.emptyList());
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            PlanDetailResponseDTO result = planRestService.deletePlan(plan.getId());

            assertNotNull(result);
            assertEquals("Deleted", result.getStatus());
            verify(orderedQuantityDb, times(2)).save(any(OrderedQuantity.class));
        }

        @Test
        @DisplayName("Should allow Superadmin to delete any plan")
        void deletePlan_AsSuperadmin_Success() {
            mockSecurityContext(superadminUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setOrderedQuantities(new ArrayList<>());

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(orderedQuantityDb.findByPlanIdNotDeleted(plan.getId())).thenReturn(Collections.emptyList());
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(Collections.emptyList());
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            PlanDetailResponseDTO result = planRestService.deletePlan(plan.getId());

            assertNotNull(result);
            assertEquals("Deleted", result.getStatus());
        }

        @Test
        @DisplayName("Should update package price after delete with remaining plans")
        void deletePlan_UpdatePackagePriceWithRemainingPlans() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            pkg.setPrice(300000L);
            
            Plan planToDelete = createTestPlan(pkg, "Unfulfilled");
            planToDelete.setPrice(100000L);
            planToDelete.setOrderedQuantities(new ArrayList<>());

            Plan remainingPlan = createTestPlan(pkg, "Unfulfilled");
            remainingPlan.setPrice(200000L);

            when(planDb.findByIdNotDeleted(planToDelete.getId())).thenReturn(Optional.of(planToDelete));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(orderedQuantityDb.findByPlanIdNotDeleted(planToDelete.getId())).thenReturn(Collections.emptyList());
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(remainingPlan));
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> {
                Package p = inv.getArgument(0);
                assertEquals(200000L, p.getPrice()); // Verify price is recalculated
                return p;
            });

            PlanDetailResponseDTO result = planRestService.deletePlan(planToDelete.getId());

            assertNotNull(result);
            verify(packageDb).save(any(Package.class));
        }

        @Test
        @DisplayName("Should handle plan with null price when deleting")
        void deletePlan_NullPlanPrice_Success() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setPrice(null); // null price
            plan.setOrderedQuantities(new ArrayList<>());

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(orderedQuantityDb.findByPlanIdNotDeleted(plan.getId())).thenReturn(Collections.emptyList());
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(Collections.emptyList());
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            PlanDetailResponseDTO result = planRestService.deletePlan(plan.getId());

            assertNotNull(result);
            assertEquals("Deleted", result.getStatus());
        }

        // ========== getPlanForEdit additional branches ==========
        @Test
        @DisplayName("Should allow Superadmin to get any plan for edit")
        void getPlanForEdit_AsSuperadmin_Success() {
            mockSecurityContext(superadminUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));

            PlanDetailResponseDTO result = planRestService.getPlanForEdit(plan.getId());

            assertNotNull(result);
            assertEquals(plan.getId(), result.getId());
        }

        // ========== convertToOrderedQuantityResponseDTO coverage ==========
        @Test
        @DisplayName("Should correctly convert ordered quantity with activity details")
        void getPlanById_ConvertsOrderedQuantityCorrectly() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Fulfilled");

            Activity activity = new Activity();
            activity.setId("ACT-001");
            activity.setActivityName("Beach Tour");
            activity.setStartDate(baseStartDate);
            activity.setEndDate(baseStartDate.plusHours(4));
            activity.setPrice(50000L);
            activity.setCapacity(100);

            OrderedQuantity oq = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(plan)
                    .activity(activity)
                    .orderedQuota(10)
                    .quota(100)
                    .price(50000L)
                    .startDate(activity.getStartDate())
                    .endDate(activity.getEndDate())
                    .deleted(false)
                    .build();
            plan.setOrderedQuantities(List.of(oq));

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));

            PlanDetailResponseDTO result = planRestService.getPlanById(plan.getId());

            assertNotNull(result);
            assertNotNull(result.getOrderedQuantities());
            assertEquals(1, result.getOrderedQuantities().size());
            
            var oqDto = result.getOrderedQuantities().get(0);
            assertEquals("Beach Tour", oqDto.getActivityName());
            assertEquals("ACT-001", oqDto.getActivityId());
            assertEquals(10, oqDto.getOrderedQuota());
            assertEquals(100, oqDto.getQuota());
            assertEquals(50000L, oqDto.getPrice());
            assertEquals(500000L, oqDto.getTotal()); // price * orderedQuota
            assertFalse(oqDto.getDeleted());
        }

        // ========== Package date boundaries ==========
        @Test
        @DisplayName("Should allow plan dates equal to package dates")
        void createPlan_DatesEqualToPackageDates_Success() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            
            CreatePlanRequestDTO request = new CreatePlanRequestDTO();
            request.setPlanName("Test Plan");
            request.setActivityType("Tour");
            request.setStartDate(pkg.getStartDate()); // Equal to package start
            request.setEndDate(pkg.getEndDate());     // Equal to package end
            request.setStartLocation("Jakarta");
            request.setEndLocation("Bandung");

            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.save(any(Plan.class))).thenAnswer(invocation -> {
                Plan p = invocation.getArgument(0);
                p.setId(UUID.randomUUID());
                return p;
            });

            CreatePlanResponseDTO result = planRestService.createPlan("PKG-001", request);

            assertNotNull(result);
            assertEquals("Test Plan", result.getPlanName());
        }

        @Test
        @DisplayName("Should allow update with plan dates equal to package dates")
        void updatePlan_DatesEqualToPackageDates_Success() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setOrderedQuantities(new ArrayList<>());

            UpdatePlanRequestDTO request = new UpdatePlanRequestDTO();
            request.setPlanName("Updated Plan");
            request.setStartDate(pkg.getStartDate()); // Equal to package start
            request.setEndDate(pkg.getEndDate());     // Equal to package end
            request.setStartLocation("Jakarta");
            request.setEndLocation("Bandung");

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));

            PlanDetailResponseDTO result = planRestService.updatePlan(plan.getId(), request);

            assertNotNull(result);
            assertEquals("Updated Plan", result.getPlanName());
        }

        // ========== Accommodation case sensitivity ==========
        @Test
        @DisplayName("Should handle mixed case Accommodation in update validation")
        void updatePlan_AccommodationMixedCase_ValidateLocations() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending");
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setActivityType("ACCOMMODATION"); // uppercase
            plan.setOrderedQuantities(new ArrayList<>());

            UpdatePlanRequestDTO request = new UpdatePlanRequestDTO();
            request.setPlanName("Hotel Stay");
            request.setStartDate(pkg.getStartDate().plusDays(1));
            request.setEndDate(pkg.getStartDate().plusDays(2));
            request.setStartLocation("Bali");
            request.setEndLocation("Bali"); // Same as start

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(packageDb.findByIdNotDeleted("PKG-001")).thenReturn(Optional.of(pkg));
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));

            PlanDetailResponseDTO result = planRestService.updatePlan(plan.getId(), request);

            assertNotNull(result);
        }
    }

}
    



