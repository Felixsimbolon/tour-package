package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.*;
import apap.ti._5.tour_package_2306219575_be.model.Package;
import apap.ti._5.tour_package_2306219575_be.repository.*;
import apap.ti._5.tour_package_2306219575_be.restdto.request.orderedactivity.CreateOrderedQuantityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.orderedactivity.UpdateOrderedQuantityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.orderedquantity.OrderedQuantityResponseDTO;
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
class OrderedQuantityServiceImplTest {

    @Mock private OrderedQuantityDb orderedQuantityDb;
    @Mock private PlanDb planDb;
    @Mock private ActivityDb activityDb;
    @Mock private PackageDb packageDb;
    @Mock private Authentication authentication;
    @Mock private SecurityContext securityContext;

    @InjectMocks
    private OrderedQuantityRestServiceImpl orderedQuantityRestService;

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
        
        baseStartDate = LocalDateTime.now().plusDays(1).withNano(0);
        baseEndDate = LocalDateTime.now().plusDays(10).withNano(0);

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

    private Package createTestPackage(String id, String userId, String status, Integer quota) {
        Package pkg = new Package();
        pkg.setId(id);
        pkg.setUserId(userId);
        pkg.setStatus(status);
        pkg.setQuota(quota);
        pkg.setPrice(0L);
        pkg.setPackageName("Test Package");
        pkg.setStartDate(baseStartDate);
        pkg.setEndDate(baseEndDate);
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
        plan.setEndDate(baseEndDate);
        plan.setStartLocation("Jakarta");
        plan.setEndLocation("Bandung");
        plan.setStatus(status);
        plan.setPrice(0L);
        plan.setOrderedQuantities(new ArrayList<>());
        return plan;
    }

    private Activity createTestActivity(String activityType, String startLocation, String endLocation) {
        Activity activity = new Activity();
        activity.setId("ACT-001");
        activity.setActivityName("Test Activity");
        activity.setActivityType(activityType);
        activity.setStartDate(baseStartDate);
        activity.setEndDate(baseEndDate);
        activity.setStartLocation(startLocation);
        activity.setEndLocation(endLocation);
        activity.setCapacity(100);
        activity.setPrice(50000L);
        activity.setIsDeleted(false);
        return activity;
    }

    private OrderedQuantity createTestOrderedQuantity(Plan plan, Activity activity, Integer orderedQuota) {
        return OrderedQuantity.builder()
                .id(UUID.randomUUID())
                .plan(plan)
                .activity(activity)
                .orderedQuota(orderedQuota)
                .quota(activity.getCapacity())
                .price(activity.getPrice())
                .startDate(activity.getStartDate())
                .endDate(activity.getEndDate())
                .deleted(false)
                .build();
    }

    // ==================== ADD ORDERED QUANTITY TO PLAN TESTS ====================
    @Nested
    @DisplayName("addOrderedQuantityToPlan Tests")
    class AddOrderedQuantityToPlanTests {

        @Test
        @DisplayName("Should add ordered quantity successfully")
        void addOrderedQuantityToPlan_Success() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");

