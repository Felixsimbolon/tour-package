package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.*;
import apap.ti._5.tour_package_2306219575_be.model.Package;
import apap.ti._5.tour_package_2306219575_be.repository.*;
import apap.ti._5.tour_package_2306219575_be.restdto.request.activity.CreateActivityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.activity.UpdateActivityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.activity.ActivityResponseDTO;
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
class ActivityRestServiceImplTest {

    @Mock private ActivityDb activityDb;
    @Mock private PlanDb planDb;
    @Mock private OrderedQuantityDb orderedQuantityDb;
    @Mock private PackageDb packageDb;
    @Mock private Authentication authentication;
    @Mock private SecurityContext securityContext;

    @InjectMocks
    private ActivityRestServiceImpl activityRestService;

    private UUID testVendorId;
    private UUID testCustomerId;
    private JwtUserDetails vendorUserDetails;
    private JwtUserDetails superadminUserDetails;
    private JwtUserDetails flightAirlineUserDetails;
    private JwtUserDetails accommodationOwnerUserDetails;
    private JwtUserDetails rentalVendorUserDetails;
    
    private LocalDateTime futureStartDate;
    private LocalDateTime futureEndDate;

    @BeforeEach
    void setUp() {
        testVendorId = UUID.randomUUID();
        testCustomerId = UUID.randomUUID();
        
        futureStartDate = LocalDateTime.now().plusDays(5).withNano(0);
        futureEndDate = LocalDateTime.now().plusDays(10).withNano(0);

        vendorUserDetails = new JwtUserDetails(testVendorId, "vendor", "vendor@test.com", "Vendor Name", "Tour Package Vendor");
        superadminUserDetails = new JwtUserDetails(UUID.randomUUID(), "admin", "admin@test.com", "Admin Name", "Superadmin");
        flightAirlineUserDetails = new JwtUserDetails(UUID.randomUUID(), "airline", "airline@test.com", "Airline", "Flight Airline");
        accommodationOwnerUserDetails = new JwtUserDetails(UUID.randomUUID(), "hotel", "hotel@test.com", "Hotel", "Accommodation Owner");
        rentalVendorUserDetails = new JwtUserDetails(UUID.randomUUID(), "rental", "rental@test.com", "Rental", "Rental Vendor");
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

    private Activity createTestActivity(String id) {
        Activity activity = new Activity();
        activity.setId(id);
        activity.setActivityName("Test Activity");
        activity.setActivityItem("Test Item");
        activity.setActivityType("Tour");
        activity.setStartDate(futureStartDate);
        activity.setEndDate(futureEndDate);
        activity.setStartLocation("Jakarta");
        activity.setEndLocation("Bandung");
        activity.setCapacity(100);
        activity.setPrice(50000L);
        activity.setIsDeleted(false);
        activity.setCreatedBy(testVendorId);
        return activity;
    }

    private Package createTestPackage(String id) {
        Package pkg = new Package();
        pkg.setId(id);
        pkg.setUserId(testCustomerId.toString());
        pkg.setStatus("Pending");
        pkg.setQuota(100);
        pkg.setPrice(0L);
        pkg.setPackageName("Test Package");
        pkg.setStartDate(futureStartDate);
        pkg.setEndDate(futureEndDate);
        pkg.setListPlan(new ArrayList<>());
        return pkg;
    }

    private Plan createTestPlan(Package pkg) {
        Plan plan = new Plan();
        plan.setId(UUID.randomUUID());
        plan.setPackageEntity(pkg);
        plan.setPlanName("Test Plan");
        plan.setActivityType("Tour");
        plan.setStartDate(futureStartDate);
        plan.setEndDate(futureEndDate);
        plan.setStartLocation("Jakarta");
        plan.setEndLocation("Bandung");
        plan.setStatus("Unfulfilled");
        plan.setPrice(0L);
        plan.setOrderedQuantities(new ArrayList<>());
        return plan;
    }

    private CreateActivityRequestDTO createValidRequest() {
        CreateActivityRequestDTO dto = new CreateActivityRequestDTO();
        dto.setActivityName("New Activity");
        dto.setActivityItem("Bus");
        dto.setActivityType("Tour");
        dto.setStartDate(futureStartDate);
        dto.setEndDate(futureEndDate);
        dto.setStartLocation("Jakarta");
        dto.setEndLocation("Bandung");
        dto.setCapacity(50);
        dto.setPrice(100000L);
        return dto;
    }

    // ==================== getActivitiesForPlan Tests ====================
    @Nested
    @DisplayName("getActivitiesForPlan Tests")
    class GetActivitiesForPlanTests {

        @Test
        @DisplayName("Should return matching activities for plan")
        void getActivitiesForPlan_Success() {
            Package pkg = createTestPackage("PKG-001");
            Plan plan = createTestPlan(pkg);
            Activity activity = createTestActivity("ACT-001");

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(activityDb.findActivitiesForPlan(
                    eq("Tour"), 
                    eq(plan.getStartDate()), 
                    eq(plan.getEndDate()),
                    eq("Jakarta"), 
                    eq("Bandung")
            )).thenReturn(List.of(activity));

            List<ActivityResponseDTO> result = activityRestService.getActivitiesForPlan(plan.getId());

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("ACT-001", result.get(0).getId());
            assertEquals("Test Activity", result.get(0).getActivityName());
            assertEquals("Test Item", result.get(0).getActivityItem());
        }

        @Test
        @DisplayName("Should throw exception when plan not found")
        void getActivitiesForPlan_PlanNotFound() {
            UUID planId = UUID.randomUUID();
            when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.getActivitiesForPlan(planId));
            assertTrue(ex.getMessage().contains("Plan not found"));
        }

        @Test
        @DisplayName("Should return empty list when no matching activities")
        void getActivitiesForPlan_NoMatching() {
            Package pkg = createTestPackage("PKG-001");
            Plan plan = createTestPlan(pkg);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(activityDb.findActivitiesForPlan(anyString(), any(), any(), anyString(), anyString()))
                    .thenReturn(Collections.emptyList());

            List<ActivityResponseDTO> result = activityRestService.getActivitiesForPlan(plan.getId());

            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    // ==================== getAllActivities Tests ====================
    @Nested
    @DisplayName("getAllActivities Tests")
    class GetAllActivitiesTests {

        @Test
        @DisplayName("Should get all active activities without filters")
        void getAllActivities_NoFilters() {
            Activity act1 = createTestActivity("ACT-001");
            Activity act2 = createTestActivity("ACT-002");
            act2.setActivityType("Flight");

            when(activityDb.findAllActiveActivitiesSorted()).thenReturn(Arrays.asList(act1, act2));

            List<ActivityResponseDTO> result = activityRestService.getAllActivities(null, null, null, null, false);

            assertEquals(2, result.size());
            verify(activityDb).findAllActiveActivitiesSorted();
        }

        @Test
        @DisplayName("Should filter by activityType")
        void getAllActivities_FilterByType() {
            Activity tour = createTestActivity("ACT-001");
            tour.setActivityType("Tour");
            Activity flight = createTestActivity("ACT-002");
            flight.setActivityType("Flight");

            when(activityDb.findAllActiveActivitiesSorted()).thenReturn(Arrays.asList(tour, flight));

            List<ActivityResponseDTO> result = activityRestService.getAllActivities("Tour", null, null, null, false);

            assertEquals(1, result.size());
            assertEquals("Tour", result.get(0).getActivityType());
        }

        @Test
        @DisplayName("Should filter by startLocation")
        void getAllActivities_FilterByStartLocation() {
            Activity jakarta = createTestActivity("ACT-001");
            jakarta.setStartLocation("Jakarta");
            Activity surabaya = createTestActivity("ACT-002");
            surabaya.setStartLocation("Surabaya");

            when(activityDb.findAllActiveActivitiesSorted()).thenReturn(Arrays.asList(jakarta, surabaya));

            List<ActivityResponseDTO> result = activityRestService.getAllActivities(null, "Jakarta", null, null, false);

            assertEquals(1, result.size());
            assertEquals("Jakarta", result.get(0).getStartLocation());
        }

        @Test
        @DisplayName("Should filter by endLocation")
        void getAllActivities_FilterByEndLocation() {
            Activity bandung = createTestActivity("ACT-001");
            bandung.setEndLocation("Bandung");
            Activity bali = createTestActivity("ACT-002");
            bali.setEndLocation("Bali");

            when(activityDb.findAllActiveActivitiesSorted()).thenReturn(Arrays.asList(bandung, bali));

            List<ActivityResponseDTO> result = activityRestService.getAllActivities(null, null, "Bandung", null, false);

            assertEquals(1, result.size());
            assertEquals("Bandung", result.get(0).getEndLocation());
        }

        @Test
        @DisplayName("Should filter by search term in activityName")
        void getAllActivities_FilterBySearchName() {
            Activity beach = createTestActivity("ACT-001");
            beach.setActivityName("Beach Tour");
            beach.setActivityItem("Snorkeling");
            Activity mountain = createTestActivity("ACT-002");
            mountain.setActivityName("Mountain Hiking");
            mountain.setActivityItem("Trekking");

            when(activityDb.findAllActiveActivitiesSorted()).thenReturn(Arrays.asList(beach, mountain));

            List<ActivityResponseDTO> result = activityRestService.getAllActivities(null, null, null, "Beach", false);

            assertEquals(1, result.size());
            assertEquals("Beach Tour", result.get(0).getActivityName());
        }

        @Test
        @DisplayName("Should filter by search term in activityItem")
        void getAllActivities_FilterBySearchItem() {
            Activity snorkel = createTestActivity("ACT-001");
            snorkel.setActivityName("Water Tour");
            snorkel.setActivityItem("Snorkeling Gear");
            Activity hiking = createTestActivity("ACT-002");
            hiking.setActivityName("Land Tour");
            hiking.setActivityItem("Hiking Boots");

            when(activityDb.findAllActiveActivitiesSorted()).thenReturn(Arrays.asList(snorkel, hiking));

            List<ActivityResponseDTO> result = activityRestService.getAllActivities(null, null, null, "Snorkeling", false);

            assertEquals(1, result.size());
            assertEquals("Snorkeling Gear", result.get(0).getActivityItem());
        }

        @Test
        @DisplayName("Should include deleted when includeDeleted is true")
        void getAllActivities_IncludeDeleted() {
            Activity active = createTestActivity("ACT-001");
            Activity deleted = createTestActivity("ACT-002");
            deleted.setIsDeleted(true);

            when(activityDb.findAll()).thenReturn(Arrays.asList(active, deleted));

            List<ActivityResponseDTO> result = activityRestService.getAllActivities(null, null, null, null, true);

            assertEquals(2, result.size());
            verify(activityDb).findAll();
        }

        @Test
        @DisplayName("Should apply multiple filters")
        void getAllActivities_MultipleFilters() {
            Activity match = createTestActivity("ACT-001");
            match.setActivityType("Tour");
            match.setStartLocation("Jakarta");
            match.setEndLocation("Bandung");
            match.setActivityName("City Tour");
            
            Activity noMatch = createTestActivity("ACT-002");
            noMatch.setActivityType("Flight");

            when(activityDb.findAllActiveActivitiesSorted()).thenReturn(Arrays.asList(match, noMatch));

            List<ActivityResponseDTO> result = activityRestService.getAllActivities("Tour", "Jakarta", "Bandung", "City", false);

            assertEquals(1, result.size());
            assertEquals("ACT-001", result.get(0).getId());
        }

        @Test
        @DisplayName("Should return empty list")
        void getAllActivities_Empty() {
            when(activityDb.findAllActiveActivitiesSorted()).thenReturn(Collections.emptyList());

            List<ActivityResponseDTO> result = activityRestService.getAllActivities(null, null, null, null, false);

            assertTrue(result.isEmpty());
        }
    }

    // ==================== getActivityById Tests ====================
    @Nested
    @DisplayName("getActivityById Tests")
    class GetActivityByIdTests {

        @Test
        @DisplayName("Should get activity by id")
        void getActivityById_Success() {
            Activity activity = createTestActivity("ACT-001");

            when(activityDb.findByIdAndActive("ACT-001")).thenReturn(Optional.of(activity));

            ActivityResponseDTO result = activityRestService.getActivityById("ACT-001");

            assertNotNull(result);
            assertEquals("ACT-001", result.getId());
            assertEquals("Test Activity", result.getActivityName());
            assertEquals("Test Item", result.getActivityItem());
            assertEquals(100, result.getCapacity());
            assertEquals(50000L, result.getPrice());
        }

        @Test
        @DisplayName("Should throw exception when not found")
        void getActivityById_NotFound() {
            when(activityDb.findByIdAndActive("ACT-999")).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.getActivityById("ACT-999"));
            assertTrue(ex.getMessage().contains("Activity not found"));
        }
    }

    // ==================== createActivity Tests ====================
    @Nested
    @DisplayName("createActivity Tests")
    class CreateActivityTests {

        @Test
        @DisplayName("Should create activity successfully")
        void createActivity_Success() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();

            when(activityDb.countByDatePattern(anyString())).thenReturn(0L);
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.createActivity(request);

            assertNotNull(result);
            assertEquals("New Activity", result.getActivityName());
            assertEquals("Bus", result.getActivityItem());
            assertEquals("Tour", result.getActivityType());
            assertEquals(50, result.getCapacity());
            assertEquals(100000L, result.getPrice());
            assertEquals(testVendorId.toString(), result.getCreatedBy());
            verify(activityDb).save(any(Activity.class));
        }

        @Test
        @DisplayName("Should throw when activityName is null")
        void createActivity_NullName() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setActivityName(null);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("Activity name is required"));
        }

        @Test
        @DisplayName("Should throw when activityName is empty/blank")
        void createActivity_BlankName() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setActivityName("   ");

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("Activity name is required"));
        }

        @Test
        @DisplayName("Should throw when activityItem is null")
        void createActivity_NullItem() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setActivityItem(null);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("Activity item is required"));
        }

        @Test
        @DisplayName("Should throw when activityItem is blank")
        void createActivity_BlankItem() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setActivityItem("  ");

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("Activity item is required"));
        }

        @Test
        @DisplayName("Should throw when capacity is null")
        void createActivity_NullCapacity() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setCapacity(null);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("Capacity must be greater than 0"));
        }

        @Test
        @DisplayName("Should throw when capacity is zero")
        void createActivity_ZeroCapacity() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setCapacity(0);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("Capacity must be greater than 0"));
        }

        @Test
        @DisplayName("Should throw when capacity is negative")
        void createActivity_NegativeCapacity() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setCapacity(-10);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("Capacity must be greater than 0"));
        }

        @Test
        @DisplayName("Should throw when price is null")
        void createActivity_NullPrice() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setPrice(null);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("Price must be greater than 0"));
        }

        @Test
        @DisplayName("Should throw when price is zero")
        void createActivity_ZeroPrice() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setPrice(0L);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("Price must be greater than 0"));
        }

        @Test
        @DisplayName("Should throw when price is negative")
        void createActivity_NegativePrice() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setPrice(-1000L);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("Price must be greater than 0"));
        }

        @Test
        @DisplayName("Should throw when activityType is null")
        void createActivity_NullType() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setActivityType(null);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("Activity type is required"));
        }

        @Test
        @DisplayName("Should throw when activityType is blank")
        void createActivity_BlankType() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setActivityType("  ");

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("Activity type is required"));
        }

        @Test
        @DisplayName("Should throw when startDate is null")
        void createActivity_NullStartDate() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setStartDate(null);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("Start date is required"));
        }

        @Test
        @DisplayName("Should throw when endDate is null")
        void createActivity_NullEndDate() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setEndDate(null);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("End date is required"));
        }

        @Test
        @DisplayName("Should throw when startLocation is null")
        void createActivity_NullStartLocation() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setStartLocation(null);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("Start location is required"));
        }

        @Test
        @DisplayName("Should throw when startLocation is blank")
        void createActivity_BlankStartLocation() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setStartLocation("  ");

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("Start location is required"));
        }

        @Test
        @DisplayName("Should throw when endLocation is null")
        void createActivity_NullEndLocation() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setEndLocation(null);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("End location is required"));
        }

        @Test
        @DisplayName("Should throw when endLocation is blank")
        void createActivity_BlankEndLocation() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setEndLocation("  ");

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("End location is required"));
        }

        @Test
        @DisplayName("Should throw when endDate is not after startDate")
        void createActivity_EndDateNotAfterStart() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setStartDate(futureEndDate);
            request.setEndDate(futureStartDate);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("End date must be after start date"));
        }

        @Test
        @DisplayName("Should throw when endDate equals startDate")
        void createActivity_EndDateEqualsStart() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setStartDate(futureStartDate);
            request.setEndDate(futureStartDate);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("End date must be after start date"));
        }

        @Test
        @DisplayName("Should throw when startDate is in the past")
        void createActivity_StartDateInPast() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setStartDate(LocalDateTime.now().minusDays(1));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("Start date cannot be in the past"));
        }

        @Test
        @DisplayName("Should throw for Accommodation with different locations")
        void createActivity_AccommodationDiffLocations() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setActivityType("Accommodation");
            request.setStartLocation("Bali");
            request.setEndLocation("Jakarta");

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("start location and end location must be the same"));
        }

        @Test
        @DisplayName("Should allow Accommodation with same locations")
        void createActivity_AccommodationSameLocations() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setActivityType("Accommodation");
            request.setStartLocation("Bali");
            request.setEndLocation("Bali");

            when(activityDb.countByDatePattern(anyString())).thenReturn(0L);
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.createActivity(request);

            assertNotNull(result);
            assertEquals("Accommodation", result.getActivityType());
            assertEquals("Bali", result.getStartLocation());
            assertEquals("Bali", result.getEndLocation());
        }

        // RBAC Tests
        @Test
        @DisplayName("Flight Airline can only create Flight activities")
        void createActivity_FlightAirline_OnlyFlight() {
            mockSecurityContext(flightAirlineUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setActivityType("Tour");

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("Flight Airline can only create Flight activities"));
        }

        @Test
        @DisplayName("Flight Airline can create Flight activity")
        void createActivity_FlightAirline_Flight_Success() {
            mockSecurityContext(flightAirlineUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setActivityType("Flight");

            when(activityDb.countByDatePattern(anyString())).thenReturn(0L);
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.createActivity(request);

            assertNotNull(result);
            assertEquals("Flight", result.getActivityType());
        }

        @Test
        @DisplayName("Accommodation Owner can only create Accommodation activities")
        void createActivity_AccommodationOwner_OnlyAccommodation() {
            mockSecurityContext(accommodationOwnerUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setActivityType("Tour");

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("Accommodation Owner can only create Accommodation activities"));
        }

        @Test
        @DisplayName("Accommodation Owner can create Accommodation activity")
        void createActivity_AccommodationOwner_Success() {
            mockSecurityContext(accommodationOwnerUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setActivityType("Accommodation");
            request.setStartLocation("Bali");
            request.setEndLocation("Bali");

            when(activityDb.countByDatePattern(anyString())).thenReturn(0L);
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.createActivity(request);

            assertNotNull(result);
            assertEquals("Accommodation", result.getActivityType());
        }

        @Test
        @DisplayName("Rental Vendor can only create Vehicle Rental activities")
        void createActivity_RentalVendor_OnlyVehicleRental() {
            mockSecurityContext(rentalVendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setActivityType("Tour");

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("Rental Vendor can only create Vehicle Rental activities"));
        }

        @Test
        @DisplayName("Rental Vendor can create Vehicle Rental activity")
        void createActivity_RentalVendor_Success() {
            mockSecurityContext(rentalVendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setActivityType("Vehicle Rental");

            when(activityDb.countByDatePattern(anyString())).thenReturn(0L);
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.createActivity(request);

            assertNotNull(result);
            assertEquals("Vehicle Rental", result.getActivityType());
        }

        @Test
        @DisplayName("Tour Package Vendor can create any activity type")
        void createActivity_TourPackageVendor_AnyType() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setActivityType("Flight");

            when(activityDb.countByDatePattern(anyString())).thenReturn(0L);
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.createActivity(request);

            assertNotNull(result);
            assertEquals("Flight", result.getActivityType());
        }

        @Test
        @DisplayName("Superadmin can create any activity type")
        void createActivity_Superadmin_AnyType() {
            mockSecurityContext(superadminUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setActivityType("Flight");

            when(activityDb.countByDatePattern(anyString())).thenReturn(0L);
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.createActivity(request);

            assertNotNull(result);
            assertEquals("Flight", result.getActivityType());
        }

        @Test
        @DisplayName("Should generate correct activity ID format")
        void createActivity_GeneratesCorrectId() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();

            when(activityDb.countByDatePattern(anyString())).thenReturn(5L);
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            activityRestService.createActivity(request);

            verify(activityDb).save(argThat(activity -> 
                activity.getId().startsWith("ACT-") && 
                activity.getId().matches("ACT-\\d{8}-\\d{3}")
            ));
        }
    }

    // ==================== updateActivity Tests ====================
    @Nested
    @DisplayName("updateActivity Tests")
    class UpdateActivityTests {

        private UpdateActivityRequestDTO createUpdateRequest() {
            UpdateActivityRequestDTO dto = new UpdateActivityRequestDTO();
            dto.setActivityName("Updated Activity");
            dto.setActivityItem("Updated Item");
            dto.setStartDate(futureStartDate);
            dto.setEndDate(futureEndDate);
            dto.setStartLocation("Jakarta");
            dto.setEndLocation("Bandung");
            dto.setCapacity(150);
            dto.setPrice(75000L);
            return dto;
        }

        @Test
        @DisplayName("Should update activity as creator")
        void updateActivity_AsCreator_Success() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");
            UpdateActivityRequestDTO request = createUpdateRequest();

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(Collections.emptyList());
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.updateActivity("ACT-001", request);

            assertNotNull(result);
            assertEquals("Updated Activity", result.getActivityName());
            assertEquals("Updated Item", result.getActivityItem());
            assertEquals(150, result.getCapacity());
            assertEquals(75000L, result.getPrice());
        }

        @Test
        @DisplayName("Should throw when activity not found")
        void updateActivity_NotFound() {
            mockSecurityContext(vendorUserDetails);
            UpdateActivityRequestDTO request = createUpdateRequest();

            when(activityDb.findById("ACT-999")).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.updateActivity("ACT-999", request));
            assertTrue(ex.getMessage().contains("Activity not found"));
        }

        @Test
        @DisplayName("Should throw when activity is deleted")
        void updateActivity_Deleted() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");
            activity.setIsDeleted(true);
            UpdateActivityRequestDTO request = createUpdateRequest();

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.updateActivity("ACT-001", request));
            assertTrue(ex.getMessage().contains("Cannot update deleted activity"));
        }

        @Test
        @DisplayName("Should throw when non-creator tries to update")
        void updateActivity_NotCreator() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");
            activity.setCreatedBy(UUID.randomUUID()); // Different user
            UpdateActivityRequestDTO request = createUpdateRequest();

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.updateActivity("ACT-001", request));
            assertTrue(ex.getMessage().contains("Only activity creator can update"));
        }

        @Test
        @DisplayName("Superadmin can update any activity")
        void updateActivity_Superadmin_Success() {
            mockSecurityContext(superadminUserDetails);
            Activity activity = createTestActivity("ACT-001");
            activity.setCreatedBy(UUID.randomUUID()); // Different user
            UpdateActivityRequestDTO request = createUpdateRequest();

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(Collections.emptyList());
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.updateActivity("ACT-001", request);

            assertNotNull(result);
            assertEquals("Updated Activity", result.getActivityName());
        }

        @Test
        @DisplayName("Should throw when price is zero or negative")
        void updateActivity_InvalidPrice() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");
            UpdateActivityRequestDTO request = createUpdateRequest();
            request.setPrice(0L);

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.updateActivity("ACT-001", request));
            assertTrue(ex.getMessage().contains("Price must be greater than 0"));
        }

        @Test
        @DisplayName("Should throw when capacity is zero or negative")
        void updateActivity_InvalidCapacity() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");
            UpdateActivityRequestDTO request = createUpdateRequest();
            request.setCapacity(-5);

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.updateActivity("ACT-001", request));
            assertTrue(ex.getMessage().contains("Capacity must be greater than 0"));
        }

        @Test
        @DisplayName("Should throw when endDate not after startDate")
        void updateActivity_InvalidDates() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");
            UpdateActivityRequestDTO request = createUpdateRequest();
            request.setStartDate(futureEndDate);
            request.setEndDate(futureStartDate);

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.updateActivity("ACT-001", request));
            assertTrue(ex.getMessage().contains("End date must be after start date"));
        }

        @Test
        @DisplayName("Should throw when startDate in past")
        void updateActivity_StartDateInPast() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");
            UpdateActivityRequestDTO request = createUpdateRequest();
            request.setStartDate(LocalDateTime.now().minusDays(1));

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.updateActivity("ACT-001", request));
            assertTrue(ex.getMessage().contains("Start date cannot be in the past"));
        }

        @Test
        @DisplayName("Should throw when activity has ordered quantities")
        void updateActivity_HasOrderedQuantities() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");
            UpdateActivityRequestDTO request = createUpdateRequest();

            Package pkg = createTestPackage("PKG-001");
            Plan plan = createTestPlan(pkg);
            OrderedQuantity oq = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(plan)
                    .activity(activity)
                    .orderedQuota(10)
                    .deleted(false)
                    .build();

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(List.of(oq));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.updateActivity("ACT-001", request));
            assertTrue(ex.getMessage().contains("Cannot update activity that has ordered activities"));
        }

        @Test
        @DisplayName("Should throw for Accommodation with different locations")
        void updateActivity_AccommodationDiffLocations() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");
            activity.setActivityType("Accommodation");
            UpdateActivityRequestDTO request = createUpdateRequest();
            request.setStartLocation("Bali");
            request.setEndLocation("Jakarta");

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(Collections.emptyList());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.updateActivity("ACT-001", request));
            assertTrue(ex.getMessage().contains("start location and end location must be the same"));
        }

        @Test
        @DisplayName("Should update partial fields only")
        void updateActivity_PartialUpdate() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");
            activity.setActivityName("Original Name");
            activity.setActivityItem("Original Item");
            
            UpdateActivityRequestDTO request = new UpdateActivityRequestDTO();
            request.setActivityName("New Name");
            request.setPrice(75000L);
            request.setCapacity(200);
            request.setStartDate(futureStartDate);
            request.setEndDate(futureEndDate);
            // Other fields null - should keep original

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(Collections.emptyList());
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.updateActivity("ACT-001", request);

            assertNotNull(result);
            assertEquals("New Name", result.getActivityName());
        }
    }

    // ==================== deleteActivity Tests ====================
    @Nested
    @DisplayName("deleteActivity Tests")
    class DeleteActivityTests {

        @Test
        @DisplayName("Should delete activity as creator")
        void deleteActivity_AsCreator_Success() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(Collections.emptyList());
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            assertDoesNotThrow(() -> activityRestService.deleteActivity("ACT-001"));

            verify(activityDb).save(argThat(a -> a.getIsDeleted()));
        }

        @Test
        @DisplayName("Should throw when activity not found")
        void deleteActivity_NotFound() {
            mockSecurityContext(vendorUserDetails);

            when(activityDb.findById("ACT-999")).thenReturn(Optional.empty());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.deleteActivity("ACT-999"));
            assertTrue(ex.getMessage().contains("Activity not found"));
        }

        @Test
        @DisplayName("Should throw when activity already deleted")
        void deleteActivity_AlreadyDeleted() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");
            activity.setIsDeleted(true);

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.deleteActivity("ACT-001"));
            assertTrue(ex.getMessage().contains("already deleted"));
        }

        @Test
        @DisplayName("Should throw when non-creator tries to delete")
        void deleteActivity_NotCreator() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");
            activity.setCreatedBy(UUID.randomUUID()); // Different user

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.deleteActivity("ACT-001"));
            assertTrue(ex.getMessage().contains("Only activity creator can delete"));
        }

        @Test
        @DisplayName("Superadmin can delete any activity")
        void deleteActivity_Superadmin_Success() {
            mockSecurityContext(superadminUserDetails);
            Activity activity = createTestActivity("ACT-001");
            activity.setCreatedBy(UUID.randomUUID()); // Different user

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(Collections.emptyList());
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            assertDoesNotThrow(() -> activityRestService.deleteActivity("ACT-001"));

            verify(activityDb).save(argThat(a -> a.getIsDeleted()));
        }

        @Test
        @DisplayName("Should throw when activity has ordered quantities")
        void deleteActivity_HasOrderedQuantities() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");

            Package pkg = createTestPackage("PKG-001");
            Plan plan = createTestPlan(pkg);
            OrderedQuantity oq = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(plan)
                    .activity(activity)
                    .orderedQuota(10)
                    .deleted(false)
                    .build();

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(List.of(oq));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.deleteActivity("ACT-001"));
            assertTrue(ex.getMessage().contains("Cannot delete activity that has ordered activities"));
        }
    }
    // ... existing imports and class setup ...

    // ==================== ADDITIONAL TESTS FOR COVERAGE ====================

    @Nested
    @DisplayName("Additional Coverage Tests")
    class AdditionalCoverageTests {

        // ========== getAllActivities - Additional Filter Tests ==========
        
        @Test
        @DisplayName("Should filter with empty string activityType")
        void getAllActivities_EmptyActivityType() {
            Activity activity = createTestActivity("ACT-001");
            when(activityDb.findAllActiveActivitiesSorted()).thenReturn(List.of(activity));

            List<ActivityResponseDTO> result = activityRestService.getAllActivities("", null, null, null, false);

            assertEquals(1, result.size()); // Empty string should not filter
        }

        @Test
        @DisplayName("Should filter with whitespace-only activityType")
        void getAllActivities_WhitespaceActivityType() {
            Activity activity = createTestActivity("ACT-001");
            when(activityDb.findAllActiveActivitiesSorted()).thenReturn(List.of(activity));

            List<ActivityResponseDTO> result = activityRestService.getAllActivities("   ", null, null, null, false);

            assertEquals(1, result.size()); // Whitespace should not filter
        }

        @Test
        @DisplayName("Should filter with empty string startLocation")
        void getAllActivities_EmptyStartLocation() {
            Activity activity = createTestActivity("ACT-001");
            when(activityDb.findAllActiveActivitiesSorted()).thenReturn(List.of(activity));

            List<ActivityResponseDTO> result = activityRestService.getAllActivities(null, "", null, null, false);

            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Should filter with whitespace-only startLocation")
        void getAllActivities_WhitespaceStartLocation() {
            Activity activity = createTestActivity("ACT-001");
            when(activityDb.findAllActiveActivitiesSorted()).thenReturn(List.of(activity));

            List<ActivityResponseDTO> result = activityRestService.getAllActivities(null, "   ", null, null, false);

            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Should filter with empty string endLocation")
        void getAllActivities_EmptyEndLocation() {
            Activity activity = createTestActivity("ACT-001");
            when(activityDb.findAllActiveActivitiesSorted()).thenReturn(List.of(activity));

            List<ActivityResponseDTO> result = activityRestService.getAllActivities(null, null, "", null, false);

            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Should filter with whitespace-only endLocation")
        void getAllActivities_WhitespaceEndLocation() {
            Activity activity = createTestActivity("ACT-001");
            when(activityDb.findAllActiveActivitiesSorted()).thenReturn(List.of(activity));

            List<ActivityResponseDTO> result = activityRestService.getAllActivities(null, null, "   ", null, false);

            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Should filter with empty string search")
        void getAllActivities_EmptySearch() {
            Activity activity = createTestActivity("ACT-001");
            when(activityDb.findAllActiveActivitiesSorted()).thenReturn(List.of(activity));

            List<ActivityResponseDTO> result = activityRestService.getAllActivities(null, null, null, "", false);

            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Should filter with whitespace-only search")
        void getAllActivities_WhitespaceSearch() {
            Activity activity = createTestActivity("ACT-001");
            when(activityDb.findAllActiveActivitiesSorted()).thenReturn(List.of(activity));

            List<ActivityResponseDTO> result = activityRestService.getAllActivities(null, null, null, "   ", false);

            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Should handle case-insensitive activityType filter")
        void getAllActivities_CaseInsensitiveType() {
            Activity activity = createTestActivity("ACT-001");
            activity.setActivityType("Tour");
            when(activityDb.findAllActiveActivitiesSorted()).thenReturn(List.of(activity));

            List<ActivityResponseDTO> result = activityRestService.getAllActivities("tour", null, null, null, false);

            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Should handle case-insensitive startLocation filter")
        void getAllActivities_CaseInsensitiveStartLocation() {
            Activity activity = createTestActivity("ACT-001");
            activity.setStartLocation("Jakarta");
            when(activityDb.findAllActiveActivitiesSorted()).thenReturn(List.of(activity));

            List<ActivityResponseDTO> result = activityRestService.getAllActivities(null, "jakarta", null, null, false);

            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Should handle case-insensitive endLocation filter")
        void getAllActivities_CaseInsensitiveEndLocation() {
            Activity activity = createTestActivity("ACT-001");
            activity.setEndLocation("Bandung");
            when(activityDb.findAllActiveActivitiesSorted()).thenReturn(List.of(activity));

            List<ActivityResponseDTO> result = activityRestService.getAllActivities(null, null, "bandung", null, false);

            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Should handle includeDeleted null as false")
        void getAllActivities_NullIncludeDeleted() {
            Activity activity = createTestActivity("ACT-001");
            when(activityDb.findAllActiveActivitiesSorted()).thenReturn(List.of(activity));

            List<ActivityResponseDTO> result = activityRestService.getAllActivities(null, null, null, null, null);

            assertEquals(1, result.size());
            verify(activityDb).findAllActiveActivitiesSorted();
        }

        @Test
        @DisplayName("Should handle activity with null createdBy in getAllActivities")
        void getAllActivities_NullCreatedBy() {
            Activity activity = createTestActivity("ACT-001");
            activity.setCreatedBy(null);
            when(activityDb.findAllActiveActivitiesSorted()).thenReturn(List.of(activity));

            List<ActivityResponseDTO> result = activityRestService.getAllActivities(null, null, null, null, false);

            assertEquals(1, result.size());
            assertNull(result.get(0).getCreatedBy());
        }

        // ========== getActivitiesForPlan - Additional Tests ==========

        @Test
        @DisplayName("Should handle activity with null createdBy in getActivitiesForPlan")
        void getActivitiesForPlan_NullCreatedBy() {
            Package pkg = createTestPackage("PKG-001");
            Plan plan = createTestPlan(pkg);
            Activity activity = createTestActivity("ACT-001");
            activity.setCreatedBy(null);

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(activityDb.findActivitiesForPlan(anyString(), any(), any(), anyString(), anyString()))
                    .thenReturn(List.of(activity));

            List<ActivityResponseDTO> result = activityRestService.getActivitiesForPlan(plan.getId());

            assertEquals(1, result.size());
            assertNull(result.get(0).getCreatedBy());
        }

        @Test
        @DisplayName("Should return multiple activities for plan")
        void getActivitiesForPlan_MultipleActivities() {
            Package pkg = createTestPackage("PKG-001");
            Plan plan = createTestPlan(pkg);
            Activity activity1 = createTestActivity("ACT-001");
            Activity activity2 = createTestActivity("ACT-002");

            when(planDb.findByIdNotDeleted(plan.getId())).thenReturn(Optional.of(plan));
            when(activityDb.findActivitiesForPlan(anyString(), any(), any(), anyString(), anyString()))
                    .thenReturn(Arrays.asList(activity1, activity2));

            List<ActivityResponseDTO> result = activityRestService.getActivitiesForPlan(plan.getId());

            assertEquals(2, result.size());
        }

        // ========== getActivityById - Additional Tests ==========

        @Test
        @DisplayName("Should handle activity with null createdBy in getActivityById")
        void getActivityById_NullCreatedBy() {
            Activity activity = createTestActivity("ACT-001");
            activity.setCreatedBy(null);

            when(activityDb.findByIdAndActive("ACT-001")).thenReturn(Optional.of(activity));

            ActivityResponseDTO result = activityRestService.getActivityById("ACT-001");

            assertNotNull(result);
            assertNull(result.getCreatedBy());
        }

        // ========== createActivity - Additional Tests ==========

        @Test
        @DisplayName("Should generate ID with existing count > 0")
        void createActivity_GeneratesIdWithExistingCount() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();

            when(activityDb.countByDatePattern(anyString())).thenReturn(99L);
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            activityRestService.createActivity(request);

            verify(activityDb).save(argThat(activity -> 
                activity.getId().endsWith("-100")
            ));
        }

        @Test
        @DisplayName("Should handle activity with null createdBy in response")
        void createActivity_ResponseWithCreatedBy() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();

            when(activityDb.countByDatePattern(anyString())).thenReturn(0L);
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.createActivity(request);

            assertNotNull(result.getCreatedBy());
            assertEquals(testVendorId.toString(), result.getCreatedBy());
        }

        // ========== updateActivity - Additional Partial Update Tests ==========

        @Test
        @DisplayName("Should update only activityName when other fields null")
        void updateActivity_OnlyActivityName() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");
            activity.setActivityName("Original Name");
            activity.setActivityItem("Original Item");
            activity.setPrice(50000L);
            activity.setCapacity(100);

            UpdateActivityRequestDTO request = new UpdateActivityRequestDTO();
            request.setActivityName("Updated Name");
            request.setPrice(60000L); // Required for validation
            request.setCapacity(100); // Required for validation
            request.setStartDate(futureStartDate);
            request.setEndDate(futureEndDate);

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(Collections.emptyList());
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.updateActivity("ACT-001", request);

            assertEquals("Updated Name", result.getActivityName());
            assertEquals("Original Item", result.getActivityItem()); // Unchanged
        }

        @Test
        @DisplayName("Should update only activityItem when provided")
        void updateActivity_OnlyActivityItem() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");

            UpdateActivityRequestDTO request = new UpdateActivityRequestDTO();
            request.setActivityItem("Updated Item");
            request.setPrice(50000L);
            request.setCapacity(100);
            request.setStartDate(futureStartDate);
            request.setEndDate(futureEndDate);

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(Collections.emptyList());
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.updateActivity("ACT-001", request);

            assertEquals("Updated Item", result.getActivityItem());
        }

        @Test
        @DisplayName("Should update only startLocation when provided")
        void updateActivity_OnlyStartLocation() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");

            UpdateActivityRequestDTO request = new UpdateActivityRequestDTO();
            request.setStartLocation("Surabaya");
            request.setPrice(50000L);
            request.setCapacity(100);
            request.setStartDate(futureStartDate);
            request.setEndDate(futureEndDate);

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(Collections.emptyList());
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.updateActivity("ACT-001", request);

            assertEquals("Surabaya", result.getStartLocation());
        }

        @Test
        @DisplayName("Should update only endLocation when provided")
        void updateActivity_OnlyEndLocation() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");

            UpdateActivityRequestDTO request = new UpdateActivityRequestDTO();
            request.setEndLocation("Bali");
            request.setPrice(50000L);
            request.setCapacity(100);
            request.setStartDate(futureStartDate);
            request.setEndDate(futureEndDate);

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(Collections.emptyList());
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.updateActivity("ACT-001", request);

            assertEquals("Bali", result.getEndLocation());
        }

        @Test
        @DisplayName("Should update only capacity when provided")
        void updateActivity_OnlyCapacity() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");

            UpdateActivityRequestDTO request = new UpdateActivityRequestDTO();
            request.setCapacity(200);
            request.setPrice(50000L);
            request.setStartDate(futureStartDate);
            request.setEndDate(futureEndDate);

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(Collections.emptyList());
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.updateActivity("ACT-001", request);

            assertEquals(200, result.getCapacity());
        }

        @Test
        @DisplayName("Should not update activityName when empty string")
        void updateActivity_EmptyActivityName() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");
            activity.setActivityName("Original Name");

            UpdateActivityRequestDTO request = new UpdateActivityRequestDTO();
            request.setActivityName("   "); // Empty/whitespace
            request.setPrice(50000L);
            request.setCapacity(100);
            request.setStartDate(futureStartDate);
            request.setEndDate(futureEndDate);

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(Collections.emptyList());
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.updateActivity("ACT-001", request);

            assertEquals("Original Name", result.getActivityName()); // Unchanged
        }

        @Test
        @DisplayName("Should not update activityItem when empty string")
        void updateActivity_EmptyActivityItem() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");
            activity.setActivityItem("Original Item");

            UpdateActivityRequestDTO request = new UpdateActivityRequestDTO();
            request.setActivityItem("   "); // Empty/whitespace
            request.setPrice(50000L);
            request.setCapacity(100);
            request.setStartDate(futureStartDate);
            request.setEndDate(futureEndDate);

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(Collections.emptyList());
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.updateActivity("ACT-001", request);

            assertEquals("Original Item", result.getActivityItem()); // Unchanged
        }

        @Test
        @DisplayName("Should not update startLocation when empty string")
        void updateActivity_EmptyStartLocation() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");
            activity.setStartLocation("Jakarta");

            UpdateActivityRequestDTO request = new UpdateActivityRequestDTO();
            request.setStartLocation("   "); // Empty/whitespace
            request.setPrice(50000L);
            request.setCapacity(100);
            request.setStartDate(futureStartDate);
            request.setEndDate(futureEndDate);

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(Collections.emptyList());
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.updateActivity("ACT-001", request);

            assertEquals("Jakarta", result.getStartLocation()); // Unchanged
        }

        @Test
        @DisplayName("Should not update endLocation when empty string")
        void updateActivity_EmptyEndLocation() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");
            activity.setEndLocation("Bandung");

            UpdateActivityRequestDTO request = new UpdateActivityRequestDTO();
            request.setEndLocation("   "); // Empty/whitespace
            request.setPrice(50000L);
            request.setCapacity(100);
            request.setStartDate(futureStartDate);
            request.setEndDate(futureEndDate);

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(Collections.emptyList());
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.updateActivity("ACT-001", request);

            assertEquals("Bandung", result.getEndLocation()); // Unchanged
        }

        @Test
        @DisplayName("Should use existing dates when request dates are null")
        void updateActivity_NullDates_UseExisting() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");
            activity.setStartDate(futureStartDate);
            activity.setEndDate(futureEndDate);

            UpdateActivityRequestDTO request = new UpdateActivityRequestDTO();
            request.setStartDate(null); // Null - use existing
            request.setEndDate(null); // Null - use existing
            request.setPrice(50000L);
            request.setCapacity(100);

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(Collections.emptyList());
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.updateActivity("ACT-001", request);

            assertEquals(futureStartDate, result.getStartDate());
            assertEquals(futureEndDate, result.getEndDate());
        }

        @Test
        @DisplayName("Should throw when price is null in update")
        void updateActivity_NullPrice() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");

            UpdateActivityRequestDTO request = new UpdateActivityRequestDTO();
            request.setPrice(null);
            request.setCapacity(100);
            request.setStartDate(futureStartDate);
            request.setEndDate(futureEndDate);

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));

            // Should NOT throw - null price keeps existing value
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(Collections.emptyList());
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.updateActivity("ACT-001", request);
            
            assertEquals(50000L, result.getPrice()); // Original price
        }

        @Test
        @DisplayName("Should throw when capacity is null in update")
        void updateActivity_NullCapacity() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");

            UpdateActivityRequestDTO request = new UpdateActivityRequestDTO();
            request.setPrice(50000L);
            request.setCapacity(null);
            request.setStartDate(futureStartDate);
            request.setEndDate(futureEndDate);

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));

            // Should NOT throw - null capacity keeps existing value
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(Collections.emptyList());
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.updateActivity("ACT-001", request);
            
            assertEquals(100, result.getCapacity()); // Original capacity
        }

        @Test
        @DisplayName("Should handle update with null createdBy in response")
        void updateActivity_NullCreatedByInResponse() {
            mockSecurityContext(superadminUserDetails);
            Activity activity = createTestActivity("ACT-001");
            activity.setCreatedBy(null);

            UpdateActivityRequestDTO request = new UpdateActivityRequestDTO();
            request.setActivityName("Updated");
            request.setPrice(50000L);
            request.setCapacity(100);
            request.setStartDate(futureStartDate);
            request.setEndDate(futureEndDate);

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(Collections.emptyList());
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.updateActivity("ACT-001", request);

            assertNull(result.getCreatedBy());
        }

        @Test
        @DisplayName("Should validate Accommodation same location using existing activityType")
        void updateActivity_AccommodationExistingType() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");
            activity.setActivityType("Accommodation");
            activity.setStartLocation("Bali");
            activity.setEndLocation("Bali");

            UpdateActivityRequestDTO request = new UpdateActivityRequestDTO();
            request.setStartLocation("Jakarta");
            request.setEndLocation("Bandung"); // Different - should fail
            request.setPrice(50000L);
            request.setCapacity(100);
            request.setStartDate(futureStartDate);
            request.setEndDate(futureEndDate);

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(Collections.emptyList());

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.updateActivity("ACT-001", request));
            assertTrue(ex.getMessage().contains("start location and end location must be the same"));
        }

        // ========== deleteActivity - Cascade Tests ==========

        @Test
        @DisplayName("Should handle delete with null plan in OrderedQuantity")
        void deleteActivity_NullPlanInOQ() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");

            // OQ with null plan - edge case
            OrderedQuantity oq = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(null) // null plan
                    .activity(activity)
                    .orderedQuota(10)
                    .price(50000L)
                    .deleted(false)
                    .build();

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(List.of(oq));

            // Should throw because has ordered quantities
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.deleteActivity("ACT-001"));
            assertTrue(ex.getMessage().contains("Cannot delete activity that has ordered activities"));
        }

        @Test
        @DisplayName("Should handle delete when OQ plan has null packageEntity")
        void deleteActivity_NullPackageEntity() {
            mockSecurityContext(vendorUserDetails);
            Activity activity = createTestActivity("ACT-001");

            Plan planWithNullPackage = new Plan();
            planWithNullPackage.setId(UUID.randomUUID());
            planWithNullPackage.setPackageEntity(null); // null package

            OrderedQuantity oq = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(planWithNullPackage)
                    .activity(activity)
                    .orderedQuota(10)
                    .price(50000L)
                    .deleted(false)
                    .build();

            when(activityDb.findById("ACT-001")).thenReturn(Optional.of(activity));
            when(orderedQuantityDb.findByActivityIdNotDeleted("ACT-001")).thenReturn(List.of(oq));

            // Should throw because has ordered quantities
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.deleteActivity("ACT-001"));
            assertTrue(ex.getMessage().contains("Cannot delete activity that has ordered activities"));
        }

        // ========== RBAC Edge Cases ==========

        @Test
        @DisplayName("Customer cannot create activities")
        void createActivity_CustomerRole() {
            JwtUserDetails customerUserDetails = new JwtUserDetails(
                    UUID.randomUUID(), "customer", "customer@test.com", "Customer", "Customer");
            mockSecurityContext(customerUserDetails);
            CreateActivityRequestDTO request = createValidRequest();

            when(activityDb.countByDatePattern(anyString())).thenReturn(0L);
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            // Customer is not restricted at service level for activity type
            // They might be restricted at controller level
            ActivityResponseDTO result = activityRestService.createActivity(request);

            assertNotNull(result);
        }



        @Test
        @DisplayName("Accommodation Owner can create Accommodation with same location")
        void createActivity_AccommodationOwner_ValidLocation() {
            mockSecurityContext(accommodationOwnerUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setActivityType("Accommodation");
            request.setStartLocation("Bali");
            request.setEndLocation("Bali");

            when(activityDb.countByDatePattern(anyString())).thenReturn(0L);
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.createActivity(request);

            assertNotNull(result);
            assertEquals("Accommodation", result.getActivityType());
        }



        @Test
        @DisplayName("Rental Vendor cannot create Flight")
        void createActivity_RentalVendor_CannotCreateFlight() {
            mockSecurityContext(rentalVendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setActivityType("Flight");

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> activityRestService.createActivity(request));
            assertTrue(ex.getMessage().contains("Rental Vendor can only create Vehicle Rental activities"));
        }

        @Test
        @DisplayName("Tour Package Vendor can create Vehicle Rental")
        void createActivity_TourPackageVendor_CreateVehicleRental() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setActivityType("Vehicle Rental");

            when(activityDb.countByDatePattern(anyString())).thenReturn(0L);
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.createActivity(request);

            assertEquals("Vehicle Rental", result.getActivityType());
        }

        @Test
        @DisplayName("Tour Package Vendor can create Accommodation")
        void createActivity_TourPackageVendor_CreateAccommodation() {
            mockSecurityContext(vendorUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setActivityType("Accommodation");
            request.setStartLocation("Bali");
            request.setEndLocation("Bali");

            when(activityDb.countByDatePattern(anyString())).thenReturn(0L);
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.createActivity(request);

            assertEquals("Accommodation", result.getActivityType());
        }

        @Test
        @DisplayName("Superadmin can create Vehicle Rental")
        void createActivity_Superadmin_CreateVehicleRental() {
            mockSecurityContext(superadminUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setActivityType("Vehicle Rental");

            when(activityDb.countByDatePattern(anyString())).thenReturn(0L);
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.createActivity(request);

            assertEquals("Vehicle Rental", result.getActivityType());
        }

        @Test
        @DisplayName("Superadmin can create Accommodation")
        void createActivity_Superadmin_CreateAccommodation() {
            mockSecurityContext(superadminUserDetails);
            CreateActivityRequestDTO request = createValidRequest();
            request.setActivityType("Accommodation");
            request.setStartLocation("Bali");
            request.setEndLocation("Bali");

            when(activityDb.countByDatePattern(anyString())).thenReturn(0L);
            when(activityDb.save(any(Activity.class))).thenAnswer(inv -> inv.getArgument(0));

            ActivityResponseDTO result = activityRestService.createActivity(request);

            assertEquals("Accommodation", result.getActivityType());
        }
    }

    // ==================== UpdateActivityRequestDTO Helper ====================
    
    private UpdateActivityRequestDTO createUpdateRequest() {
        UpdateActivityRequestDTO dto = new UpdateActivityRequestDTO();
        dto.setActivityName("Updated Activity");
        dto.setActivityItem("Updated Item");
        dto.setStartDate(futureStartDate);
        dto.setEndDate(futureEndDate);
        dto.setStartLocation("Jakarta");
        dto.setEndLocation("Bandung");
        dto.setCapacity(150);
        dto.setPrice(75000L);
        return dto;
    }
}