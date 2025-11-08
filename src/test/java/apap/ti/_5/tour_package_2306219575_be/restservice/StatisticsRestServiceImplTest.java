package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.Activity;
import apap.ti._5.tour_package_2306219575_be.model.OrderedQuantity;
import apap.ti._5.tour_package_2306219575_be.model.Plan;
import apap.ti._5.tour_package_2306219575_be.repository.OrderedQuantityDb;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.RevenueByActivityTypeResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.StatisticsResponseDTO;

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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class StatisticsRestServiceImplTest {

    @Mock
    private OrderedQuantityDb orderedQuantityDb;

    @InjectMocks
    private StatisticsRestServiceImpl statisticsService;

    private Activity akomodasiActivity1;
    private Activity akomodasiActivity2;
    private Activity transportasiActivity;
    private Activity konsumsiActivity;
    private Plan testPlan;

    @BeforeEach
    void setUp() {
        // Setup test Plan (minimal, hanya untuk relasi)
        testPlan = Plan.builder()
                .id(UUID.randomUUID())
                .planName("Test Plan")
                .build();

        // Setup Activities dengan berbagai tipe
        akomodasiActivity1 = Activity.builder()
                .id("ACT-001")
                .activityName("Hotel Stay")
                .activityType("Akomodasi")
                .price(500000L)
                .startDate(LocalDateTime.of(2024, 6, 1, 0, 0))
                .endDate(LocalDateTime.of(2024, 6, 5, 0, 0))
                .build();

        akomodasiActivity2 = Activity.builder()
                .id("ACT-002")
                .activityName("Villa Rent")
                .activityType("Akomodasi")
                .price(800000L)
                .startDate(LocalDateTime.of(2024, 6, 10, 0, 0))
                .endDate(LocalDateTime.of(2024, 6, 15, 0, 0))
                .build();

        transportasiActivity = Activity.builder()
                .id("ACT-003")
                .activityName("Bus Rental")
                .activityType("Transportasi")
                .price(300000L)
                .startDate(LocalDateTime.of(2024, 6, 1, 0, 0))
                .endDate(LocalDateTime.of(2024, 6, 2, 0, 0))
                .build();

        konsumsiActivity = Activity.builder()
                .id("ACT-004")
                .activityName("Catering")
                .activityType("Konsumsi")
                .price(200000L)
                .startDate(LocalDateTime.of(2024, 7, 1, 0, 0))
                .endDate(LocalDateTime.of(2024, 7, 3, 0, 0))
                .build();
    }

    // ============================================
    // Tests for getPotentialRevenue - No Filter
    // ============================================

    @Test
    void testGetPotentialRevenue_NoFilter_MultipleActivityTypes() {
        // Arrange
        OrderedQuantity oq1 = createOrderedQuantity(akomodasiActivity1, 10, 500000L);
        OrderedQuantity oq2 = createOrderedQuantity(akomodasiActivity2, 5, 800000L);
        OrderedQuantity oq3 = createOrderedQuantity(transportasiActivity, 8, 300000L);
        OrderedQuantity oq4 = createOrderedQuantity(konsumsiActivity, 12, 200000L);

        when(orderedQuantityDb.findAll()).thenReturn(Arrays.asList(oq1, oq2, oq3, oq4));

        // Act
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(null, null);

        // Assert
        assertNotNull(result);
        assertNull(result.getYear());
        assertNull(result.getMonth());
        
        // Total revenue: (500000*10) + (800000*5) + (300000*8) + (200000*12) = 5000000 + 4000000 + 2400000 + 2400000 = 13800000
        assertEquals(13800000L, result.getTotalRevenue());
        
        List<RevenueByActivityTypeResponseDTO> revenueList = result.getRevenueByActivityType();
        assertEquals(3, revenueList.size());
        
        // Check sorting (descending by revenue)
        assertEquals("Akomodasi", revenueList.get(0).getActivityType());
        assertEquals(9000000L, revenueList.get(0).getTotalRevenue()); // 5000000 + 4000000
        
        assertEquals("Konsumsi", revenueList.get(1).getActivityType());
        assertEquals(2400000L, revenueList.get(1).getTotalRevenue());
        
        assertEquals("Transportasi", revenueList.get(2).getActivityType());
        assertEquals(2400000L, revenueList.get(2).getTotalRevenue());
    }

    @Test
    void testGetPotentialRevenue_NoFilter_SingleActivityType() {
        // Arrange
        OrderedQuantity oq1 = createOrderedQuantity(akomodasiActivity1, 10, 500000L);
        OrderedQuantity oq2 = createOrderedQuantity(akomodasiActivity2, 5, 800000L);

        when(orderedQuantityDb.findAll()).thenReturn(Arrays.asList(oq1, oq2));

        // Act
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(null, null);

        // Assert
        assertNotNull(result);
        assertEquals(9000000L, result.getTotalRevenue());
        
        List<RevenueByActivityTypeResponseDTO> revenueList = result.getRevenueByActivityType();
        assertEquals(1, revenueList.size());
        assertEquals("Akomodasi", revenueList.get(0).getActivityType());
        assertEquals(9000000L, revenueList.get(0).getTotalRevenue());
    }

    @Test
    void testGetPotentialRevenue_NoFilter_EmptyData() {
        // Arrange
        when(orderedQuantityDb.findAll()).thenReturn(Collections.emptyList());

        // Act
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(null, null);

        // Assert
        assertNotNull(result);
        assertEquals(0L, result.getTotalRevenue());
        assertTrue(result.getRevenueByActivityType().isEmpty());
    }

    @Test
    void testGetPotentialRevenue_NoFilter_FiltersDeletedItems() {
        // Arrange
        OrderedQuantity oq1 = createOrderedQuantity(akomodasiActivity1, 10, 500000L);
        OrderedQuantity oq2 = createOrderedQuantity(akomodasiActivity2, 5, 800000L);
        oq2.setDeleted(true); // This should be filtered out

        when(orderedQuantityDb.findAll()).thenReturn(Arrays.asList(oq1, oq2));

        // Act
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(null, null);

        // Assert
        assertNotNull(result);
        assertEquals(5000000L, result.getTotalRevenue()); // Only oq1 counted
        
        List<RevenueByActivityTypeResponseDTO> revenueList = result.getRevenueByActivityType();
        assertEquals(1, revenueList.size());
        assertEquals(5000000L, revenueList.get(0).getTotalRevenue());
    }

    @Test
    void testGetPotentialRevenue_NoFilter_AllDeleted() {
        // Arrange
        OrderedQuantity oq1 = createOrderedQuantity(akomodasiActivity1, 10, 500000L);
        oq1.setDeleted(true);
        OrderedQuantity oq2 = createOrderedQuantity(transportasiActivity, 5, 300000L);
        oq2.setDeleted(true);

        when(orderedQuantityDb.findAll()).thenReturn(Arrays.asList(oq1, oq2));

        // Act
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(null, null);

        // Assert
        assertNotNull(result);
        assertEquals(0L, result.getTotalRevenue());
        assertTrue(result.getRevenueByActivityType().isEmpty());
    }

    // ============================================
    // Tests for getPotentialRevenue - Year Filter Only
    // ============================================

    @Test
    void testGetPotentialRevenue_YearFilter_MatchingYear() {
        // Arrange
        OrderedQuantity oq1 = createOrderedQuantity(akomodasiActivity1, 10, 500000L);
        OrderedQuantity oq2 = createOrderedQuantity(konsumsiActivity, 5, 200000L);

        when(orderedQuantityDb.findAll()).thenReturn(Arrays.asList(oq1, oq2));

        // Act
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2024, null);

        // Assert
        assertNotNull(result);
        assertEquals(2024, result.getYear());
        assertNull(result.getMonth());
        assertEquals(6000000L, result.getTotalRevenue()); // Both in 2024
        assertEquals(2, result.getRevenueByActivityType().size());
    }

    @Test
    void testGetPotentialRevenue_YearFilter_NoMatch() {
        // Arrange
        OrderedQuantity oq1 = createOrderedQuantity(akomodasiActivity1, 10, 500000L); // 2024

        when(orderedQuantityDb.findAll()).thenReturn(Collections.singletonList(oq1));

        // Act
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2025, null);

        // Assert
        assertNotNull(result);
        assertEquals(2025, result.getYear());
        assertEquals(0L, result.getTotalRevenue()); // No activities in 2025
        assertTrue(result.getRevenueByActivityType().isEmpty());
    }

    @Test
    void testGetPotentialRevenue_YearFilter_SpansMultipleYears() {
        // Arrange - Activity that spans from 2024 to 2025
        Activity spanningActivity = Activity.builder()
                .id("ACT-SPAN")
                .activityName("Long Stay")
                .activityType("Akomodasi")
                .price(1000000L)
                .startDate(LocalDateTime.of(2024, 12, 20, 0, 0))
                .endDate(LocalDateTime.of(2025, 1, 10, 0, 0))
                .build();

        OrderedQuantity oq1 = createOrderedQuantity(spanningActivity, 5, 1000000L);

        when(orderedQuantityDb.findAll()).thenReturn(Collections.singletonList(oq1));

        // Act - Filter by 2024
        StatisticsResponseDTO result2024 = statisticsService.getPotentialRevenue(2024, null);

        // Assert
        assertEquals(5000000L, result2024.getTotalRevenue()); // Should be included in 2024

        // Act - Filter by 2025
        StatisticsResponseDTO result2025 = statisticsService.getPotentialRevenue(2025, null);

        // Assert
        assertEquals(5000000L, result2025.getTotalRevenue()); // Should be included in 2025 too
    }

    @Test
    void testGetPotentialRevenue_YearFilter_BeforeActivityYear() {
        // Arrange
        OrderedQuantity oq1 = createOrderedQuantity(akomodasiActivity1, 10, 500000L); // June 2024

        when(orderedQuantityDb.findAll()).thenReturn(Collections.singletonList(oq1));

        // Act
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2023, null);

        // Assert
        assertEquals(0L, result.getTotalRevenue()); // 2023 is before 2024
    }

    @Test
    void testGetPotentialRevenue_YearFilter_AfterActivityYear() {
        // Arrange
        OrderedQuantity oq1 = createOrderedQuantity(akomodasiActivity1, 10, 500000L); // June 2024

        when(orderedQuantityDb.findAll()).thenReturn(Collections.singletonList(oq1));

        // Act
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2025, null);

        // Assert
        assertEquals(0L, result.getTotalRevenue()); // 2025 is after 2024
    }

    // ============================================
    // Tests for getPotentialRevenue - Year+Month Filter
    // ============================================

    @Test
    void testGetPotentialRevenue_YearMonthFilter_ExactMatch() {
        // Arrange
        OrderedQuantity oq1 = createOrderedQuantity(akomodasiActivity1, 10, 500000L); // June 2024
        OrderedQuantity oq2 = createOrderedQuantity(konsumsiActivity, 5, 200000L); // July 2024

        when(orderedQuantityDb.findAll()).thenReturn(Arrays.asList(oq1, oq2));

        // Act - Filter by June 2024
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2024, 6);

        // Assert
        assertNotNull(result);
        assertEquals(2024, result.getYear());
        assertEquals(6, result.getMonth());
        assertEquals(5000000L, result.getTotalRevenue()); // Only June activity
        assertEquals(1, result.getRevenueByActivityType().size());
        assertEquals("Akomodasi", result.getRevenueByActivityType().get(0).getActivityType());
    }

    @Test
    void testGetPotentialRevenue_YearMonthFilter_MultipleInSameMonth() {
        // Arrange
        OrderedQuantity oq1 = createOrderedQuantity(akomodasiActivity1, 10, 500000L); // June 1-5, 2024
        OrderedQuantity oq2 = createOrderedQuantity(akomodasiActivity2, 5, 800000L); // June 10-15, 2024

        when(orderedQuantityDb.findAll()).thenReturn(Arrays.asList(oq1, oq2));

        // Act - Filter by June 2024
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2024, 6);

        // Assert
        assertEquals(9000000L, result.getTotalRevenue()); // Both counted
        assertEquals(1, result.getRevenueByActivityType().size());
    }

    @Test
    void testGetPotentialRevenue_YearMonthFilter_NoMatch() {
        // Arrange
        OrderedQuantity oq1 = createOrderedQuantity(akomodasiActivity1, 10, 500000L); // June 2024

        when(orderedQuantityDb.findAll()).thenReturn(Collections.singletonList(oq1));

        // Act - Filter by August 2024
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2024, 8);

        // Assert
        assertEquals(0L, result.getTotalRevenue());
        assertTrue(result.getRevenueByActivityType().isEmpty());
    }

    @Test
    void testGetPotentialRevenue_YearMonthFilter_SpansMultipleMonths() {
        // Arrange - Activity that spans June to July
        Activity spanningActivity = Activity.builder()
                .id("ACT-SPAN")
                .activityName("Long Tour")
                .activityType("Transportasi")
                .price(1000000L)
                .startDate(LocalDateTime.of(2024, 6, 25, 0, 0))
                .endDate(LocalDateTime.of(2024, 7, 5, 0, 0))
                .build();

        OrderedQuantity oq1 = createOrderedQuantity(spanningActivity, 5, 1000000L);

        when(orderedQuantityDb.findAll()).thenReturn(Collections.singletonList(oq1));

        // Act - Filter by June 2024
        StatisticsResponseDTO resultJune = statisticsService.getPotentialRevenue(2024, 6);

        // Assert
        assertEquals(5000000L, resultJune.getTotalRevenue()); // Should be included in June

        // Act - Filter by July 2024
        StatisticsResponseDTO resultJuly = statisticsService.getPotentialRevenue(2024, 7);

        // Assert
        assertEquals(5000000L, resultJuly.getTotalRevenue()); // Should be included in July too
    }

    @Test
    void testGetPotentialRevenue_YearMonthFilter_BeforeActivityMonth() {
        // Arrange
        OrderedQuantity oq1 = createOrderedQuantity(akomodasiActivity1, 10, 500000L); // June 2024

        when(orderedQuantityDb.findAll()).thenReturn(Collections.singletonList(oq1));

        // Act - Filter by May 2024
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2024, 5);

        // Assert
        assertEquals(0L, result.getTotalRevenue());
    }

    @Test
    void testGetPotentialRevenue_YearMonthFilter_AfterActivityMonth() {
        // Arrange
        OrderedQuantity oq1 = createOrderedQuantity(akomodasiActivity1, 10, 500000L); // June 2024

        when(orderedQuantityDb.findAll()).thenReturn(Collections.singletonList(oq1));

        // Act - Filter by July 2024
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2024, 7);

        // Assert
        assertEquals(0L, result.getTotalRevenue());
    }

    @Test
    void testGetPotentialRevenue_YearMonthFilter_WrongYear() {
        // Arrange
        OrderedQuantity oq1 = createOrderedQuantity(akomodasiActivity1, 10, 500000L); // June 2024

        when(orderedQuantityDb.findAll()).thenReturn(Collections.singletonList(oq1));

        // Act - Filter by June 2025
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2025, 6);

        // Assert
        assertEquals(0L, result.getTotalRevenue());
    }

    // ============================================
    // Tests for Sorting and Grouping
    // ============================================

    @Test
    void testGetPotentialRevenue_SortsByRevenueDescending() {
        // Arrange - Create activities with different revenues
        OrderedQuantity oq1 = createOrderedQuantity(akomodasiActivity1, 5, 500000L); // 2500000
        OrderedQuantity oq2 = createOrderedQuantity(transportasiActivity, 20, 300000L); // 6000000 (highest)
        OrderedQuantity oq3 = createOrderedQuantity(konsumsiActivity, 10, 200000L); // 2000000

        when(orderedQuantityDb.findAll()).thenReturn(Arrays.asList(oq1, oq2, oq3));

        // Act
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(null, null);

        // Assert
        List<RevenueByActivityTypeResponseDTO> revenueList = result.getRevenueByActivityType();
        assertEquals(3, revenueList.size());
        
        // Check descending order
        assertEquals("Transportasi", revenueList.get(0).getActivityType());
        assertEquals(6000000L, revenueList.get(0).getTotalRevenue());
        
        assertEquals("Akomodasi", revenueList.get(1).getActivityType());
        assertEquals(2500000L, revenueList.get(1).getTotalRevenue());
        
        assertEquals("Konsumsi", revenueList.get(2).getActivityType());
        assertEquals(2000000L, revenueList.get(2).getTotalRevenue());
    }

    @Test
    void testGetPotentialRevenue_GroupsSameActivityType() {
        // Arrange - Multiple activities of same type
        OrderedQuantity oq1 = createOrderedQuantity(akomodasiActivity1, 10, 500000L); // 5000000
        OrderedQuantity oq2 = createOrderedQuantity(akomodasiActivity2, 5, 800000L);  // 4000000
        
        Activity akomodasi3 = Activity.builder()
                .id("ACT-005")
                .activityName("Resort")
                .activityType("Akomodasi")
                .price(1000000L)
                .startDate(LocalDateTime.of(2024, 6, 20, 0, 0))
                .endDate(LocalDateTime.of(2024, 6, 25, 0, 0))
                .build();
        OrderedQuantity oq3 = createOrderedQuantity(akomodasi3, 3, 1000000L); // 3000000

        when(orderedQuantityDb.findAll()).thenReturn(Arrays.asList(oq1, oq2, oq3));

        // Act
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(null, null);

        // Assert
        assertEquals(12000000L, result.getTotalRevenue()); // 5000000 + 4000000 + 3000000
        
        List<RevenueByActivityTypeResponseDTO> revenueList = result.getRevenueByActivityType();
        assertEquals(1, revenueList.size()); // All grouped under "Akomodasi"
        assertEquals("Akomodasi", revenueList.get(0).getActivityType());
        assertEquals(12000000L, revenueList.get(0).getTotalRevenue());
    }

    @Test
    void testGetPotentialRevenue_SortsEqualRevenuesConsistently() {
        // Arrange - Two activity types with equal revenue
        OrderedQuantity oq1 = createOrderedQuantity(transportasiActivity, 10, 300000L); // 3000000
        OrderedQuantity oq2 = createOrderedQuantity(konsumsiActivity, 15, 200000L); // 3000000

        when(orderedQuantityDb.findAll()).thenReturn(Arrays.asList(oq1, oq2));

        // Act
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(null, null);

        // Assert
        assertEquals(6000000L, result.getTotalRevenue());
        List<RevenueByActivityTypeResponseDTO> revenueList = result.getRevenueByActivityType();
        assertEquals(2, revenueList.size());
        
        // Both should have same revenue
        assertEquals(3000000L, revenueList.get(0).getTotalRevenue());
        assertEquals(3000000L, revenueList.get(1).getTotalRevenue());
    }

    // ============================================
    // Tests for Edge Cases and Calculations
    // ============================================

    @Test
    void testGetPotentialRevenue_ZeroOrderedQuota() {
        // Arrange
        OrderedQuantity oq1 = createOrderedQuantity(akomodasiActivity1, 0, 500000L); // 0 revenue

        when(orderedQuantityDb.findAll()).thenReturn(Collections.singletonList(oq1));

        // Act
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(null, null);

        // Assert
        assertEquals(0L, result.getTotalRevenue());
        
        // Should still appear in list but with 0 revenue
        List<RevenueByActivityTypeResponseDTO> revenueList = result.getRevenueByActivityType();
        assertEquals(1, revenueList.size());
        assertEquals("Akomodasi", revenueList.get(0).getActivityType());
        assertEquals(0L, revenueList.get(0).getTotalRevenue());
    }

    @Test
    void testGetPotentialRevenue_ZeroPrice() {
        // Arrange
        OrderedQuantity oq1 = createOrderedQuantity(akomodasiActivity1, 10, 0L); // 0 revenue

        when(orderedQuantityDb.findAll()).thenReturn(Collections.singletonList(oq1));

        // Act
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(null, null);

        // Assert
        assertEquals(0L, result.getTotalRevenue());
    }

    @Test
    void testGetPotentialRevenue_LargeNumbers() {
        // Arrange
        OrderedQuantity oq1 = createOrderedQuantity(akomodasiActivity1, 1000, 10000000L); // 10 billion

        when(orderedQuantityDb.findAll()).thenReturn(Collections.singletonList(oq1));

        // Act
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(null, null);

        // Assert
        assertEquals(10000000000L, result.getTotalRevenue());
    }

    @Test
    void testGetPotentialRevenue_MonthBoundaries_StartOfMonth() {
        // Arrange - Activity starts on first day of month
        Activity activity = Activity.builder()
                .id("ACT-BOUNDARY")
                .activityName("Month Start")
                .activityType("Akomodasi")
                .price(500000L)
                .startDate(LocalDateTime.of(2024, 6, 1, 0, 0))
                .endDate(LocalDateTime.of(2024, 6, 2, 0, 0))
                .build();

        OrderedQuantity oq1 = createOrderedQuantity(activity, 5, 500000L);

        when(orderedQuantityDb.findAll()).thenReturn(Collections.singletonList(oq1));

        // Act
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2024, 6);

        // Assert
        assertEquals(2500000L, result.getTotalRevenue());
    }

    @Test
    void testGetPotentialRevenue_MonthBoundaries_EndOfMonth() {
        // Arrange - Activity ends on last day of month
        Activity activity = Activity.builder()
                .id("ACT-BOUNDARY")
                .activityName("Month End")
                .activityType("Akomodasi")
                .price(500000L)
                .startDate(LocalDateTime.of(2024, 6, 29, 0, 0))
                .endDate(LocalDateTime.of(2024, 6, 30, 23, 59))
                .build();

        OrderedQuantity oq1 = createOrderedQuantity(activity, 5, 500000L);

        when(orderedQuantityDb.findAll()).thenReturn(Collections.singletonList(oq1));

        // Act
        StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2024, 6);

        // Assert
        assertEquals(2500000L, result.getTotalRevenue());
    }

    @Test
    void testGetPotentialRevenue_ComplexScenario() {
        // Arrange - Complex real-world scenario
        // June 2024: 2 Akomodasi, 1 Transportasi
        // July 2024: 1 Konsumsi
        // 1 Spanning June-July: Akomodasi
        // 1 Deleted: Transportasi
        
        OrderedQuantity oq1 = createOrderedQuantity(akomodasiActivity1, 10, 500000L); // June, 5000000
        OrderedQuantity oq2 = createOrderedQuantity(akomodasiActivity2, 5, 800000L); // June, 4000000
        OrderedQuantity oq3 = createOrderedQuantity(transportasiActivity, 8, 300000L); // June, 2400000
        OrderedQuantity oq4 = createOrderedQuantity(konsumsiActivity, 12, 200000L); // July, 2400000
        
        Activity spanningActivity = Activity.builder()
                .id("ACT-SPAN")
                .activityName("Long Stay")
                .activityType("Akomodasi")
                .price(1000000L)
                .startDate(LocalDateTime.of(2024, 6, 28, 0, 0))
                .endDate(LocalDateTime.of(2024, 7, 2, 0, 0))
                .build();
        OrderedQuantity oq5 = createOrderedQuantity(spanningActivity, 3, 1000000L); // June-July, 3000000
        
        Activity deletedActivity = Activity.builder()
                .id("ACT-DEL")
                .activityName("Deleted")
                .activityType("Transportasi")
                .price(500000L)
                .startDate(LocalDateTime.of(2024, 6, 1, 0, 0))
                .endDate(LocalDateTime.of(2024, 6, 2, 0, 0))
                .build();
        OrderedQuantity oq6 = createOrderedQuantity(deletedActivity, 10, 500000L);
        oq6.setDeleted(true); // Should be filtered out

        when(orderedQuantityDb.findAll()).thenReturn(Arrays.asList(oq1, oq2, oq3, oq4, oq5, oq6));

        // Act & Assert - No filter
        StatisticsResponseDTO resultAll = statisticsService.getPotentialRevenue(null, null);
        assertEquals(16800000L, resultAll.getTotalRevenue()); // All except deleted
        assertEquals(3, resultAll.getRevenueByActivityType().size());

        // Act & Assert - June 2024
        StatisticsResponseDTO resultJune = statisticsService.getPotentialRevenue(2024, 6);
        assertEquals(14400000L, resultJune.getTotalRevenue()); // oq1+oq2+oq3+oq5, excluding oq4(July) and oq6(deleted)
        assertEquals(2, resultJune.getRevenueByActivityType().size());
        
        // Act & Assert - July 2024
        StatisticsResponseDTO resultJuly = statisticsService.getPotentialRevenue(2024, 7);
        assertEquals(5400000L, resultJuly.getTotalRevenue()); // oq4+oq5
        assertEquals(2, resultJuly.getRevenueByActivityType().size());
    }

    // ============================================
    // Helper Methods
    // ============================================

    private OrderedQuantity createOrderedQuantity(Activity activity, int orderedQuota, Long price) {
        return OrderedQuantity.builder()
                .id(UUID.randomUUID())
                .plan(testPlan)
                .activity(activity)
                .orderedQuota(orderedQuota)
                .price(price)
                .startDate(activity.getStartDate())
                .endDate(activity.getEndDate())
                .deleted(false)
                .build();
    }
}