            CreateOrderedQuantityRequestDTO request = new CreateOrderedQuantityRequestDTO();
            request.setPlanId(plan.getId());
            request.setActivityId("ACT-001");
            request.setOrderedQuota(10);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId())).thenReturn(0);
            when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(inv -> {
                OrderedQuantity oq = inv.getArgument(0);
                oq.setId(UUID.randomUUID());
                return oq;
            });
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(plan));
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            OrderedQuantityResponseDTO result = orderedQuantityRestService.addOrderedQuantityToPlan(request);

            assertNotNull(result);
            assertEquals(10, result.getOrderedQuota());
            assertEquals(50000L, result.getPrice());
            assertEquals(500000L, result.getTotal()); // 50000 * 10
            assertFalse(result.getDeleted());
            verify(orderedQuantityDb).save(any(OrderedQuantity.class));
        }

        @Test
        @DisplayName("Should throw exception when planId is null")
        void addOrderedQuantityToPlan_NullPlanId_ThrowsException() {
            mockSecurityContext(customerUserDetails);

            CreateOrderedQuantityRequestDTO request = new CreateOrderedQuantityRequestDTO();
            request.setPlanId(null);
            request.setActivityId("ACT-001");
            request.setOrderedQuota(10);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.addOrderedQuantityToPlan(request));
            assertTrue(ex.getMessage().contains("Plan ID is required"));
        }

        @Test
        @DisplayName("Should throw exception when activityId is null")
        void addOrderedQuantityToPlan_NullActivityId_ThrowsException() {
            mockSecurityContext(customerUserDetails);

            CreateOrderedQuantityRequestDTO request = new CreateOrderedQuantityRequestDTO();
            request.setPlanId(UUID.randomUUID());
            request.setActivityId(null);
            request.setOrderedQuota(10);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.addOrderedQuantityToPlan(request));
            assertTrue(ex.getMessage().contains("Activity ID is required"));
        }

        @Test
        @DisplayName("Should throw exception when orderedQuota is null")
        void addOrderedQuantityToPlan_NullOrderedQuota_ThrowsException() {
            mockSecurityContext(customerUserDetails);

            CreateOrderedQuantityRequestDTO request = new CreateOrderedQuantityRequestDTO();
            request.setPlanId(UUID.randomUUID());
            request.setActivityId("ACT-001");
            request.setOrderedQuota(null);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.addOrderedQuantityToPlan(request));
            assertTrue(ex.getMessage().contains("Ordered quota must be greater than or equal to 0"));
        }

        @Test
        @DisplayName("Should throw exception when orderedQuota is negative")
        void addOrderedQuantityToPlan_NegativeOrderedQuota_ThrowsException() {
            mockSecurityContext(customerUserDetails);

            CreateOrderedQuantityRequestDTO request = new CreateOrderedQuantityRequestDTO();
            request.setPlanId(UUID.randomUUID());
            request.setActivityId("ACT-001");
            request.setOrderedQuota(-5);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.addOrderedQuantityToPlan(request));
            assertTrue(ex.getMessage().contains("Ordered quota must be greater than or equal to 0"));
        }

        @Test
        @DisplayName("Should throw exception when plan not found")
        void addOrderedQuantityToPlan_PlanNotFound_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            UUID planId = UUID.randomUUID();

            CreateOrderedQuantityRequestDTO request = new CreateOrderedQuantityRequestDTO();
            request.setPlanId(planId);
            request.setActivityId("ACT-001");
            request.setOrderedQuota(10);

            when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.addOrderedQuantityToPlan(request));
            assertTrue(ex.getMessage().contains("Plan not found"));
        }

        @Test
        @DisplayName("Should throw exception when Customer accesses other's package")
        void addOrderedQuantityToPlan_CustomerAccessOthersPackage_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", "other-user-id", "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");

            CreateOrderedQuantityRequestDTO request = new CreateOrderedQuantityRequestDTO();
            request.setPlanId(plan.getId());
            request.setActivityId("ACT-001");
            request.setOrderedQuota(10);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.addOrderedQuantityToPlan(request));
            assertTrue(ex.getMessage().contains("not authorized"));
        }

        @Test
        @DisplayName("Should throw exception when package status is not Pending")
        void addOrderedQuantityToPlan_PackageNotPending_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Processed", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");

            CreateOrderedQuantityRequestDTO request = new CreateOrderedQuantityRequestDTO();
            request.setPlanId(plan.getId());
            request.setActivityId("ACT-001");
            request.setOrderedQuota(10);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.addOrderedQuantityToPlan(request));
            assertTrue(ex.getMessage().contains("Pending"));
        }

        @Test
        @DisplayName("Should throw exception when activity not found")
        void addOrderedQuantityToPlan_ActivityNotFound_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");

            CreateOrderedQuantityRequestDTO request = new CreateOrderedQuantityRequestDTO();
            request.setPlanId(plan.getId());
            request.setActivityId("ACT-999");
            request.setOrderedQuota(10);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(activityDb.findById("ACT-999")).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.addOrderedQuantityToPlan(request));
            assertTrue(ex.getMessage().contains("Activity not found"));
        }

        @Test
        @DisplayName("Should throw exception when activity is deleted")
        void addOrderedQuantityToPlan_DeletedActivity_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            activity.setIsDeleted(true);

            CreateOrderedQuantityRequestDTO request = new CreateOrderedQuantityRequestDTO();
            request.setPlanId(plan.getId());
            request.setActivityId("ACT-001");
            request.setOrderedQuota(10);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.addOrderedQuantityToPlan(request));
            assertTrue(ex.getMessage().contains("deleted activity"));
        }

        @Test
        @DisplayName("Should throw exception when activity type mismatch")
        void addOrderedQuantityToPlan_ActivityTypeMismatch_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setActivityType("Tour");
            Activity activity = createTestActivity("Flight", "Jakarta", "Bandung");

            CreateOrderedQuantityRequestDTO request = new CreateOrderedQuantityRequestDTO();
            request.setPlanId(plan.getId());
            request.setActivityId("ACT-001");
            request.setOrderedQuota(10);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.addOrderedQuantityToPlan(request));
            assertTrue(ex.getMessage().contains("Activity type mismatch"));
        }

        @Test
        @DisplayName("Should throw exception when activity startDate before plan startDate")
        void addOrderedQuantityToPlan_ActivityStartDateBeforePlanStartDate_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setStartDate(baseStartDate.plusDays(2));
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            activity.setStartDate(baseStartDate); // Before plan

            CreateOrderedQuantityRequestDTO request = new CreateOrderedQuantityRequestDTO();
            request.setPlanId(plan.getId());
            request.setActivityId("ACT-001");
            request.setOrderedQuota(10);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.addOrderedQuantityToPlan(request));
            assertTrue(ex.getMessage().contains("Activity start date cannot be before plan start date"));
        }

        @Test
        @DisplayName("Should throw exception when activity endDate after plan endDate")
        void addOrderedQuantityToPlan_ActivityEndDateAfterPlanEndDate_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setEndDate(baseEndDate.minusDays(2));
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            activity.setEndDate(baseEndDate); // After plan

            CreateOrderedQuantityRequestDTO request = new CreateOrderedQuantityRequestDTO();
            request.setPlanId(plan.getId());
            request.setActivityId("ACT-001");
            request.setOrderedQuota(10);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.addOrderedQuantityToPlan(request));
            assertTrue(ex.getMessage().contains("Activity end date cannot be after plan end date"));
        }

        @Test
        @DisplayName("Should throw exception when start location mismatch")
        void addOrderedQuantityToPlan_StartLocationMismatch_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setStartLocation("Jakarta");
            Activity activity = createTestActivity("Tour", "Surabaya", "Bandung");

            CreateOrderedQuantityRequestDTO request = new CreateOrderedQuantityRequestDTO();
            request.setPlanId(plan.getId());
            request.setActivityId("ACT-001");
            request.setOrderedQuota(10);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.addOrderedQuantityToPlan(request));
            assertTrue(ex.getMessage().contains("Start location mismatch"));
        }

        @Test
        @DisplayName("Should throw exception when end location mismatch")
        void addOrderedQuantityToPlan_EndLocationMismatch_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setEndLocation("Bandung");
            Activity activity = createTestActivity("Tour", "Jakarta", "Surabaya");

            CreateOrderedQuantityRequestDTO request = new CreateOrderedQuantityRequestDTO();
            request.setPlanId(plan.getId());
            request.setActivityId("ACT-001");
            request.setOrderedQuota(10);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.addOrderedQuantityToPlan(request));
            assertTrue(ex.getMessage().contains("End location mismatch"));
        }

        @Test
        @DisplayName("Should throw exception when ordered quota exceeds activity capacity")
        void addOrderedQuantityToPlan_ExceedsActivityCapacity_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            activity.setCapacity(50);

            CreateOrderedQuantityRequestDTO request = new CreateOrderedQuantityRequestDTO();
            request.setPlanId(plan.getId());
            request.setActivityId("ACT-001");
            request.setOrderedQuota(100); // Exceeds capacity

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.addOrderedQuantityToPlan(request));
            assertTrue(ex.getMessage().contains("exceeds activity capacity"));
        }

        @Test
        @DisplayName("Should throw exception when total ordered quota exceeds package quota")
        void addOrderedQuantityToPlan_ExceedsPackageQuota_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 50);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");

            CreateOrderedQuantityRequestDTO request = new CreateOrderedQuantityRequestDTO();
            request.setPlanId(plan.getId());
            request.setActivityId("ACT-001");
            request.setOrderedQuota(30);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId())).thenReturn(30); // Already 30

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.addOrderedQuantityToPlan(request));
            assertTrue(ex.getMessage().contains("exceed package quota"));
        }

        @Test
        @DisplayName("Should update plan status to Fulfilled when total equals package quota")
        void addOrderedQuantityToPlan_PlanBecomesFulfilled() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 50);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");

            CreateOrderedQuantityRequestDTO request = new CreateOrderedQuantityRequestDTO();
            request.setPlanId(plan.getId());
            request.setActivityId("ACT-001");
            request.setOrderedQuota(50); // Exactly package quota

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId()))
                    .thenReturn(0)  // First call: before add
                    .thenReturn(50); // After add
            when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(inv -> {
                OrderedQuantity oq = inv.getArgument(0);
                oq.setId(UUID.randomUUID());
                return oq;
            });
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(plan));
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            OrderedQuantityResponseDTO result = orderedQuantityRestService.addOrderedQuantityToPlan(request);

            assertNotNull(result);
            verify(planDb).save(argThat(savedPlan -> "Fulfilled".equals(savedPlan.getStatus())));
        }

        @Test
        @DisplayName("Should allow Vendor to add ordered quantity to any package")
        void addOrderedQuantityToPlan_AsVendor_Success() {
            mockSecurityContext(vendorUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");

            CreateOrderedQuantityRequestDTO request = new CreateOrderedQuantityRequestDTO();
            request.setPlanId(plan.getId());
            request.setActivityId("ACT-001");
            request.setOrderedQuota(10);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId())).thenReturn(0);
            when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(inv -> {
                OrderedQuantity oq = inv.getArgument(0);
                oq.setId(UUID.randomUUID());
                return oq;
            });
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(plan));
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            OrderedQuantityResponseDTO result = orderedQuantityRestService.addOrderedQuantityToPlan(request);

            assertNotNull(result);
        }

        @Test
        @DisplayName("Should throw exception when package is null in plan")
        void addOrderedQuantityToPlan_NullPackage_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Plan plan = createTestPlan(null, "Unfulfilled"); // Package is null
            plan.setPackageEntity(null);

            CreateOrderedQuantityRequestDTO request = new CreateOrderedQuantityRequestDTO();
            request.setPlanId(plan.getId());
            request.setActivityId("ACT-001");
            request.setOrderedQuota(10);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.addOrderedQuantityToPlan(request));
            assertTrue(ex.getMessage().contains("Package not found"));
        }
    }

    // ==================== GET ORDERED ACTIVITIES BY PLAN TESTS ====================
    @Nested
    @DisplayName("getOrderedActivitiesByPlan Tests")
    class GetOrderedActivitiesByPlanTests {

        @Test
        @DisplayName("Should get ordered activities successfully")
        void getOrderedActivitiesByPlan_Success() {
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 10);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(orderedQuantityDb.findByPlanIdNotDeleted(plan.getId())).thenReturn(List.of(oq));

            List<OrderedQuantityResponseDTO> result = orderedQuantityRestService.getOrderedActivitiesByPlan(plan.getId());

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(10, result.get(0).getOrderedQuota());
            assertEquals(500000L, result.get(0).getTotal()); // 50000 * 10
        }

        @Test
        @DisplayName("Should return empty list when no ordered activities")
        void getOrderedActivitiesByPlan_EmptyList() {
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(orderedQuantityDb.findByPlanIdNotDeleted(plan.getId())).thenReturn(Collections.emptyList());

            List<OrderedQuantityResponseDTO> result = orderedQuantityRestService.getOrderedActivitiesByPlan(plan.getId());

            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("Should throw exception when plan not found")
        void getOrderedActivitiesByPlan_PlanNotFound_ThrowsException() {
            UUID planId = UUID.randomUUID();

            when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.getOrderedActivitiesByPlan(planId));
            assertTrue(ex.getMessage().contains("Plan not found"));
        }

        @Test
        @DisplayName("Should return multiple ordered activities")
        void getOrderedActivitiesByPlan_MultipleActivities() {
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            
            Activity activity1 = createTestActivity("Tour", "Jakarta", "Bandung");
            activity1.setId("ACT-001");
            Activity activity2 = createTestActivity("Tour", "Jakarta", "Bandung");
            activity2.setId("ACT-002");
            
            OrderedQuantity oq1 = createTestOrderedQuantity(plan, activity1, 10);
            OrderedQuantity oq2 = createTestOrderedQuantity(plan, activity2, 20);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(orderedQuantityDb.findByPlanIdNotDeleted(plan.getId())).thenReturn(Arrays.asList(oq1, oq2));

            List<OrderedQuantityResponseDTO> result = orderedQuantityRestService.getOrderedActivitiesByPlan(plan.getId());

            assertNotNull(result);
            assertEquals(2, result.size());
        }
    }

    // ==================== GET ORDERED QUANTITY BY ID TESTS ====================
    @Nested
    @DisplayName("getOrderedQuantityById Tests")
    class GetOrderedQuantityByIdTests {

        @Test
        @DisplayName("Should get ordered quantity by id successfully")
        void getOrderedQuantityById_Success() {
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 10);

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));

            OrderedQuantityResponseDTO result = orderedQuantityRestService.getOrderedQuantityById(oq.getId());

            assertNotNull(result);
            assertEquals(oq.getId(), result.getId());
            assertEquals(10, result.getOrderedQuota());
            assertEquals("ACT-001", result.getActivityId());
            assertEquals("Test Activity", result.getActivityName());
        }

        @Test
        @DisplayName("Should throw exception when ordered quantity not found")
        void getOrderedQuantityById_NotFound_ThrowsException() {
            UUID oqId = UUID.randomUUID();

            when(orderedQuantityDb.findByIdNotDeleted(oqId)).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.getOrderedQuantityById(oqId));
            assertTrue(ex.getMessage().contains("Ordered quantity not found"));
        }
    }
    // ...existing code...

    // ==================== UPDATE ORDERED QUANTITY TESTS ====================
    @Nested
    @DisplayName("updateOrderedQuantity Tests")
    class UpdateOrderedQuantityTests {

        @Test
        @DisplayName("Should update ordered quantity successfully")
        void updateOrderedQuantity_Success() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 10);

            UpdateOrderedQuantityRequestDTO request = new UpdateOrderedQuantityRequestDTO();
            request.setOrderedQuota(20);

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));
            when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId())).thenReturn(10);
            when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(plan));
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            OrderedQuantityResponseDTO result = orderedQuantityRestService.updateOrderedQuantity(oq.getId(), request);

            assertNotNull(result);
            assertEquals(20, result.getOrderedQuota());
            assertEquals(1000000L, result.getTotal()); // 50000 * 20
        }

        @Test
        @DisplayName("Should throw exception when ordered quantity not found")
        void updateOrderedQuantity_NotFound_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            UUID oqId = UUID.randomUUID();

            UpdateOrderedQuantityRequestDTO request = new UpdateOrderedQuantityRequestDTO();
            request.setOrderedQuota(20);

            when(orderedQuantityDb.findByIdNotDeleted(oqId)).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.updateOrderedQuantity(oqId, request));
            assertTrue(ex.getMessage().contains("Ordered quantity not found"));
        }

        @Test
        @DisplayName("Should throw exception when Customer updates other's package")
        void updateOrderedQuantity_CustomerAccessOthersPackage_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", "other-user-id", "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 10);

            UpdateOrderedQuantityRequestDTO request = new UpdateOrderedQuantityRequestDTO();
            request.setOrderedQuota(20);

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.updateOrderedQuantity(oq.getId(), request));
            assertTrue(ex.getMessage().contains("not authorized"));
        }

        @Test
        @DisplayName("Should throw exception when package status is not Pending")
        void updateOrderedQuantity_PackageNotPending_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Processed", 100);
            Plan plan = createTestPlan(pkg, "Fulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 10);

            UpdateOrderedQuantityRequestDTO request = new UpdateOrderedQuantityRequestDTO();
            request.setOrderedQuota(20);

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.updateOrderedQuantity(oq.getId(), request));
            assertTrue(ex.getMessage().contains("Pending"));
        }

        @Test
        @DisplayName("Should throw exception when ordered quota is null")
        void updateOrderedQuantity_NullOrderedQuota_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 10);

            UpdateOrderedQuantityRequestDTO request = new UpdateOrderedQuantityRequestDTO();
            request.setOrderedQuota(null);

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.updateOrderedQuantity(oq.getId(), request));
            assertTrue(ex.getMessage().contains("Ordered quota must be greater than or equal to 0"));
        }

        @Test
        @DisplayName("Should throw exception when ordered quota is negative")
        void updateOrderedQuantity_NegativeOrderedQuota_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 10);

            UpdateOrderedQuantityRequestDTO request = new UpdateOrderedQuantityRequestDTO();
            request.setOrderedQuota(-5);

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.updateOrderedQuantity(oq.getId(), request));
            assertTrue(ex.getMessage().contains("Ordered quota must be greater than or equal to 0"));
        }

        @Test
        @DisplayName("Should throw exception when ordered quota exceeds activity capacity")
        void updateOrderedQuantity_ExceedsActivityCapacity_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            activity.setCapacity(50);
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 10);
            oq.setQuota(50); // Activity capacity

            UpdateOrderedQuantityRequestDTO request = new UpdateOrderedQuantityRequestDTO();
            request.setOrderedQuota(100); // Exceeds capacity

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.updateOrderedQuantity(oq.getId(), request));
            assertTrue(ex.getMessage().contains("exceeds activity quota/capacity"));
        }

        @Test
        @DisplayName("Should throw exception when total ordered quota exceeds package quota")
        void updateOrderedQuantity_ExceedsPackageQuota_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 50);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 10);

            UpdateOrderedQuantityRequestDTO request = new UpdateOrderedQuantityRequestDTO();
            request.setOrderedQuota(60); // Will exceed package quota

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));
            when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId())).thenReturn(30); // Existing total
            // newTotal = 30 - 10 + 60 = 80 > 50 (package quota)

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.updateOrderedQuantity(oq.getId(), request));
            assertTrue(ex.getMessage().contains("exceed package quota"));
        }

        @Test
        @DisplayName("Should allow Vendor to update any ordered quantity")
        void updateOrderedQuantity_AsVendor_Success() {
            mockSecurityContext(vendorUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 10);

            UpdateOrderedQuantityRequestDTO request = new UpdateOrderedQuantityRequestDTO();
            request.setOrderedQuota(20);

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));
            when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId())).thenReturn(10);
            when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(plan));
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            OrderedQuantityResponseDTO result = orderedQuantityRestService.updateOrderedQuantity(oq.getId(), request);

            assertNotNull(result);
            assertEquals(20, result.getOrderedQuota());
        }

        @Test
        @DisplayName("Should allow Superadmin to update any ordered quantity")
        void updateOrderedQuantity_AsSuperadmin_Success() {
            mockSecurityContext(superadminUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 10);

            UpdateOrderedQuantityRequestDTO request = new UpdateOrderedQuantityRequestDTO();
            request.setOrderedQuota(20);

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));
            when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId())).thenReturn(10);
            when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(plan));
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            OrderedQuantityResponseDTO result = orderedQuantityRestService.updateOrderedQuantity(oq.getId(), request);

            assertNotNull(result);
            assertEquals(20, result.getOrderedQuota());
        }

        @Test
        @DisplayName("Should update plan status to Fulfilled when total equals package quota")
        void updateOrderedQuantity_PlanBecomesFulfilled() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 50);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 10);

            UpdateOrderedQuantityRequestDTO request = new UpdateOrderedQuantityRequestDTO();
            request.setOrderedQuota(50); // Exactly package quota

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));
            when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId()))
                    .thenReturn(10)  // First call: current total
                    .thenReturn(50); // After update
            when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(plan));
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            OrderedQuantityResponseDTO result = orderedQuantityRestService.updateOrderedQuantity(oq.getId(), request);

            assertNotNull(result);
            verify(planDb).save(argThat(savedPlan -> "Fulfilled".equals(savedPlan.getStatus())));
        }

        @Test
        @DisplayName("Should update plan status to Unfulfilled when total is less than package quota")
        void updateOrderedQuantity_PlanBecomesUnfulfilled() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 50);
            Plan plan = createTestPlan(pkg, "Fulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 50);

            UpdateOrderedQuantityRequestDTO request = new UpdateOrderedQuantityRequestDTO();
            request.setOrderedQuota(30); // Less than package quota

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));
            when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId()))
                    .thenReturn(50)  // First call: current total
                    .thenReturn(30); // After update
            when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(plan));
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            OrderedQuantityResponseDTO result = orderedQuantityRestService.updateOrderedQuantity(oq.getId(), request);

            assertNotNull(result);
            verify(planDb).save(argThat(savedPlan -> "Unfulfilled".equals(savedPlan.getStatus())));
        }

        @Test
        @DisplayName("Should correctly update plan price")
        void updateOrderedQuantity_UpdatesPlanPrice() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setPrice(500000L); // 10 * 50000
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 10);

            UpdateOrderedQuantityRequestDTO request = new UpdateOrderedQuantityRequestDTO();
            request.setOrderedQuota(20); // New quota

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));
            when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId())).thenReturn(10);
            when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(plan));
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            orderedQuantityRestService.updateOrderedQuantity(oq.getId(), request);

            // Old price: 500000, old qty: 10, new qty: 20
            // New price = 500000 - (50000 * 10) + (50000 * 20) = 500000 - 500000 + 1000000 = 1000000
            verify(planDb).save(argThat(savedPlan -> savedPlan.getPrice() == 1000000L));
        }
    }

    // ==================== DELETE ORDERED QUANTITY TESTS ====================
    @Nested
    @DisplayName("deleteOrderedQuantity Tests")
    class DeleteOrderedQuantityTests {

        @Test
        @DisplayName("Should delete ordered quantity successfully")
        void deleteOrderedQuantity_Success() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Fulfilled");
            plan.setPrice(500000L);
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 10);

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));
            when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(inv -> inv.getArgument(0));
            when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId())).thenReturn(0);
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(plan));
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            assertDoesNotThrow(() -> orderedQuantityRestService.deleteOrderedQuantity(oq.getId()));

            verify(orderedQuantityDb).save(argThat(savedOq -> savedOq.getDeleted()));
        }

        @Test
        @DisplayName("Should throw exception when ordered quantity not found")
        void deleteOrderedQuantity_NotFound_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            UUID oqId = UUID.randomUUID();

            when(orderedQuantityDb.findByIdNotDeleted(oqId)).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.deleteOrderedQuantity(oqId));
            assertTrue(ex.getMessage().contains("Ordered quantity not found"));
        }

        @Test
        @DisplayName("Should throw exception when Customer deletes other's package")
        void deleteOrderedQuantity_CustomerAccessOthersPackage_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", "other-user-id", "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 10);

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.deleteOrderedQuantity(oq.getId()));
            assertTrue(ex.getMessage().contains("not authorized"));
        }

        @Test
        @DisplayName("Should throw exception when package status is not Pending")
        void deleteOrderedQuantity_PackageNotPending_ThrowsException() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Processed", 100);
            Plan plan = createTestPlan(pkg, "Fulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 10);

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderedQuantityRestService.deleteOrderedQuantity(oq.getId()));
            assertTrue(ex.getMessage().contains("Pending"));
        }

        @Test
        @DisplayName("Should allow Vendor to delete any ordered quantity")
        void deleteOrderedQuantity_AsVendor_Success() {
            mockSecurityContext(vendorUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Fulfilled");
            plan.setPrice(500000L);
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 10);

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));
            when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(inv -> inv.getArgument(0));
            when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId())).thenReturn(0);
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(plan));
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            assertDoesNotThrow(() -> orderedQuantityRestService.deleteOrderedQuantity(oq.getId()));

            verify(orderedQuantityDb).save(argThat(savedOq -> savedOq.getDeleted()));
        }

        @Test
        @DisplayName("Should allow Superadmin to delete any ordered quantity")
        void deleteOrderedQuantity_AsSuperadmin_Success() {
            mockSecurityContext(superadminUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Fulfilled");
            plan.setPrice(500000L);
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 10);

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));
            when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(inv -> inv.getArgument(0));
            when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId())).thenReturn(0);
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(plan));
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            assertDoesNotThrow(() -> orderedQuantityRestService.deleteOrderedQuantity(oq.getId()));

            verify(orderedQuantityDb).save(argThat(savedOq -> savedOq.getDeleted()));
        }

        @Test
        @DisplayName("Should update plan status to Unfulfilled after delete")
        void deleteOrderedQuantity_PlanBecomesUnfulfilled() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 50);
            Plan plan = createTestPlan(pkg, "Fulfilled");
            plan.setPrice(2500000L); // 50 * 50000
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 50);

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));
            when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(inv -> inv.getArgument(0));
            when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId())).thenReturn(0); // After delete
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(plan));
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            orderedQuantityRestService.deleteOrderedQuantity(oq.getId());

            verify(planDb).save(argThat(savedPlan -> "Unfulfilled".equals(savedPlan.getStatus())));
        }

        @Test
        @DisplayName("Should correctly update plan price after delete")
        void deleteOrderedQuantity_UpdatesPlanPrice() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setPrice(1000000L); // Initial price
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 10);
            // oq price = 50000 * 10 = 500000

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));
            when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(inv -> inv.getArgument(0));
            when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId())).thenReturn(0);
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(plan));
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            orderedQuantityRestService.deleteOrderedQuantity(oq.getId());

            // New price = 1000000 - (50000 * 10) = 500000
            verify(planDb).save(argThat(savedPlan -> savedPlan.getPrice() == 500000L));
        }

        @Test
        @DisplayName("Should correctly update package price after delete")
        void deleteOrderedQuantity_UpdatesPackagePrice() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            pkg.setPrice(1000000L);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            plan.setPrice(500000L);
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 10);

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));
            when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(inv -> inv.getArgument(0));
            when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId())).thenReturn(0);
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> {
                Plan p = inv.getArgument(0);
                p.setPrice(0L); // After subtracting oq price
                return p;
            });
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(plan));
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            orderedQuantityRestService.deleteOrderedQuantity(oq.getId());

            verify(packageDb).save(any(Package.class));
        }
    }

    // ==================== ADDITIONAL EDGE CASES ====================
    @Nested
    @DisplayName("Additional Edge Cases")
    class AdditionalEdgeCases {

        @Test
        @DisplayName("Should handle zero ordered quota in add")
        void addOrderedQuantityToPlan_ZeroOrderedQuota_Success() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");

            CreateOrderedQuantityRequestDTO request = new CreateOrderedQuantityRequestDTO();
            request.setPlanId(plan.getId());
            request.setActivityId("ACT-001");
            request.setOrderedQuota(0); // Zero is valid

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId())).thenReturn(0);
            when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(inv -> {
                OrderedQuantity oq = inv.getArgument(0);
                oq.setId(UUID.randomUUID());
                return oq;
            });
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(plan));
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            OrderedQuantityResponseDTO result = orderedQuantityRestService.addOrderedQuantityToPlan(request);

            assertNotNull(result);
            assertEquals(0, result.getOrderedQuota());
            assertEquals(0L, result.getTotal());
        }

        @Test
        @DisplayName("Should handle zero ordered quota in update")
        void updateOrderedQuantity_ZeroOrderedQuota_Success() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Fulfilled");
            plan.setPrice(500000L);
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 10);

            UpdateOrderedQuantityRequestDTO request = new UpdateOrderedQuantityRequestDTO();
            request.setOrderedQuota(0); // Zero is valid

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));
            when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId()))
                    .thenReturn(10)
                    .thenReturn(0);
            when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(plan));
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            OrderedQuantityResponseDTO result = orderedQuantityRestService.updateOrderedQuantity(oq.getId(), request);

            assertNotNull(result);
            assertEquals(0, result.getOrderedQuota());
            assertEquals(0L, result.getTotal());
        }

        @Test
        @DisplayName("Should handle activity with null isDeleted")
        void addOrderedQuantityToPlan_ActivityNullIsDeleted_Success() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            activity.setIsDeleted(null); // Null instead of false

            CreateOrderedQuantityRequestDTO request = new CreateOrderedQuantityRequestDTO();
            request.setPlanId(plan.getId());
            request.setActivityId("ACT-001");
            request.setOrderedQuota(10);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan.getId())).thenReturn(0);
            when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(inv -> {
                OrderedQuantity oq = inv.getArgument(0);
                oq.setId(UUID.randomUUID());
                return oq;
            });
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(List.of(plan));
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            OrderedQuantityResponseDTO result = orderedQuantityRestService.addOrderedQuantityToPlan(request);

            assertNotNull(result);
        }

        @Test
        @DisplayName("Should handle multiple plans when updating package price")
        void deleteOrderedQuantity_MultiplePlans_UpdatesPackagePrice() {
            mockSecurityContext(customerUserDetails);
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            pkg.setPrice(2000000L);
            
            Plan plan1 = createTestPlan(pkg, "Unfulfilled");
            plan1.setPrice(1000000L);
            
            Plan plan2 = createTestPlan(pkg, "Unfulfilled");
            plan2.setPrice(1000000L);
            
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            OrderedQuantity oq = createTestOrderedQuantity(plan1, activity, 10);

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));
            when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(inv -> inv.getArgument(0));
            when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(plan1.getId())).thenReturn(0);
            when(planDb.save(any(Plan.class))).thenAnswer(inv -> {
                Plan p = inv.getArgument(0);
                p.setPrice(500000L); // After delete
                return p;
            });
            when(planDb.findByPackageIdNotDeleted("PKG-001")).thenReturn(Arrays.asList(plan1, plan2));
            when(packageDb.save(any(Package.class))).thenAnswer(inv -> inv.getArgument(0));

            orderedQuantityRestService.deleteOrderedQuantity(oq.getId());

            // Package price should be sum of all active plans
            verify(packageDb).save(argThat(savedPkg -> savedPkg.getPrice() == 1500000L)); // 500000 + 1000000
        }



        @Test
        @DisplayName("Should correctly calculate total in response")
        void getOrderedQuantityById_CalculatesTotal() {
            Package pkg = createTestPackage("PKG-001", testCustomerId.toString(), "Pending", 100);
            Plan plan = createTestPlan(pkg, "Unfulfilled");
            Activity activity = createTestActivity("Tour", "Jakarta", "Bandung");
            activity.setPrice(75000L);
            OrderedQuantity oq = createTestOrderedQuantity(plan, activity, 15);
            oq.setPrice(75000L);

            when(orderedQuantityDb.findByIdNotDeleted(oq.getId())).thenReturn(Optional.of(oq));

            OrderedQuantityResponseDTO result = orderedQuantityRestService.getOrderedQuantityById(oq.getId());

            assertNotNull(result);
            assertEquals(1125000L, result.getTotal()); // 75000 * 15
        }
    }
}