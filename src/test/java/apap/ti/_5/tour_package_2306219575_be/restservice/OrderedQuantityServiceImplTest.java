package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.Activity;
import apap.ti._5.tour_package_2306219575_be.model.OrderedQuantity;
import apap.ti._5.tour_package_2306219575_be.model.Package;
import apap.ti._5.tour_package_2306219575_be.model.Plan;
import apap.ti._5.tour_package_2306219575_be.repository.ActivityDb;
import apap.ti._5.tour_package_2306219575_be.repository.OrderedQuantityDb;
import apap.ti._5.tour_package_2306219575_be.repository.PackageDb;
import apap.ti._5.tour_package_2306219575_be.repository.PlanDb;
import apap.ti._5.tour_package_2306219575_be.restdto.request.orderedactivity.CreateOrderedQuantityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.orderedactivity.UpdateOrderedQuantityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.orderedquantity.OrderedQuantityResponseDTO;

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
public class OrderedQuantityServiceImplTest {

    @Mock
    private OrderedQuantityDb orderedQuantityDb;

    @Mock
    private PlanDb planDb;

    @Mock
    private ActivityDb activityDb;

    @Mock
    private PackageDb packageDb;

    @InjectMocks
    private OrderedQuantityRestServiceImpl orderedQuantityService;

    private Package testPackage;
    private Plan testPlan;
    private Activity testActivity;
    private OrderedQuantity testOrderedQuantity;
    private CreateOrderedQuantityRequestDTO validCreateDTO;
    private UpdateOrderedQuantityRequestDTO validUpdateDTO;

    @BeforeEach
    void setUp() {
        // Setup test Package (Pending status)
        testPackage = Package.builder()
                .id("PKG-001")
                .packageName("Test Package")
                .userId("user123")
                .quota(10)
                .startDate(LocalDateTime.of(2024, 1, 1, 0, 0))
                .endDate(LocalDateTime.of(2024, 1, 10, 0, 0))
                .price(0L)
                .status("Pending")
                .build();

        // Setup test Plan
        testPlan = Plan.builder()
                .id(UUID.randomUUID())
                .packageEntity(testPackage)
                .planName("Test Plan")
                .activityType("Akomodasi")
                .price(0L)
                .startDate(LocalDateTime.of(2024, 1, 2, 0, 0))
                .endDate(LocalDateTime.of(2024, 1, 8, 0, 0))
                .startLocation("Jakarta")
                .endLocation("Bandung")
                .status("Unfulfilled")
                .build();

        // Setup test Activity
        testActivity = Activity.builder()
                .id("ACT-001")
                .activityName("Hotel Stay")
                .activityItem("Room")
                .capacity(20)
                .price(500000L)
                .activityType("Akomodasi")
                .startDate(LocalDateTime.of(2024, 1, 3, 0, 0))
                .endDate(LocalDateTime.of(2024, 1, 7, 0, 0))
                .startLocation("Jakarta")
                .endLocation("Bandung")
                .build();

        // Setup test OrderedQuantity
        testOrderedQuantity = OrderedQuantity.builder()
                .id(UUID.randomUUID())
                .plan(testPlan)
                .activity(testActivity)
                .orderedQuota(5)
                .quota(20)
                .price(500000L)
                .startDate(testActivity.getStartDate())
                .endDate(testActivity.getEndDate())
                .deleted(false)
                .build();

        // Setup valid CreateOrderedQuantityRequestDTO
        validCreateDTO = new CreateOrderedQuantityRequestDTO();
        validCreateDTO.setPlanId(testPlan.getId());
        validCreateDTO.setActivityId(testActivity.getId());
        validCreateDTO.setOrderedQuota(5);

        // Setup valid UpdateOrderedQuantityRequestDTO
        validUpdateDTO = new UpdateOrderedQuantityRequestDTO();
        validUpdateDTO.setOrderedQuota(8);
    }

    // ============================================
    // Tests for addOrderedQuantityToPlan
    // ============================================

