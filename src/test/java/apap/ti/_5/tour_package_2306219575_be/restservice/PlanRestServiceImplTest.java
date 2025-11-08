package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.Activity;
import apap.ti._5.tour_package_2306219575_be.model.OrderedQuantity;
import apap.ti._5.tour_package_2306219575_be.model.Package;
import apap.ti._5.tour_package_2306219575_be.model.Plan;
import apap.ti._5.tour_package_2306219575_be.repository.OrderedQuantityDb;
import apap.ti._5.tour_package_2306219575_be.repository.PackageDb;
import apap.ti._5.tour_package_2306219575_be.repository.PlanDb;
import apap.ti._5.tour_package_2306219575_be.restdto.request.plan.CreatePlanRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.plan.UpdatePlanRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.CreatePlanResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.PlanDetailResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.PlanListResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlanRestServiceImplTest {

    @Mock
    private PlanDb planDb;

    @Mock
    private PackageDb packageDb;

    @Mock
    private OrderedQuantityDb orderedQuantityDb;

    @InjectMocks
    private PlanRestServiceImpl planRestService;

    private Package testPackage;
    private Plan testPlan;
    private Activity testActivity;
    private OrderedQuantity testOrderedQuantity;
    private CreatePlanRequestDTO validCreateDTO;
    private UpdatePlanRequestDTO validUpdateDTO;
    private UUID planId;

    @BeforeEach
    void setUp() {
        planId = UUID.randomUUID();

        testPackage = Package.builder()
                .id("PACK-USER001-001")
                .packageName("Test Package")
                .userId("USER001")
                .quota(10)
                .startDate(LocalDateTime.now().plusDays(1).withSecond(0).withNano(0))
                .endDate(LocalDateTime.now().plusDays(10).withSecond(0).withNano(0))
                .price(0L)
                .status("Pending")
                .listPlan(new ArrayList<>())
                .build();

        testActivity = Activity.builder()
                .id("ACT-001")
                .activityName("Test Flight")
                .activityItem("Airplane")
                .capacity(100)
                .price(1000L)
                .activityType("Flight")
                .startDate(LocalDateTime.now().plusDays(2).withSecond(0).withNano(0))
                .endDate(LocalDateTime.now().plusDays(3).withSecond(0).withNano(0))
                .startLocation("Jakarta")
                .endLocation("Bali")
                .build();

        testPlan = Plan.builder()
                .id(planId)
                .planName("Test Plan")
                .activityType("Flight")
                .price(1000L)
                .startDate(LocalDateTime.now().plusDays(2).withSecond(0).withNano(0))
                .endDate(LocalDateTime.now().plusDays(3).withSecond(0).withNano(0))
                .startLocation("Jakarta")
                .endLocation("Bali")
                .status("Unfulfilled")
                .packageEntity(testPackage)
                .orderedQuantities(new ArrayList<>())
                .build();

        testOrderedQuantity = OrderedQuantity.builder()
                .id(UUID.randomUUID())
                .plan(testPlan)
                .activity(testActivity)
                .orderedQuota(10)
                .quota(10)
                .price(1000L)
                .startDate(LocalDateTime.now().plusDays(2).withSecond(0).withNano(0))
                .endDate(LocalDateTime.now().plusDays(3).withSecond(0).withNano(0))
                .deleted(false)
                .build();

        validCreateDTO = new CreatePlanRequestDTO();
        validCreateDTO.setPlanName("New Plan");
        validCreateDTO.setActivityType("Flight");
        validCreateDTO.setStartDate(LocalDateTime.now().plusDays(2));
        validCreateDTO.setEndDate(LocalDateTime.now().plusDays(5));
        validCreateDTO.setStartLocation("Jakarta");
        validCreateDTO.setEndLocation("Bali");

        validUpdateDTO = new UpdatePlanRequestDTO();
        validUpdateDTO.setPlanName("Updated Plan");
        validUpdateDTO.setStartDate(LocalDateTime.now().plusDays(3));
        validUpdateDTO.setEndDate(LocalDateTime.now().plusDays(6));
        validUpdateDTO.setStartLocation("Bandung");
        validUpdateDTO.setEndLocation("Surabaya");
    }

    // ==================== CREATE PLAN ====================

    @Test
    void testCreatePlan_Success() {
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> {
            Plan plan = invocation.getArgument(0);
            plan.setId(planId);
            return plan;
        });

        CreatePlanResponseDTO result = planRestService.createPlan("PACK-USER001-001", validCreateDTO);

        assertNotNull(result);
        assertEquals("New Plan", result.getPlanName());
        assertEquals("Flight", result.getActivityType());
        assertEquals("Unfulfilled", result.getStatus());
        assertEquals(0L, result.getPrice());
        assertEquals("PACK-USER001-001", result.getPackageId());
        verify(planDb, times(1)).save(any(Plan.class));
    }

    @Test
    void testCreatePlan_PackageNotFound() {
        when(packageDb.findByIdNotDeleted("INVALID-ID")).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.createPlan("INVALID-ID", validCreateDTO);
        });

        assertEquals("Package not found with id: INVALID-ID", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testCreatePlan_PackageNotPending() {
        testPackage.setStatus("Processed");
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.createPlan("PACK-USER001-001", validCreateDTO);
        });

        assertEquals("Only packages with status 'Pending' can add new plans", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testCreatePlan_NullPlanName() {
        validCreateDTO.setPlanName(null);
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.createPlan("PACK-USER001-001", validCreateDTO);
        });

        assertEquals("Plan name is required", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testCreatePlan_EmptyPlanName() {
        validCreateDTO.setPlanName("   ");
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.createPlan("PACK-USER001-001", validCreateDTO);
        });

        assertEquals("Plan name is required", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testCreatePlan_NullActivityType() {
        validCreateDTO.setActivityType(null);
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.createPlan("PACK-USER001-001", validCreateDTO);
        });

        assertEquals("Activity type is required", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testCreatePlan_EmptyActivityType() {
        validCreateDTO.setActivityType("  ");
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.createPlan("PACK-USER001-001", validCreateDTO);
        });

        assertEquals("Activity type is required", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testCreatePlan_NullStartDate() {
        validCreateDTO.setStartDate(null);
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.createPlan("PACK-USER001-001", validCreateDTO);
        });

        assertEquals("Start date is required", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testCreatePlan_NullEndDate() {
        validCreateDTO.setEndDate(null);
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.createPlan("PACK-USER001-001", validCreateDTO);
        });

        assertEquals("End date is required", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testCreatePlan_NullStartLocation() {
        validCreateDTO.setStartLocation(null);
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.createPlan("PACK-USER001-001", validCreateDTO);
        });

        assertEquals("Start location is required", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testCreatePlan_EmptyStartLocation() {
        validCreateDTO.setStartLocation("  ");
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.createPlan("PACK-USER001-001", validCreateDTO);
        });

        assertEquals("Start location is required", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testCreatePlan_NullEndLocation() {
        validCreateDTO.setEndLocation(null);
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.createPlan("PACK-USER001-001", validCreateDTO);
        });

        assertEquals("End location is required", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testCreatePlan_EmptyEndLocation() {
        validCreateDTO.setEndLocation("  ");
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.createPlan("PACK-USER001-001", validCreateDTO);
        });

        assertEquals("End location is required", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testCreatePlan_EndDateBeforeStartDate() {
        validCreateDTO.setStartDate(LocalDateTime.now().plusDays(10));
        validCreateDTO.setEndDate(LocalDateTime.now().plusDays(5));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.createPlan("PACK-USER001-001", validCreateDTO);
        });

        assertEquals("End date cannot be before start date", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testCreatePlan_StartDateBeforePackageStartDate() {
        validCreateDTO.setStartDate(LocalDateTime.now().minusDays(1));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.createPlan("PACK-USER001-001", validCreateDTO);
        });

        assertEquals("Plan start date cannot be before package start date", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testCreatePlan_EndDateAfterPackageEndDate() {
        validCreateDTO.setEndDate(LocalDateTime.now().plusDays(15));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.createPlan("PACK-USER001-001", validCreateDTO);
        });

        assertEquals("Plan end date cannot be after package end date", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testCreatePlan_AccommodationWithDifferentLocations() {
        validCreateDTO.setActivityType("Accommodation");
        validCreateDTO.setStartLocation("Jakarta");
        validCreateDTO.setEndLocation("Bali");
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.createPlan("PACK-USER001-001", validCreateDTO);
        });

        assertEquals("For Accommodation activity type, start location and end location must be the same", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testCreatePlan_AccommodationWithSameLocations() {
        validCreateDTO.setActivityType("Accommodation");
        validCreateDTO.setStartLocation("Jakarta");
        validCreateDTO.setEndLocation("Jakarta");
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> {
            Plan plan = invocation.getArgument(0);
            plan.setId(planId);
            return plan;
        });

        CreatePlanResponseDTO result = planRestService.createPlan("PACK-USER001-001", validCreateDTO);

        assertNotNull(result);
        assertEquals("Accommodation", result.getActivityType());
        verify(planDb, times(1)).save(any(Plan.class));
    }

    @Test
    void testCreatePlan_AccommodationCaseInsensitive() {
        validCreateDTO.setActivityType("accommodation"); // lowercase
        validCreateDTO.setStartLocation("Jakarta");
        validCreateDTO.setEndLocation("Bali");
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.createPlan("PACK-USER001-001", validCreateDTO);
        });

        assertEquals("For Accommodation activity type, start location and end location must be the same", exception.getMessage());
    }

    // ==================== GET PLANS BY PACKAGE ID ====================

    @Test
    void testGetPlansByPackageId_Success() {
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
        when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));

        List<PlanListResponseDTO> result = planRestService.getPlansByPackageId("PACK-USER001-001");

        assertThat(result, hasSize(1));
        assertEquals("Test Plan", result.get(0).getPlanName());
        verify(planDb, times(1)).findByPackageIdNotDeleted("PACK-USER001-001");
    }

    @Test
    void testGetPlansByPackageId_PackageNotFound() {
        when(packageDb.findByIdNotDeleted("INVALID-ID")).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.getPlansByPackageId("INVALID-ID");
        });

        assertEquals("Package not found with id: INVALID-ID", exception.getMessage());
    }

    @Test
    void testGetPlansByPackageId_EmptyList() {
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
        when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Collections.emptyList());

        List<PlanListResponseDTO> result = planRestService.getPlansByPackageId("PACK-USER001-001");

        assertThat(result, hasSize(0));
    }

    @Test
    void testGetPlansByPackageId_MultiplePlans() {
        Plan plan2 = Plan.builder()
                .id(UUID.randomUUID())
                .planName("Test Plan 2")
                .activityType("Hotel")
                .price(500L)
                .startDate(LocalDateTime.now().plusDays(3).withSecond(0).withNano(0))
                .endDate(LocalDateTime.now().plusDays(4).withSecond(0).withNano(0))
                .startLocation("Bali")
                .endLocation("Bali")
                .status("Unfulfilled")
                .packageEntity(testPackage)
                .orderedQuantities(new ArrayList<>())
                .build();

        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
        when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan, plan2));

        List<PlanListResponseDTO> result = planRestService.getPlansByPackageId("PACK-USER001-001");

        assertThat(result, hasSize(2));
        assertEquals("Test Plan", result.get(0).getPlanName());
        assertEquals("Test Plan 2", result.get(1).getPlanName());
    }

    // ==================== GET PLAN BY ID ====================

    @Test
    void testGetPlanById_Success() {
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));

        PlanDetailResponseDTO result = planRestService.getPlanById(planId);

        assertNotNull(result);
        assertEquals(planId, result.getId());
        assertEquals("Test Plan", result.getPlanName());
        verify(planDb, times(1)).findByIdNotDeleted(planId);
    }

    @Test
    void testGetPlanById_NotFound() {
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.getPlanById(planId);
        });

        assertEquals("Plan not found with id: " + planId, exception.getMessage());
    }

    @Test
    void testGetPlanById_WithOrderedQuantities() {
        testOrderedQuantity.setActivity(testActivity);
        testPlan.setOrderedQuantities(Arrays.asList(testOrderedQuantity));
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));

        PlanDetailResponseDTO result = planRestService.getPlanById(planId);

        assertNotNull(result);
        assertNotNull(result.getOrderedQuantities());
        assertThat(result.getOrderedQuantities(), hasSize(1));
    }

    // ==================== GET PLAN FOR EDIT ====================

    @Test
    void testGetPlanForEdit_Success() {
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));

        PlanDetailResponseDTO result = planRestService.getPlanForEdit(planId);

        assertNotNull(result);
        assertEquals(planId, result.getId());
        assertEquals("Test Plan", result.getPlanName());
        verify(planDb, times(1)).findByIdNotDeleted(planId);
    }

    @Test
    void testGetPlanForEdit_NotFound() {
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.getPlanForEdit(planId);
        });

        assertEquals("Plan not found with id: " + planId, exception.getMessage());
    }

    // ==================== UPDATE PLAN ====================

    @Test
    void testUpdatePlan_Success() {
        testPlan.setOrderedQuantities(Collections.emptyList());
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PlanDetailResponseDTO result = planRestService.updatePlan(planId, validUpdateDTO);

        assertNotNull(result);
        assertEquals("Updated Plan", result.getPlanName());
        assertEquals("Bandung", result.getStartLocation());
        assertEquals("Surabaya", result.getEndLocation());
        verify(planDb, times(1)).save(any(Plan.class));
    }

    @Test
    void testUpdatePlan_NotFound() {
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.updatePlan(planId, validUpdateDTO);
        });

        assertEquals("Plan not found with id: " + planId, exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testUpdatePlan_PackageNotFound() {
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.updatePlan(planId, validUpdateDTO);
        });

        assertEquals("Package not found", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testUpdatePlan_PackageNotPending() {
        testPackage.setStatus("Processed");
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.updatePlan(planId, validUpdateDTO);
        });

        assertEquals("Only plans in packages with status 'Pending' can be updated", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testUpdatePlan_HasActiveOrderedQuantities() {
        testOrderedQuantity.setDeleted(false);
        testPlan.setOrderedQuantities(Arrays.asList(testOrderedQuantity));
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.updatePlan(planId, validUpdateDTO);
        });

        assertEquals("Cannot update plan that has ordered quantities", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testUpdatePlan_OnlyDeletedOrderedQuantities() {
        testOrderedQuantity.setDeleted(true);
        testPlan.setOrderedQuantities(Arrays.asList(testOrderedQuantity));
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PlanDetailResponseDTO result = planRestService.updatePlan(planId, validUpdateDTO);

        assertNotNull(result);
        assertEquals("Updated Plan", result.getPlanName());
        verify(planDb, times(1)).save(any(Plan.class));
    }

    @Test
    void testUpdatePlan_NullPlanName() {
        validUpdateDTO.setPlanName(null);
        testPlan.setOrderedQuantities(Collections.emptyList());
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.updatePlan(planId, validUpdateDTO);
        });

        assertEquals("Plan name is required", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testUpdatePlan_EmptyPlanName() {
        validUpdateDTO.setPlanName("  ");
        testPlan.setOrderedQuantities(Collections.emptyList());
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.updatePlan(planId, validUpdateDTO);
        });

        assertEquals("Plan name is required", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testUpdatePlan_NullStartDate() {
        validUpdateDTO.setStartDate(null);
        testPlan.setOrderedQuantities(Collections.emptyList());
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.updatePlan(planId, validUpdateDTO);
        });

        assertEquals("Start date is required", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testUpdatePlan_NullEndDate() {
        validUpdateDTO.setEndDate(null);
        testPlan.setOrderedQuantities(Collections.emptyList());
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.updatePlan(planId, validUpdateDTO);
        });

        assertEquals("End date is required", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testUpdatePlan_NullStartLocation() {
        validUpdateDTO.setStartLocation(null);
        testPlan.setOrderedQuantities(Collections.emptyList());
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.updatePlan(planId, validUpdateDTO);
        });

        assertEquals("Start location is required", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testUpdatePlan_EmptyStartLocation() {
        validUpdateDTO.setStartLocation("  ");
        testPlan.setOrderedQuantities(Collections.emptyList());
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.updatePlan(planId, validUpdateDTO);
        });

        assertEquals("Start location is required", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testUpdatePlan_NullEndLocation() {
        validUpdateDTO.setEndLocation(null);
        testPlan.setOrderedQuantities(Collections.emptyList());
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.updatePlan(planId, validUpdateDTO);
        });

        assertEquals("End location is required", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testUpdatePlan_EmptyEndLocation() {
        validUpdateDTO.setEndLocation("  ");
        testPlan.setOrderedQuantities(Collections.emptyList());
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.updatePlan(planId, validUpdateDTO);
        });

        assertEquals("End location is required", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testUpdatePlan_EndDateBeforeStartDate() {
        validUpdateDTO.setStartDate(LocalDateTime.now().plusDays(10));
        validUpdateDTO.setEndDate(LocalDateTime.now().plusDays(5));
        testPlan.setOrderedQuantities(Collections.emptyList());
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.updatePlan(planId, validUpdateDTO);
        });

        assertEquals("End date cannot be before start date", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testUpdatePlan_StartDateBeforePackageStartDate() {
        validUpdateDTO.setStartDate(LocalDateTime.now().minusDays(1));
        testPlan.setOrderedQuantities(Collections.emptyList());
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.updatePlan(planId, validUpdateDTO);
        });

        assertEquals("Plan start date cannot be before package start date", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testUpdatePlan_EndDateAfterPackageEndDate() {
        validUpdateDTO.setEndDate(LocalDateTime.now().plusDays(15));
        testPlan.setOrderedQuantities(Collections.emptyList());
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.updatePlan(planId, validUpdateDTO);
        });

        assertEquals("Plan end date cannot be after package end date", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testUpdatePlan_AccommodationWithDifferentLocations() {
        testPlan.setActivityType("Accommodation");
        validUpdateDTO.setStartLocation("Jakarta");
        validUpdateDTO.setEndLocation("Bali");
        testPlan.setOrderedQuantities(Collections.emptyList());
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.updatePlan(planId, validUpdateDTO);
        });

        assertEquals("For Accommodation activity type, start location and end location must be the same", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testUpdatePlan_AccommodationWithSameLocations() {
        testPlan.setActivityType("Accommodation");
        validUpdateDTO.setStartLocation("Jakarta");
        validUpdateDTO.setEndLocation("Jakarta");
        testPlan.setOrderedQuantities(Collections.emptyList());
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PlanDetailResponseDTO result = planRestService.updatePlan(planId, validUpdateDTO);

        assertNotNull(result);
        verify(planDb, times(1)).save(any(Plan.class));
    }

    // ==================== DELETE PLAN ====================

    @Test
    void testDeletePlan_Success() {
        testPlan.setOrderedQuantities(Collections.emptyList());
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
        when(orderedQuantityDb.findByPlanIdNotDeleted(planId)).thenReturn(Collections.emptyList());
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Collections.emptyList());
        when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PlanDetailResponseDTO result = planRestService.deletePlan(planId);

        assertNotNull(result);
        assertEquals("Deleted", result.getStatus());
        verify(planDb, times(1)).save(any(Plan.class));
        verify(packageDb, times(1)).save(any(Package.class));
    }

    @Test
    void testDeletePlan_NotFound() {
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.deletePlan(planId);
        });

        assertEquals("Plan not found with id: " + planId, exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testDeletePlan_PackageNotFound() {
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.deletePlan(planId);
        });

        assertEquals("Package not found", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testDeletePlan_PackageNotPending() {
        testPackage.setStatus("Processed");
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.deletePlan(planId);
        });

        assertEquals("Only plans in packages with status 'Pending' can be deleted", exception.getMessage());
        verify(planDb, never()).save(any(Plan.class));
    }

    @Test
    void testDeletePlan_CascadeSoftDeleteOrderedQuantities() {
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
        when(orderedQuantityDb.findByPlanIdNotDeleted(planId)).thenReturn(Arrays.asList(testOrderedQuantity));
        when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Collections.emptyList());
        when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PlanDetailResponseDTO result = planRestService.deletePlan(planId);

        assertNotNull(result);
        verify(orderedQuantityDb, times(1)).save(testOrderedQuantity);
        verify(planDb, times(1)).save(testPlan);
    }

    @Test
    void testDeletePlan_UpdatePackagePrice() {
        testPlan.setPrice(1000L);
        Plan remainingPlan = Plan.builder()
                .id(UUID.randomUUID())
                .planName("Remaining Plan")
                .activityType("Hotel")
                .price(500L)
                .startDate(LocalDateTime.now().plusDays(3).withSecond(0).withNano(0))
                .endDate(LocalDateTime.now().plusDays(4).withSecond(0).withNano(0))
                .startLocation("Bali")
                .endLocation("Bali")
                .status("Unfulfilled")
                .packageEntity(testPackage)
                .orderedQuantities(new ArrayList<>())
                .build();

        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
        when(orderedQuantityDb.findByPlanIdNotDeleted(planId)).thenReturn(Collections.emptyList());
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Arrays.asList(remainingPlan));
        when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PlanDetailResponseDTO result = planRestService.deletePlan(planId);

        assertNotNull(result);
        verify(packageDb, times(1)).save(any(Package.class));
    }

    @Test
    void testDeletePlan_ResetPlanPrice() {
        testPlan.setPrice(1000L);
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
        when(orderedQuantityDb.findByPlanIdNotDeleted(planId)).thenReturn(Collections.emptyList());
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> {
            Plan savedPlan = invocation.getArgument(0);
            assertEquals(0L, savedPlan.getPrice());
            return savedPlan;
        });
        when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Collections.emptyList());
        when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

        planRestService.deletePlan(planId);

        verify(planDb, times(1)).save(any(Plan.class));
    }

    // ==================== GET CREATE PLAN FORM ====================

    @Test
    void testGetCreatePlanForm_Success() {
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        CreatePlanResponseDTO result = planRestService.getCreatePlanForm("PACK-USER001-001");

        assertNotNull(result);
        assertEquals("PACK-USER001-001", result.getPackageId());
        verify(packageDb, times(1)).findByIdNotDeleted("PACK-USER001-001");
    }

    @Test
    void testGetCreatePlanForm_PackageNotFound() {
        when(packageDb.findByIdNotDeleted("INVALID-ID")).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.getCreatePlanForm("INVALID-ID");
        });

        assertEquals("Package not found with id: INVALID-ID", exception.getMessage());
    }

    @Test
    void testGetCreatePlanForm_PackageNotPending() {
        testPackage.setStatus("Processed");
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            planRestService.getCreatePlanForm("PACK-USER001-001");
        });

        assertEquals("Only packages with status 'Pending' can add new plans", exception.getMessage());
    }

    // ==================== CONVERT TO DTO ====================

    @Test
    void testConvertToPlanDetailResponseDTO_WithOrderedQuantities() {
        testOrderedQuantity.setActivity(testActivity);
        testPlan.setOrderedQuantities(Arrays.asList(testOrderedQuantity));
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));

        PlanDetailResponseDTO result = planRestService.getPlanById(planId);

        assertNotNull(result);
        assertNotNull(result.getOrderedQuantities());
        assertThat(result.getOrderedQuantities(), hasSize(1));
        assertEquals("Test Flight", result.getOrderedQuantities().get(0).getActivityName());
    }

    @Test
    void testConvertToPlanDetailResponseDTO_ExcludeDeletedOrderedQuantities() {
        testOrderedQuantity.setActivity(testActivity);
        testOrderedQuantity.setDeleted(false);
        
        OrderedQuantity deletedOq = OrderedQuantity.builder()
                .id(UUID.randomUUID())
                .plan(testPlan)
                .activity(testActivity)
                .orderedQuota(50)
                .quota(50)
                .price(5000L)
                .startDate(LocalDateTime.now().plusDays(2).withSecond(0).withNano(0))
                .endDate(LocalDateTime.now().plusDays(3).withSecond(0).withNano(0))
                .deleted(true)
                .build();
        
        testPlan.setOrderedQuantities(Arrays.asList(testOrderedQuantity, deletedOq));
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));

        PlanDetailResponseDTO result = planRestService.getPlanById(planId);

        assertNotNull(result);
        assertThat(result.getOrderedQuantities(), hasSize(1));
    }

    @Test
    void testConvertToPlanDetailResponseDTO_NullOrderedQuantities() {
        testPlan.setOrderedQuantities(null);
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));

        PlanDetailResponseDTO result = planRestService.getPlanById(planId);

        assertNotNull(result);
        assertNull(result.getOrderedQuantities());
    }

    @Test
    void testConvertToPlanDetailResponseDTO_EmptyOrderedQuantities() {
        testPlan.setOrderedQuantities(Collections.emptyList());
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));

        PlanDetailResponseDTO result = planRestService.getPlanById(planId);

        assertNotNull(result);
        assertNull(result.getOrderedQuantities());
    }

    @Test
    void testConvertToPlanDetailResponseDTO_PackageInformation() {
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));

        PlanDetailResponseDTO result = planRestService.getPlanById(planId);

        assertNotNull(result);
        assertEquals("PACK-USER001-001", result.getPackageId());
        assertEquals("Test Package", result.getPackageName());
        assertEquals("Pending", result.getPackageStatus());
        assertNotNull(result.getPackageStartDate());
        assertNotNull(result.getPackageEndDate());
    }

    @Test
    void testConvertToPlanListResponseDTO_CountActivities() {
        testOrderedQuantity.setDeleted(false);
        OrderedQuantity oq2 = OrderedQuantity.builder()
                .id(UUID.randomUUID())
                .plan(testPlan)
                .activity(testActivity)
                .orderedQuota(5)
                .quota(5)
                .price(500L)
                .startDate(LocalDateTime.now().plusDays(2).withSecond(0).withNano(0))
                .endDate(LocalDateTime.now().plusDays(3).withSecond(0).withNano(0))
                .deleted(false)
                .build();
        
        testPlan.setOrderedQuantities(Arrays.asList(testOrderedQuantity, oq2));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
        when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));

        List<PlanListResponseDTO> result = planRestService.getPlansByPackageId("PACK-USER001-001");

        assertThat(result, hasSize(1));
        assertEquals(2, result.get(0).getActivitiesCount());
    }

    @Test
    void testConvertToPlanListResponseDTO_ExcludeDeletedActivities() {
        testOrderedQuantity.setDeleted(false);
        OrderedQuantity deletedOq = OrderedQuantity.builder()
                .id(UUID.randomUUID())
                .plan(testPlan)
                .activity(testActivity)
                .orderedQuota(50)
                .quota(50)
                .price(5000L)
                .startDate(LocalDateTime.now().plusDays(2).withSecond(0).withNano(0))
                .endDate(LocalDateTime.now().plusDays(3).withSecond(0).withNano(0))
                .deleted(true)
                .build();
        
        testPlan.setOrderedQuantities(Arrays.asList(testOrderedQuantity, deletedOq));
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
        when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));

        List<PlanListResponseDTO> result = planRestService.getPlansByPackageId("PACK-USER001-001");

        assertThat(result, hasSize(1));
        assertEquals(1, result.get(0).getActivitiesCount());
    }

    @Test
    void testConvertToPlanListResponseDTO_NullOrderedQuantities() {
        testPlan.setOrderedQuantities(null);
        when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
        when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));

        List<PlanListResponseDTO> result = planRestService.getPlansByPackageId("PACK-USER001-001");

        assertThat(result, hasSize(1));
        assertEquals(0, result.get(0).getActivitiesCount());
    }

    @Test
    void testConvertToOrderedQuantityResponseDTO_CalculateTotal() {
        testOrderedQuantity.setActivity(testActivity);
        testActivity.setPrice(1000L);
        testOrderedQuantity.setOrderedQuota(10);
        testPlan.setOrderedQuantities(Arrays.asList(testOrderedQuantity));
        when(planDb.findByIdNotDeleted(planId)).thenReturn(Optional.of(testPlan));

        PlanDetailResponseDTO result = planRestService.getPlanById(planId);

        assertNotNull(result);
        assertThat(result.getOrderedQuantities(), hasSize(1));
        assertEquals(10000L, result.getOrderedQuantities().get(0).getTotal()); // 1000 * 10
    }
}