    @Test
    void testAddOrderedQuantityToPlan_Success() {
        // Arrange
        when(planDb.findByIdNotDeleted(testPlan.getId())).thenReturn(Optional.of(testPlan));
        when(activityDb.findById(testActivity.getId())).thenReturn(Optional.of(testActivity));
        when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(testPlan.getId())).thenReturn(0);
        when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(invocation -> {
            OrderedQuantity oq = invocation.getArgument(0);
            oq.setId(UUID.randomUUID());
            return oq;
        });
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.findByPackageIdNotDeleted(testPackage.getId())).thenReturn(Collections.singletonList(testPlan));
        when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        OrderedQuantityResponseDTO result = orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);

        // Assert
        assertNotNull(result);
        assertEquals(testActivity.getId(), result.getActivityId());
        assertEquals(testActivity.getActivityName(), result.getActivityName());
        assertEquals(5, result.getOrderedQuota());
        assertEquals(2500000L, result.getTotal()); // 500000 * 5
        assertFalse(result.getDeleted());

        // Verify plan price updated
        assertEquals(2500000L, testPlan.getPrice());

        // Verify mocks
        verify(orderedQuantityDb).save(any(OrderedQuantity.class));
        verify(planDb).save(testPlan);
        verify(packageDb).save(testPackage);
    }

    @Test
    void testAddOrderedQuantityToPlan_NullPlanId() {
        // Arrange
        validCreateDTO.setPlanId(null);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);
        });

        assertEquals("Plan ID cannot be null", exception.getMessage());
    }

    @Test
    void testAddOrderedQuantityToPlan_NullActivityId() {
        // Arrange
        validCreateDTO.setActivityId(null);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);
        });

        assertEquals("Activity ID cannot be null", exception.getMessage());
    }

    @Test
    void testAddOrderedQuantityToPlan_NullOrderedQuota() {
        // Arrange
        validCreateDTO.setOrderedQuota(null);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);
        });

        assertEquals("Ordered quota must be greater than 0", exception.getMessage());
    }

    @Test
    void testAddOrderedQuantityToPlan_ZeroOrderedQuota() {
        // Arrange
        validCreateDTO.setOrderedQuota(0);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);
        });

        assertEquals("Ordered quota must be greater than 0", exception.getMessage());
    }

    @Test
    void testAddOrderedQuantityToPlan_NegativeOrderedQuota() {
        // Arrange
        validCreateDTO.setOrderedQuota(-5);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);
        });

        assertEquals("Ordered quota must be greater than 0", exception.getMessage());
    }

    @Test
    void testAddOrderedQuantityToPlan_PlanNotFound() {
        // Arrange
        when(planDb.findByIdNotDeleted(testPlan.getId())).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);
        });

        assertThat(exception.getMessage(), containsString("Plan not found with id"));
    }

    @Test
    void testAddOrderedQuantityToPlan_PackageNull() {
        // Arrange
        testPlan.setPackageEntity(null);
        when(planDb.findByIdNotDeleted(testPlan.getId())).thenReturn(Optional.of(testPlan));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);
        });

        assertEquals("Package not found for this plan", exception.getMessage());
    }

    @Test
    void testAddOrderedQuantityToPlan_PackageNotPending() {
        // Arrange
        testPackage.setStatus("Approved");
        when(planDb.findByIdNotDeleted(testPlan.getId())).thenReturn(Optional.of(testPlan));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);
        });

        assertEquals("Can only add activities to plans in packages with status 'Pending'", exception.getMessage());
    }

    @Test
    void testAddOrderedQuantityToPlan_ActivityNotFound() {
        // Arrange
        when(planDb.findByIdNotDeleted(testPlan.getId())).thenReturn(Optional.of(testPlan));
        when(activityDb.findById(testActivity.getId())).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);
        });

        assertThat(exception.getMessage(), containsString("Activity not found with id"));
    }

    @Test
    void testAddOrderedQuantityToPlan_ActivityTypeMismatch() {
        // Arrange
        testActivity.setActivityType("Transportasi");
        when(planDb.findByIdNotDeleted(testPlan.getId())).thenReturn(Optional.of(testPlan));
        when(activityDb.findById(testActivity.getId())).thenReturn(Optional.of(testActivity));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);
        });

        assertThat(exception.getMessage(), containsString("Activity type mismatch"));
        assertThat(exception.getMessage(), containsString("Akomodasi"));
        assertThat(exception.getMessage(), containsString("Transportasi"));
    }

    @Test
    void testAddOrderedQuantityToPlan_ActivityStartDateBeforePlanStartDate() {
        // Arrange
        testActivity.setStartDate(LocalDateTime.of(2024, 1, 1, 0, 0)); // Before plan start
        when(planDb.findByIdNotDeleted(testPlan.getId())).thenReturn(Optional.of(testPlan));
        when(activityDb.findById(testActivity.getId())).thenReturn(Optional.of(testActivity));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);
        });

        assertEquals("Activity start date cannot be before plan start date", exception.getMessage());
    }

    @Test
    void testAddOrderedQuantityToPlan_ActivityEndDateAfterPlanEndDate() {
        // Arrange
        testActivity.setEndDate(LocalDateTime.of(2024, 1, 9, 0, 0)); // After plan end
        when(planDb.findByIdNotDeleted(testPlan.getId())).thenReturn(Optional.of(testPlan));
        when(activityDb.findById(testActivity.getId())).thenReturn(Optional.of(testActivity));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);
        });

        assertEquals("Activity end date cannot be after plan end date", exception.getMessage());
    }

    @Test
    void testAddOrderedQuantityToPlan_StartLocationMismatch() {
        // Arrange
        testActivity.setStartLocation("Surabaya");
        when(planDb.findByIdNotDeleted(testPlan.getId())).thenReturn(Optional.of(testPlan));
        when(activityDb.findById(testActivity.getId())).thenReturn(Optional.of(testActivity));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);
        });

        assertThat(exception.getMessage(), containsString("Start location mismatch"));
        assertThat(exception.getMessage(), containsString("Jakarta"));
        assertThat(exception.getMessage(), containsString("Surabaya"));
    }

    @Test
    void testAddOrderedQuantityToPlan_EndLocationMismatch() {
        // Arrange
        testActivity.setEndLocation("Yogyakarta");
        when(planDb.findByIdNotDeleted(testPlan.getId())).thenReturn(Optional.of(testPlan));
        when(activityDb.findById(testActivity.getId())).thenReturn(Optional.of(testActivity));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);
        });

        assertThat(exception.getMessage(), containsString("End location mismatch"));
        assertThat(exception.getMessage(), containsString("Bandung"));
        assertThat(exception.getMessage(), containsString("Yogyakarta"));
    }

    @Test
    void testAddOrderedQuantityToPlan_OrderedQuotaExceedsActivityCapacity() {
        // Arrange
        validCreateDTO.setOrderedQuota(25); // Activity capacity is 20
        when(planDb.findByIdNotDeleted(testPlan.getId())).thenReturn(Optional.of(testPlan));
        when(activityDb.findById(testActivity.getId())).thenReturn(Optional.of(testActivity));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);
        });

        assertThat(exception.getMessage(), containsString("Ordered quota (25) exceeds activity capacity (20)"));
    }

    @Test
    void testAddOrderedQuantityToPlan_TotalOrderedQuotaExceedsPackageQuota() {
        // Arrange
        validCreateDTO.setOrderedQuota(8);
        when(planDb.findByIdNotDeleted(testPlan.getId())).thenReturn(Optional.of(testPlan));
        when(activityDb.findById(testActivity.getId())).thenReturn(Optional.of(testActivity));
        when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(testPlan.getId())).thenReturn(5); // Already 5, adding 8 = 13 > 10

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);
        });

        assertThat(exception.getMessage(), containsString("Total ordered quota for this plan (13) would exceed package quota (10)"));
    }

    @Test
    void testAddOrderedQuantityToPlan_UpdatesPlanStatusToFulfilled() {
        // Arrange
        validCreateDTO.setOrderedQuota(10); // Exactly equals package quota
        when(planDb.findByIdNotDeleted(testPlan.getId())).thenReturn(Optional.of(testPlan));
        when(activityDb.findById(testActivity.getId())).thenReturn(Optional.of(testActivity));
        when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(testPlan.getId())).thenReturn(0).thenReturn(10);
        when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(invocation -> {
            OrderedQuantity oq = invocation.getArgument(0);
            oq.setId(UUID.randomUUID());
            return oq;
        });
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.findByPackageIdNotDeleted(testPackage.getId())).thenReturn(Collections.singletonList(testPlan));
        when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);

        // Assert
        assertEquals("Fulfilled", testPlan.getStatus());
    }

    @Test
    void testAddOrderedQuantityToPlan_UpdatesPlanStatusToUnfulfilled() {
        // Arrange
        validCreateDTO.setOrderedQuota(5); // Less than package quota
        when(planDb.findByIdNotDeleted(testPlan.getId())).thenReturn(Optional.of(testPlan));
        when(activityDb.findById(testActivity.getId())).thenReturn(Optional.of(testActivity));
        when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(testPlan.getId())).thenReturn(0).thenReturn(5);
        when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(invocation -> {
            OrderedQuantity oq = invocation.getArgument(0);
            oq.setId(UUID.randomUUID());
            return oq;
        });
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.findByPackageIdNotDeleted(testPackage.getId())).thenReturn(Collections.singletonList(testPlan));
        when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);

        // Assert
        assertEquals("Unfulfilled", testPlan.getStatus());
    }

    @Test
    void testAddOrderedQuantityToPlan_UpdatesPackagePrice() {
        // Arrange
        when(planDb.findByIdNotDeleted(testPlan.getId())).thenReturn(Optional.of(testPlan));
        when(activityDb.findById(testActivity.getId())).thenReturn(Optional.of(testActivity));
        when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(testPlan.getId())).thenReturn(0);
        when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(invocation -> {
            OrderedQuantity oq = invocation.getArgument(0);
            oq.setId(UUID.randomUUID());
            return oq;
        });
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.findByPackageIdNotDeleted(testPackage.getId())).thenReturn(Collections.singletonList(testPlan));
        when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);

        // Assert
        assertEquals(2500000L, testPackage.getPrice()); // Plan price = 2500000
        verify(packageDb).save(testPackage);
    }

    @Test
    void testAddOrderedQuantityToPlan_PlanPriceIsNull() {
        // Arrange
        testPlan.setPrice(null);
        when(planDb.findByIdNotDeleted(testPlan.getId())).thenReturn(Optional.of(testPlan));
        when(activityDb.findById(testActivity.getId())).thenReturn(Optional.of(testActivity));
        when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(testPlan.getId())).thenReturn(0);
        when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(invocation -> {
            OrderedQuantity oq = invocation.getArgument(0);
            oq.setId(UUID.randomUUID());
            return oq;
        });
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.findByPackageIdNotDeleted(testPackage.getId())).thenReturn(Collections.singletonList(testPlan));
        when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);

        // Assert
        assertEquals(2500000L, testPlan.getPrice()); // 0 + 2500000
    }

    // ============================================
    // Tests for updateOrderedQuantity
    // ============================================

    @Test
    void testUpdateOrderedQuantity_Success() {
        // Arrange
        validUpdateDTO.setOrderedQuota(8);
        when(orderedQuantityDb.findByIdNotDeleted(testOrderedQuantity.getId())).thenReturn(Optional.of(testOrderedQuantity));
        when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(testPlan.getId())).thenReturn(5).thenReturn(8);
        when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.findByPackageIdNotDeleted(testPackage.getId())).thenReturn(Collections.singletonList(testPlan));
        when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Set initial plan price
        testPlan.setPrice(2500000L); // 5 * 500000

        // Act
        OrderedQuantityResponseDTO result = orderedQuantityService.updateOrderedQuantity(testOrderedQuantity.getId(), validUpdateDTO);

        // Assert
        assertNotNull(result);
        assertEquals(8, result.getOrderedQuota());
        assertEquals(4000000L, result.getTotal()); // 500000 * 8
        
        // Verify plan price updated: 2500000 - 2500000 + 4000000 = 4000000
        assertEquals(4000000L, testPlan.getPrice());
    }

    @Test
    void testUpdateOrderedQuantity_OrderedQuantityNotFound() {
        // Arrange
        UUID randomId = UUID.randomUUID();
        when(orderedQuantityDb.findByIdNotDeleted(randomId)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.updateOrderedQuantity(randomId, validUpdateDTO);
        });

        assertThat(exception.getMessage(), containsString("Ordered quantity not found with id"));
    }

    @Test
    void testUpdateOrderedQuantity_PackageNotPending() {
        // Arrange
        testPackage.setStatus("Approved");
        when(orderedQuantityDb.findByIdNotDeleted(testOrderedQuantity.getId())).thenReturn(Optional.of(testOrderedQuantity));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.updateOrderedQuantity(testOrderedQuantity.getId(), validUpdateDTO);
        });

        assertEquals("Can only edit ordered quantities in packages with status 'Pending'", exception.getMessage());
    }

    @Test
    void testUpdateOrderedQuantity_NullOrderedQuota() {
        // Arrange
        validUpdateDTO.setOrderedQuota(null);
        when(orderedQuantityDb.findByIdNotDeleted(testOrderedQuantity.getId())).thenReturn(Optional.of(testOrderedQuantity));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.updateOrderedQuantity(testOrderedQuantity.getId(), validUpdateDTO);
        });

        assertEquals("Ordered quota must be greater than 0", exception.getMessage());
    }

    @Test
    void testUpdateOrderedQuantity_ZeroOrderedQuota() {
        // Arrange
        validUpdateDTO.setOrderedQuota(0);
        when(orderedQuantityDb.findByIdNotDeleted(testOrderedQuantity.getId())).thenReturn(Optional.of(testOrderedQuantity));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.updateOrderedQuantity(testOrderedQuantity.getId(), validUpdateDTO);
        });

        assertEquals("Ordered quota must be greater than 0", exception.getMessage());
    }

    @Test
    void testUpdateOrderedQuantity_NegativeOrderedQuota() {
        // Arrange
        validUpdateDTO.setOrderedQuota(-3);
        when(orderedQuantityDb.findByIdNotDeleted(testOrderedQuantity.getId())).thenReturn(Optional.of(testOrderedQuantity));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.updateOrderedQuantity(testOrderedQuantity.getId(), validUpdateDTO);
        });

        assertEquals("Ordered quota must be greater than 0", exception.getMessage());
    }

    @Test
    void testUpdateOrderedQuantity_OrderedQuotaExceedsActivityQuota() {
        // Arrange
        validUpdateDTO.setOrderedQuota(25); // Quota is 20
        when(orderedQuantityDb.findByIdNotDeleted(testOrderedQuantity.getId())).thenReturn(Optional.of(testOrderedQuantity));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.updateOrderedQuantity(testOrderedQuantity.getId(), validUpdateDTO);
        });

        assertThat(exception.getMessage(), containsString("Ordered quota (25) exceeds activity quota/capacity (20)"));
    }

    @Test
    void testUpdateOrderedQuantity_TotalExceedsPackageQuota() {
        // Arrange
        validUpdateDTO.setOrderedQuota(10);
        testPackage.setQuota(8); // Package quota is 8
        when(orderedQuantityDb.findByIdNotDeleted(testOrderedQuantity.getId())).thenReturn(Optional.of(testOrderedQuantity));
        when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(testPlan.getId())).thenReturn(5); // Current: 5, Old: 5, New: 10 => Total: 10

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.updateOrderedQuantity(testOrderedQuantity.getId(), validUpdateDTO);
        });

        assertThat(exception.getMessage(), containsString("Total ordered quota for this plan (10) would exceed package quota (8)"));
    }

    @Test
    void testUpdateOrderedQuantity_UpdatesPlanStatusToFulfilled() {
        // Arrange
        validUpdateDTO.setOrderedQuota(10); // Will match package quota
        when(orderedQuantityDb.findByIdNotDeleted(testOrderedQuantity.getId())).thenReturn(Optional.of(testOrderedQuantity));
        when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(testPlan.getId())).thenReturn(5).thenReturn(10);
        when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.findByPackageIdNotDeleted(testPackage.getId())).thenReturn(Collections.singletonList(testPlan));
        when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        testPlan.setPrice(2500000L);

        // Act
        orderedQuantityService.updateOrderedQuantity(testOrderedQuantity.getId(), validUpdateDTO);

        // Assert
        assertEquals("Fulfilled", testPlan.getStatus());
    }

    @Test
    void testUpdateOrderedQuantity_UpdatesPlanStatusToUnfulfilled() {
        // Arrange
        validUpdateDTO.setOrderedQuota(7); // Less than package quota
        when(orderedQuantityDb.findByIdNotDeleted(testOrderedQuantity.getId())).thenReturn(Optional.of(testOrderedQuantity));
        when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(testPlan.getId())).thenReturn(5).thenReturn(7);
        when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.findByPackageIdNotDeleted(testPackage.getId())).thenReturn(Collections.singletonList(testPlan));
        when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        testPlan.setPrice(2500000L);
        testPlan.setStatus("Fulfilled");

        // Act
        orderedQuantityService.updateOrderedQuantity(testOrderedQuantity.getId(), validUpdateDTO);

        // Assert
        assertEquals("Unfulfilled", testPlan.getStatus());
    }

    @Test
    void testUpdateOrderedQuantity_UpdatesPackagePrice() {
        // Arrange
        validUpdateDTO.setOrderedQuota(8);
        when(orderedQuantityDb.findByIdNotDeleted(testOrderedQuantity.getId())).thenReturn(Optional.of(testOrderedQuantity));
        when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(testPlan.getId())).thenReturn(5).thenReturn(8);
        when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.findByPackageIdNotDeleted(testPackage.getId())).thenReturn(Collections.singletonList(testPlan));
        when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        testPlan.setPrice(2500000L);

        // Act
        orderedQuantityService.updateOrderedQuantity(testOrderedQuantity.getId(), validUpdateDTO);

        // Assert
        assertEquals(4000000L, testPackage.getPrice());
        verify(packageDb).save(testPackage);
    }

    @Test
    void testUpdateOrderedQuantity_CanEditWhenPlanFulfilled() {
        // Arrange
        validUpdateDTO.setOrderedQuota(8);
        testPlan.setStatus("Fulfilled");
        when(orderedQuantityDb.findByIdNotDeleted(testOrderedQuantity.getId())).thenReturn(Optional.of(testOrderedQuantity));
        when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(testPlan.getId())).thenReturn(5).thenReturn(8);
        when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.findByPackageIdNotDeleted(testPackage.getId())).thenReturn(Collections.singletonList(testPlan));
        when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        testPlan.setPrice(2500000L);

        // Act
        OrderedQuantityResponseDTO result = orderedQuantityService.updateOrderedQuantity(testOrderedQuantity.getId(), validUpdateDTO);

        // Assert
        assertNotNull(result);
        assertEquals(8, result.getOrderedQuota());
    }

    // ============================================
    // Tests for deleteOrderedQuantity
    // ============================================

    @Test
    void testDeleteOrderedQuantity_Success() {
        // Arrange
        testPlan.setPrice(2500000L); // 5 * 500000
        when(orderedQuantityDb.findByIdNotDeleted(testOrderedQuantity.getId())).thenReturn(Optional.of(testOrderedQuantity));
        when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(testPlan.getId())).thenReturn(0);
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.findByPackageIdNotDeleted(testPackage.getId())).thenReturn(Collections.singletonList(testPlan));
        when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        orderedQuantityService.deleteOrderedQuantity(testOrderedQuantity.getId());

        // Assert
        assertTrue(testOrderedQuantity.getDeleted());
        assertEquals(0L, testPlan.getPrice()); // 2500000 - 2500000 = 0
        verify(orderedQuantityDb).save(testOrderedQuantity);
        verify(planDb).save(testPlan);
        verify(packageDb).save(testPackage);
    }

    @Test
    void testDeleteOrderedQuantity_OrderedQuantityNotFound() {
        // Arrange
        UUID randomId = UUID.randomUUID();
        when(orderedQuantityDb.findByIdNotDeleted(randomId)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.deleteOrderedQuantity(randomId);
        });

        assertThat(exception.getMessage(), containsString("Ordered quantity not found with id"));
    }

    @Test
    void testDeleteOrderedQuantity_PackageNotPending() {
        // Arrange
        testPackage.setStatus("Approved");
        when(orderedQuantityDb.findByIdNotDeleted(testOrderedQuantity.getId())).thenReturn(Optional.of(testOrderedQuantity));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.deleteOrderedQuantity(testOrderedQuantity.getId());
        });

        assertEquals("Can only delete ordered quantities in packages with status 'Pending'", exception.getMessage());
    }

    @Test
    void testDeleteOrderedQuantity_UpdatesPlanStatusToUnfulfilled() {
        // Arrange
        testPlan.setStatus("Fulfilled");
        testPlan.setPrice(2500000L);
        when(orderedQuantityDb.findByIdNotDeleted(testOrderedQuantity.getId())).thenReturn(Optional.of(testOrderedQuantity));
        when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(testPlan.getId())).thenReturn(0);
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.findByPackageIdNotDeleted(testPackage.getId())).thenReturn(Collections.singletonList(testPlan));
        when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        orderedQuantityService.deleteOrderedQuantity(testOrderedQuantity.getId());

        // Assert
        assertEquals("Unfulfilled", testPlan.getStatus());
    }

    @Test
    void testDeleteOrderedQuantity_UpdatesPackagePrice() {
        // Arrange
        testPlan.setPrice(2500000L);
        testPackage.setPrice(2500000L);
        when(orderedQuantityDb.findByIdNotDeleted(testOrderedQuantity.getId())).thenReturn(Optional.of(testOrderedQuantity));
        when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(testPlan.getId())).thenReturn(0);
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.findByPackageIdNotDeleted(testPackage.getId())).thenReturn(Collections.singletonList(testPlan));
        when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        orderedQuantityService.deleteOrderedQuantity(testOrderedQuantity.getId());

        // Assert
        assertEquals(0L, testPackage.getPrice());
        verify(packageDb).save(testPackage);
    }

    @Test
    void testDeleteOrderedQuantity_CanDeleteWhenPlanFulfilled() {
        // Arrange
        testPlan.setStatus("Fulfilled");
        testPlan.setPrice(2500000L);
        when(orderedQuantityDb.findByIdNotDeleted(testOrderedQuantity.getId())).thenReturn(Optional.of(testOrderedQuantity));
        when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(testPlan.getId())).thenReturn(0);
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.findByPackageIdNotDeleted(testPackage.getId())).thenReturn(Collections.singletonList(testPlan));
        when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act - should not throw exception
        orderedQuantityService.deleteOrderedQuantity(testOrderedQuantity.getId());

        // Assert
        assertTrue(testOrderedQuantity.getDeleted());
    }

    // ============================================
    // Tests for getOrderedActivitiesByPlan
    // ============================================

    @Test
    void testGetOrderedActivitiesByPlan_Success() {
        // Arrange
        OrderedQuantity oq1 = OrderedQuantity.builder()
                .id(UUID.randomUUID())
                .plan(testPlan)
                .activity(testActivity)
                .orderedQuota(5)
                .quota(20)
                .price(500000L)
                .startDate(testActivity.getStartDate())
                .endDate(testActivity.getEndDate())
                .deleted(false)
                .build();

        Activity activity2 = Activity.builder()
                .id("ACT-002")
                .activityName("Tour Guide")
                .activityItem("Guide")
                .capacity(15)
                .price(300000L)
                .activityType("Akomodasi")
                .startDate(LocalDateTime.of(2024, 1, 3, 0, 0))
                .endDate(LocalDateTime.of(2024, 1, 7, 0, 0))
                .startLocation("Jakarta")
                .endLocation("Bandung")
                .build();

        OrderedQuantity oq2 = OrderedQuantity.builder()
                .id(UUID.randomUUID())
                .plan(testPlan)
                .activity(activity2)
                .orderedQuota(3)
                .quota(15)
                .price(300000L)
                .startDate(activity2.getStartDate())
                .endDate(activity2.getEndDate())
                .deleted(false)
                .build();

        when(planDb.findByIdNotDeleted(testPlan.getId())).thenReturn(Optional.of(testPlan));
        when(orderedQuantityDb.findByPlanIdNotDeleted(testPlan.getId())).thenReturn(Arrays.asList(oq1, oq2));

        // Act
        List<OrderedQuantityResponseDTO> result = orderedQuantityService.getOrderedActivitiesByPlan(testPlan.getId());

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        
        OrderedQuantityResponseDTO dto1 = result.get(0);
        assertEquals("ACT-001", dto1.getActivityId());
        assertEquals("Hotel Stay", dto1.getActivityName());
        assertEquals(5, dto1.getOrderedQuota());
        assertEquals(2500000L, dto1.getTotal());

        OrderedQuantityResponseDTO dto2 = result.get(1);
        assertEquals("ACT-002", dto2.getActivityId());
        assertEquals("Tour Guide", dto2.getActivityName());
        assertEquals(3, dto2.getOrderedQuota());
        assertEquals(900000L, dto2.getTotal());
    }

    @Test
    void testGetOrderedActivitiesByPlan_PlanNotFound() {
        // Arrange
        UUID randomId = UUID.randomUUID();
        when(planDb.findByIdNotDeleted(randomId)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.getOrderedActivitiesByPlan(randomId);
        });

        assertThat(exception.getMessage(), containsString("Plan not found with id"));
    }

    @Test
    void testGetOrderedActivitiesByPlan_EmptyList() {
        // Arrange
        when(planDb.findByIdNotDeleted(testPlan.getId())).thenReturn(Optional.of(testPlan));
        when(orderedQuantityDb.findByPlanIdNotDeleted(testPlan.getId())).thenReturn(Collections.emptyList());

        // Act
        List<OrderedQuantityResponseDTO> result = orderedQuantityService.getOrderedActivitiesByPlan(testPlan.getId());

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetOrderedActivitiesByPlan_FiltersDeletedItems() {
        // Arrange
        when(planDb.findByIdNotDeleted(testPlan.getId())).thenReturn(Optional.of(testPlan));
        when(orderedQuantityDb.findByPlanIdNotDeleted(testPlan.getId())).thenReturn(Collections.singletonList(testOrderedQuantity));

        // Act
        List<OrderedQuantityResponseDTO> result = orderedQuantityService.getOrderedActivitiesByPlan(testPlan.getId());

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertFalse(result.get(0).getDeleted());
    }

    // ============================================
    // Tests for getOrderedQuantityById
    // ============================================

    @Test
    void testGetOrderedQuantityById_Success() {
        // Arrange
        when(orderedQuantityDb.findByIdNotDeleted(testOrderedQuantity.getId())).thenReturn(Optional.of(testOrderedQuantity));

        // Act
        OrderedQuantityResponseDTO result = orderedQuantityService.getOrderedQuantityById(testOrderedQuantity.getId());

        // Assert
        assertNotNull(result);
        assertEquals(testOrderedQuantity.getId(), result.getId());
        assertEquals(testActivity.getId(), result.getActivityId());
        assertEquals(testActivity.getActivityName(), result.getActivityName());
        assertEquals(5, result.getOrderedQuota());
        assertEquals(20, result.getQuota());
        assertEquals(500000L, result.getPrice());
        assertEquals(2500000L, result.getTotal());
        assertFalse(result.getDeleted());
    }

    @Test
    void testGetOrderedQuantityById_NotFound() {
        // Arrange
        UUID randomId = UUID.randomUUID();
        when(orderedQuantityDb.findByIdNotDeleted(randomId)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderedQuantityService.getOrderedQuantityById(randomId);
        });

        assertThat(exception.getMessage(), containsString("Ordered quantity not found with id"));
    }

    @Test
    void testGetOrderedQuantityById_CalculatesCorrectTotal() {
        // Arrange
        testOrderedQuantity.setOrderedQuota(10);
        testOrderedQuantity.setPrice(750000L);
        when(orderedQuantityDb.findByIdNotDeleted(testOrderedQuantity.getId())).thenReturn(Optional.of(testOrderedQuantity));

        // Act
        OrderedQuantityResponseDTO result = orderedQuantityService.getOrderedQuantityById(testOrderedQuantity.getId());

        // Assert
        assertEquals(7500000L, result.getTotal()); // 750000 * 10
    }

    // ============================================
    // Tests for Private Helper Methods (indirect testing)
    // ============================================

    @Test
    void testUpdatePlanStatus_MultiplePlansWithDifferentStatuses() {
        // Arrange
        Plan plan2 = Plan.builder()
                .id(UUID.randomUUID())
                .packageEntity(testPackage)
                .planName("Test Plan 2")
                .activityType("Transportasi")
                .price(1000000L)
                .startDate(LocalDateTime.of(2024, 1, 2, 0, 0))
                .endDate(LocalDateTime.of(2024, 1, 8, 0, 0))
                .startLocation("Jakarta")
                .endLocation("Bandung")
                .status("Unfulfilled")
                .build();

        when(planDb.findByIdNotDeleted(testPlan.getId())).thenReturn(Optional.of(testPlan));
        when(activityDb.findById(testActivity.getId())).thenReturn(Optional.of(testActivity));
        when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(testPlan.getId())).thenReturn(0).thenReturn(10);
        when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(invocation -> {
            OrderedQuantity oq = invocation.getArgument(0);
            oq.setId(UUID.randomUUID());
            return oq;
        });
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.findByPackageIdNotDeleted(testPackage.getId())).thenReturn(Arrays.asList(testPlan, plan2));
        when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

        validCreateDTO.setOrderedQuota(10);

        // Act
        orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);

        // Assert
        assertEquals("Fulfilled", testPlan.getStatus());
        // Package price should include both plans
        assertEquals(6000000L, testPackage.getPrice()); // 5000000 (plan1) + 1000000 (plan2)
    }

    @Test
    void testUpdatePackagePrice_WithMultiplePlans() {
        // Arrange
        Plan plan2 = Plan.builder()
                .id(UUID.randomUUID())
                .packageEntity(testPackage)
                .planName("Test Plan 2")
                .activityType("Transportasi")
                .price(3000000L)
                .startDate(LocalDateTime.of(2024, 1, 2, 0, 0))
                .endDate(LocalDateTime.of(2024, 1, 8, 0, 0))
                .startLocation("Jakarta")
                .endLocation("Bandung")
                .status("Unfulfilled")
                .build();

        testPlan.setPrice(2500000L);

        when(planDb.findByIdNotDeleted(testPlan.getId())).thenReturn(Optional.of(testPlan));
        when(activityDb.findById(testActivity.getId())).thenReturn(Optional.of(testActivity));
        when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(testPlan.getId())).thenReturn(0);
        when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(invocation -> {
            OrderedQuantity oq = invocation.getArgument(0);
            oq.setId(UUID.randomUUID());
            return oq;
        });
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.findByPackageIdNotDeleted(testPackage.getId())).thenReturn(Arrays.asList(testPlan, plan2));
        when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);

        // Assert
        // Package price should be sum of both plans: (2500000 + 2500000) + 3000000 = 8000000
        assertEquals(8000000L, testPackage.getPrice());
    }

    @Test
    void testUpdatePackagePrice_WithNullPlanPrice() {
        // Arrange
        testPlan.setPrice(null);
        when(planDb.findByIdNotDeleted(testPlan.getId())).thenReturn(Optional.of(testPlan));
        when(activityDb.findById(testActivity.getId())).thenReturn(Optional.of(testActivity));
        when(orderedQuantityDb.sumOrderedQuotaByPlanIdNotDeleted(testPlan.getId())).thenReturn(0);
        when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(invocation -> {
            OrderedQuantity oq = invocation.getArgument(0);
            oq.setId(UUID.randomUUID());
            return oq;
        });
        when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(planDb.findByPackageIdNotDeleted(testPackage.getId())).thenReturn(Collections.singletonList(testPlan));
        when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        orderedQuantityService.addOrderedQuantityToPlan(validCreateDTO);

        // Assert
        assertEquals(2500000L, testPackage.getPrice());
    }
}
