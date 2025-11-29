package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.Activity;
import apap.ti._5.tour_package_2306219575_be.model.OrderedQuantity;
import apap.ti._5.tour_package_2306219575_be.model.Plan;
import apap.ti._5.tour_package_2306219575_be.repository.OrderedQuantityDb;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.MonthlyRevenueResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.RevenueByActivityTypeResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.StatisticsResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.YearlyRevenueResponseDTO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatisticsRestServiceImplTest {

    @Mock
    private OrderedQuantityDb orderedQuantityDb;

    @InjectMocks
    private StatisticsRestServiceImpl statisticsService;

    private OrderedQuantity orderedQuantity1;
    private OrderedQuantity orderedQuantity2;
    private OrderedQuantity orderedQuantity3;
    private OrderedQuantity orderedQuantity4;
    private OrderedQuantity orderedQuantity5;
    private Plan fulfilledPlan;
    private Plan pendingPlan;
    private Activity flightActivity;
    private Activity accommodationActivity;
    private Activity vehicleRentalActivity;

    @BeforeEach
    void setUp() {
        // Setup Plan entities
        fulfilledPlan = Plan.builder()
                .id(UUID.randomUUID())
                .planName("Fulfilled Plan")
                .status("Fulfilled")
                .activityType("Flight")
                .price(1000000L)
                .startDate(LocalDateTime.of(2024, 1, 1, 10, 0))
                .endDate(LocalDateTime.of(2024, 1, 10, 10, 0))
                .startLocation("Jakarta")
                .endLocation("Bali")
                .build();

        pendingPlan = Plan.builder()
                .id(UUID.randomUUID())
                .planName("Pending Plan")
                .status("Pending")
                .activityType("Flight")
                .price(500000L)
                .startDate(LocalDateTime.of(2024, 2, 1, 10, 0))
                .endDate(LocalDateTime.of(2024, 2, 10, 10, 0))
                .startLocation("Jakarta")
                .endLocation("Surabaya")
                .build();

        // Setup Activity entities
        flightActivity = Activity.builder()
                .id("FLIGHT-001")
                .activityName("Garuda Indonesia")
                .activityItem("Flight Ticket")
                .capacity(100)
                .price(2000000L)
                .activityType("Flight")
                .startDate(LocalDateTime.of(2024, 1, 5, 8, 0))
                .endDate(LocalDateTime.of(2024, 1, 5, 10, 0))
                .startLocation("Jakarta")
                .endLocation("Bali")
                .createdBy(UUID.randomUUID())
                .isDeleted(false)
                .build();

        accommodationActivity = Activity.builder()
                .id("ACCOM-001")
                .activityName("Grand Hotel")
                .activityItem("Room")
                .capacity(50)
                .price(1500000L)
                .activityType("Accommodation")
                .startDate(LocalDateTime.of(2024, 1, 5, 14, 0))
                .endDate(LocalDateTime.of(2024, 1, 7, 12, 0))
                .startLocation("Bali")
                .endLocation("Bali")
                .createdBy(UUID.randomUUID())
                .isDeleted(false)
                .build();

        vehicleRentalActivity = Activity.builder()
                .id("VEHICLE-001")
                .activityName("Toyota Avanza")
                .activityItem("Car Rental")
                .capacity(20)
                .price(500000L)
                .activityType("Vehicle Rental")
                .startDate(LocalDateTime.of(2024, 2, 1, 9, 0))
                .endDate(LocalDateTime.of(2024, 2, 5, 9, 0))
                .startLocation("Jakarta")
                .endLocation("Bandung")
                .createdBy(UUID.randomUUID())
                .isDeleted(false)
                .build();

        // Setup OrderedQuantity entities
        orderedQuantity1 = OrderedQuantity.builder()
                .id(UUID.randomUUID())
                .plan(fulfilledPlan)
                .activity(flightActivity)
                .orderedQuota(2)
                .quota(100)
                .price(2000000L)
                .startDate(LocalDateTime.of(2024, 1, 5, 8, 0))
                .endDate(LocalDateTime.of(2024, 1, 5, 10, 0))
                .deleted(false)
                .build();

        orderedQuantity2 = OrderedQuantity.builder()
                .id(UUID.randomUUID())
                .plan(fulfilledPlan)
                .activity(accommodationActivity)
                .orderedQuota(1)
                .quota(50)
                .price(1500000L)
                .startDate(LocalDateTime.of(2024, 1, 5, 14, 0))
                .endDate(LocalDateTime.of(2024, 1, 7, 12, 0))
                .deleted(false)
                .build();

        orderedQuantity3 = OrderedQuantity.builder()
                .id(UUID.randomUUID())
                .plan(fulfilledPlan)
                .activity(vehicleRentalActivity)
                .orderedQuota(1)
                .quota(20)
                .price(500000L)
                .startDate(LocalDateTime.of(2024, 2, 1, 9, 0))
                .endDate(LocalDateTime.of(2024, 2, 5, 9, 0))
                .deleted(false)
                .build();

        // Deleted OrderedQuantity
        orderedQuantity4 = OrderedQuantity.builder()
                .id(UUID.randomUUID())
                .plan(fulfilledPlan)
                .activity(flightActivity)
                .orderedQuota(3)
                .quota(100)
                .price(2000000L)
                .startDate(LocalDateTime.of(2024, 3, 1, 8, 0))
                .endDate(LocalDateTime.of(2024, 3, 1, 10, 0))
                .deleted(true) // Soft deleted
                .build();

        // OrderedQuantity with Pending plan
        orderedQuantity5 = OrderedQuantity.builder()
                .id(UUID.randomUUID())
                .plan(pendingPlan)
                .activity(flightActivity)
                .orderedQuota(1)
                .quota(100)
                .price(2000000L)
                .startDate(LocalDateTime.of(2024, 4, 1, 8, 0))
                .endDate(LocalDateTime.of(2024, 4, 1, 10, 0))
                .deleted(false)
                .build();
    }

    @Nested
    @DisplayName("getPotentialRevenue Tests")
    class GetPotentialRevenueTests {

        @Test
        @DisplayName("Should throw IllegalArgumentException when year is null")
        void testGetPotentialRevenueWithNullYear() {
            // Act & Assert
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                    statisticsService.getPotentialRevenue(null, null));
            assertEquals("Year parameter is required", exception.getMessage());
        }

        @Test
        @DisplayName("Should return yearly revenue with all activity types when month is not provided")
        void testGetPotentialRevenueWithYearOnly() {
            // Arrange
            List<OrderedQuantity> orderedQuantities = List.of(orderedQuantity1, orderedQuantity2, orderedQuantity3);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act
            StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2024, null);

            // Assert
            assertNotNull(result);
            assertEquals(2024, result.getYear());
            assertNull(result.getMonth());
            assertEquals(3, result.getRevenueByActivityType().size());
            
            // Flight: 2 * 2000000 = 4000000
            // Accommodation: 1 * 1500000 = 1500000
            // Vehicle Rental: 1 * 500000 = 500000
            // Total: 6000000
            assertEquals(6000000L, result.getTotalRevenue());

            // Verify sorted by revenue (descending)
            List<RevenueByActivityTypeResponseDTO> revenueList = result.getRevenueByActivityType();
            assertTrue(revenueList.get(0).getTotalRevenue() >= revenueList.get(1).getTotalRevenue());
            assertTrue(revenueList.get(1).getTotalRevenue() >= revenueList.get(2).getTotalRevenue());

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should return monthly revenue with activity type breakdown when month is provided")
        void testGetPotentialRevenueWithYearAndMonth() {
            // Arrange
            List<OrderedQuantity> orderedQuantities = List.of(orderedQuantity1, orderedQuantity2, orderedQuantity3);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act - January 2024
            StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2024, 1);

            // Assert
            assertNotNull(result);
            assertEquals(2024, result.getYear());
            assertEquals(1, result.getMonth());
            assertEquals(3, result.getRevenueByActivityType().size());
            
            // January has orderedQuantity1 (Flight) and orderedQuantity2 (Accommodation)
            // Flight: 2 * 2000000 = 4000000
            // Accommodation: 1 * 1500000 = 1500000
            // Vehicle Rental: 0 (not in January)
            // Total: 5500000
            assertEquals(5500000L, result.getTotalRevenue());

            // Verify all activity types present
            assertTrue(result.getRevenueByActivityType().stream()
                    .anyMatch(r -> "Flight".equals(r.getActivityType())));
            assertTrue(result.getRevenueByActivityType().stream()
                    .anyMatch(r -> "Accommodation".equals(r.getActivityType())));
            assertTrue(result.getRevenueByActivityType().stream()
                    .anyMatch(r -> "Vehicle Rental".equals(r.getActivityType())));

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should exclude deleted OrderedQuantity from revenue calculation")
        void testGetPotentialRevenueExcludesDeletedOrders() {
            // Arrange - Include deleted order
            List<OrderedQuantity> orderedQuantities = List.of(orderedQuantity1, orderedQuantity4);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act
            StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2024, null);

            // Assert
            assertNotNull(result);
            // Only orderedQuantity1 should be counted (orderedQuantity4 is deleted)
            assertEquals(4000000L, result.getTotalRevenue()); // 2 * 2000000

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should exclude non-fulfilled plans from revenue calculation")
        void testGetPotentialRevenueExcludesNonFulfilledPlans() {
            // Arrange - Include order with Pending plan
            List<OrderedQuantity> orderedQuantities = List.of(orderedQuantity1, orderedQuantity5);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act
            StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2024, null);

            // Assert
            assertNotNull(result);
            // Only orderedQuantity1 should be counted (orderedQuantity5 has Pending plan)
            assertEquals(4000000L, result.getTotalRevenue()); // 2 * 2000000

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should return zero revenue when no orders match criteria")
        void testGetPotentialRevenueWithNoMatchingOrders() {
            // Arrange
            List<OrderedQuantity> orderedQuantities = List.of(orderedQuantity1);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act - Query for year 2025 (no orders in 2025)
            StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2025, null);

            // Assert
            assertNotNull(result);
            assertEquals(2025, result.getYear());
            assertNull(result.getMonth());
            assertEquals(0L, result.getTotalRevenue());
            assertEquals(3, result.getRevenueByActivityType().size()); // All 3 types with 0 revenue

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should return zero revenue for month with no orders")
        void testGetPotentialRevenueWithNoOrdersInMonth() {
            // Arrange
            List<OrderedQuantity> orderedQuantities = List.of(orderedQuantity1);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act - Query for December 2024 (no orders in December)
            StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2024, 12);

            // Assert
            assertNotNull(result);
            assertEquals(2024, result.getYear());
            assertEquals(12, result.getMonth());
            assertEquals(0L, result.getTotalRevenue());
            assertEquals(3, result.getRevenueByActivityType().size()); // All 3 types with 0 revenue

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should handle empty OrderedQuantity list")
        void testGetPotentialRevenueWithEmptyList() {
            // Arrange
            when(orderedQuantityDb.findAll()).thenReturn(new ArrayList<>());

            // Act
            StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2024, null);

            // Assert
            assertNotNull(result);
            assertEquals(2024, result.getYear());
            assertEquals(0L, result.getTotalRevenue());
            assertEquals(3, result.getRevenueByActivityType().size());

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should calculate revenue for specific month correctly")
        void testGetPotentialRevenueForFebruary() {
            // Arrange
            List<OrderedQuantity> orderedQuantities = List.of(orderedQuantity1, orderedQuantity2, orderedQuantity3);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act - February 2024
            StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2024, 2);

            // Assert
            assertNotNull(result);
            assertEquals(2024, result.getYear());
            assertEquals(2, result.getMonth());
            
            // February has only orderedQuantity3 (Vehicle Rental)
            // Vehicle Rental: 1 * 500000 = 500000
            assertEquals(500000L, result.getTotalRevenue());

            // Check Vehicle Rental has non-zero revenue
            assertTrue(result.getRevenueByActivityType().stream()
                    .anyMatch(r -> "Vehicle Rental".equals(r.getActivityType()) && r.getTotalRevenue() == 500000L));

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should handle OrderedQuantity spanning multiple years")
        void testGetPotentialRevenueWithMultiYearOrder() {
            // Arrange
            OrderedQuantity multiYearOrder = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(fulfilledPlan)
                    .activity(flightActivity)
                    .orderedQuota(1)
                    .quota(100)
                    .price(3000000L)
                    .startDate(LocalDateTime.of(2023, 12, 25, 8, 0))
                    .endDate(LocalDateTime.of(2024, 1, 5, 10, 0))
                    .deleted(false)
                    .build();
            
            List<OrderedQuantity> orderedQuantities = List.of(multiYearOrder);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act - Query for 2024
            StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2024, null);

            // Assert
            assertNotNull(result);
            assertEquals(2024, result.getYear());
            assertEquals(3000000L, result.getTotalRevenue()); // Order overlaps with 2024

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should handle OrderedQuantity spanning multiple months")
        void testGetPotentialRevenueWithMultiMonthOrder() {
            // Arrange
            OrderedQuantity multiMonthOrder = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(fulfilledPlan)
                    .activity(accommodationActivity)
                    .orderedQuota(2)
                    .quota(50)
                    .price(2500000L)
                    .startDate(LocalDateTime.of(2024, 1, 28, 14, 0))
                    .endDate(LocalDateTime.of(2024, 2, 3, 12, 0))
                    .deleted(false)
                    .build();
            
            List<OrderedQuantity> orderedQuantities = List.of(multiMonthOrder);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act - Query for January 2024
            StatisticsResponseDTO result1 = statisticsService.getPotentialRevenue(2024, 1);
            
            // Act - Query for February 2024
            StatisticsResponseDTO result2 = statisticsService.getPotentialRevenue(2024, 2);

            // Assert - Should be included in both months
            assertEquals(5000000L, result1.getTotalRevenue()); // 2 * 2500000
            assertEquals(5000000L, result2.getTotalRevenue()); // 2 * 2500000

            verify(orderedQuantityDb, times(2)).findAll();
        }

        @Test
        @DisplayName("Should ensure all three activity types are always present")
        void testGetPotentialRevenueAlwaysHasAllActivityTypes() {
            // Arrange - Only Flight activity
            List<OrderedQuantity> orderedQuantities = List.of(orderedQuantity1);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act
            StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2024, 1);

            // Assert
            assertNotNull(result);
            assertEquals(3, result.getRevenueByActivityType().size());
            
            List<String> activityTypes = result.getRevenueByActivityType().stream()
                    .map(RevenueByActivityTypeResponseDTO::getActivityType)
                    .toList();
            
            assertTrue(activityTypes.contains("Flight"));
            assertTrue(activityTypes.contains("Accommodation"));
            assertTrue(activityTypes.contains("Vehicle Rental"));

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should sort revenue by activity type in descending order")
        void testGetPotentialRevenueSortsDescending() {
            // Arrange
            List<OrderedQuantity> orderedQuantities = List.of(orderedQuantity1, orderedQuantity2, orderedQuantity3);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act
            StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2024, null);

            // Assert
            List<RevenueByActivityTypeResponseDTO> revenueList = result.getRevenueByActivityType();
            for (int i = 0; i < revenueList.size() - 1; i++) {
                assertTrue(revenueList.get(i).getTotalRevenue() >= revenueList.get(i + 1).getTotalRevenue(),
                        "Revenue should be sorted in descending order");
            }

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should handle large revenue calculations")
        void testGetPotentialRevenueWithLargeValues() {
            // Arrange
            OrderedQuantity largeOrder = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(fulfilledPlan)
                    .activity(flightActivity)
                    .orderedQuota(100)
                    .quota(100)
                    .price(10000000L)
                    .startDate(LocalDateTime.of(2024, 1, 1, 8, 0))
                    .endDate(LocalDateTime.of(2024, 1, 31, 10, 0))
                    .deleted(false)
                    .build();
            
            List<OrderedQuantity> orderedQuantities = List.of(largeOrder);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act
            StatisticsResponseDTO result = statisticsService.getPotentialRevenue(2024, 1);

            // Assert
            assertNotNull(result);
            assertEquals(1000000000L, result.getTotalRevenue()); // 100 * 10000000

            verify(orderedQuantityDb, times(1)).findAll();
        }
    }

    @Nested
    @DisplayName("getYearlyRevenue Tests")
    class GetYearlyRevenueTests {

        @Test
        @DisplayName("Should return revenue breakdown for all 12 months")
        void testGetYearlyRevenueWithOrders() {
            // Arrange
            List<OrderedQuantity> orderedQuantities = List.of(orderedQuantity1, orderedQuantity2, orderedQuantity3);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act
            List<YearlyRevenueResponseDTO> result = statisticsService.getYearlyRevenue(2024);

            // Assert
            assertNotNull(result);
            assertEquals(12, result.size());

            // Check January revenue (orderedQuantity1 and orderedQuantity2)
            YearlyRevenueResponseDTO januaryRevenue = result.get(0);
            assertEquals(1, januaryRevenue.getMonth());
            assertEquals(2024, januaryRevenue.getYear());
            assertEquals(5500000L, januaryRevenue.getTotalRevenue()); // 4000000 + 1500000

            // Check February revenue (orderedQuantity3)
            YearlyRevenueResponseDTO februaryRevenue = result.get(1);
            assertEquals(2, februaryRevenue.getMonth());
            assertEquals(2024, februaryRevenue.getYear());
            assertEquals(500000L, februaryRevenue.getTotalRevenue());

            // Check months with no revenue
            YearlyRevenueResponseDTO marchRevenue = result.get(2);
            assertEquals(3, marchRevenue.getMonth());
            assertEquals(0L, marchRevenue.getTotalRevenue());

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should return all months with zero revenue when no orders")
        void testGetYearlyRevenueWithNoOrders() {
            // Arrange
            when(orderedQuantityDb.findAll()).thenReturn(new ArrayList<>());

            // Act
            List<YearlyRevenueResponseDTO> result = statisticsService.getYearlyRevenue(2024);

            // Assert
            assertNotNull(result);
            assertEquals(12, result.size());

            // All months should have zero revenue
            for (int i = 0; i < 12; i++) {
                assertEquals(i + 1, result.get(i).getMonth());
                assertEquals(2024, result.get(i).getYear());
                assertEquals(0L, result.get(i).getTotalRevenue());
            }

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should exclude deleted OrderedQuantity from yearly revenue")
        void testGetYearlyRevenueExcludesDeletedOrders() {
            // Arrange
            List<OrderedQuantity> orderedQuantities = List.of(orderedQuantity1, orderedQuantity4);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act
            List<YearlyRevenueResponseDTO> result = statisticsService.getYearlyRevenue(2024);

            // Assert
            assertNotNull(result);
            
            // January should have orderedQuantity1 revenue
            assertEquals(4000000L, result.get(0).getTotalRevenue());
            
            // March should have 0 (orderedQuantity4 is deleted)
            assertEquals(0L, result.get(2).getTotalRevenue());

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should exclude non-fulfilled plans from yearly revenue")
        void testGetYearlyRevenueExcludesNonFulfilledPlans() {
            // Arrange
            List<OrderedQuantity> orderedQuantities = List.of(orderedQuantity1, orderedQuantity5);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act
            List<YearlyRevenueResponseDTO> result = statisticsService.getYearlyRevenue(2024);

            // Assert
            assertNotNull(result);
            
            // January should have orderedQuantity1 revenue
            assertEquals(4000000L, result.get(0).getTotalRevenue());
            
            // April should have 0 (orderedQuantity5 has Pending plan)
            assertEquals(0L, result.get(3).getTotalRevenue());

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should handle OrderedQuantity spanning multiple months in yearly revenue")
        void testGetYearlyRevenueWithMultiMonthOrder() {
            // Arrange
            OrderedQuantity multiMonthOrder = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(fulfilledPlan)
                    .activity(accommodationActivity)
                    .orderedQuota(2)
                    .quota(50)
                    .price(1000000L)
                    .startDate(LocalDateTime.of(2024, 3, 28, 14, 0))
                    .endDate(LocalDateTime.of(2024, 5, 3, 12, 0))
                    .deleted(false)
                    .build();
            
            List<OrderedQuantity> orderedQuantities = List.of(multiMonthOrder);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act
            List<YearlyRevenueResponseDTO> result = statisticsService.getYearlyRevenue(2024);

            // Assert
            // March, April, and May should all have the revenue
            assertEquals(2000000L, result.get(2).getTotalRevenue()); // March
            assertEquals(2000000L, result.get(3).getTotalRevenue()); // April
            assertEquals(2000000L, result.get(4).getTotalRevenue()); // May
            
            // Other months should be 0
            assertEquals(0L, result.get(5).getTotalRevenue()); // June

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should handle year with no matching orders")
        void testGetYearlyRevenueForYearWithNoOrders() {
            // Arrange
            List<OrderedQuantity> orderedQuantities = List.of(orderedQuantity1);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act - Query for 2025
            List<YearlyRevenueResponseDTO> result = statisticsService.getYearlyRevenue(2025);

            // Assert
            assertNotNull(result);
            assertEquals(12, result.size());
            
            // All months should have 0 revenue
            for (YearlyRevenueResponseDTO monthData : result) {
                assertEquals(2025, monthData.getYear());
                assertEquals(0L, monthData.getTotalRevenue());
            }

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should aggregate revenue correctly for months with multiple orders")
        void testGetYearlyRevenueAggregatesMultipleOrders() {
            // Arrange
            OrderedQuantity anotherJanuaryOrder = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(fulfilledPlan)
                    .activity(vehicleRentalActivity)
                    .orderedQuota(3)
                    .quota(20)
                    .price(600000L)
                    .startDate(LocalDateTime.of(2024, 1, 15, 9, 0))
                    .endDate(LocalDateTime.of(2024, 1, 20, 9, 0))
                    .deleted(false)
                    .build();
            
            List<OrderedQuantity> orderedQuantities = List.of(orderedQuantity1, orderedQuantity2, anotherJanuaryOrder);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act
            List<YearlyRevenueResponseDTO> result = statisticsService.getYearlyRevenue(2024);

            // Assert
            // January should have all three orders
            // orderedQuantity1: 2 * 2000000 = 4000000
            // orderedQuantity2: 1 * 1500000 = 1500000
            // anotherJanuaryOrder: 3 * 600000 = 1800000
            // Total: 7300000
            assertEquals(7300000L, result.get(0).getTotalRevenue());

            verify(orderedQuantityDb, times(1)).findAll();
        }


    }

    @Nested
    @DisplayName("getMonthlyRevenue Tests")
    class GetMonthlyRevenueTests {

        @Test
        @DisplayName("Should return monthly revenue with activity type breakdown")
        void testGetMonthlyRevenueSuccess() {
            // Arrange
            List<OrderedQuantity> orderedQuantities = List.of(orderedQuantity1, orderedQuantity2, orderedQuantity3);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act
            MonthlyRevenueResponseDTO result = statisticsService.getMonthlyRevenue(2024, 1);

            // Assert
            assertNotNull(result);
            assertEquals(2024, result.getYear());
            assertEquals(1, result.getMonth());
            assertEquals(5500000L, result.getTotalRevenue()); // 4000000 + 1500000
            assertEquals(3, result.getRevenueByActivityType().size());

            // Verify breakdown
            assertTrue(result.getRevenueByActivityType().stream()
                    .anyMatch(r -> "Flight".equals(r.getActivityType()) && r.getTotalRevenue() == 4000000L));
            assertTrue(result.getRevenueByActivityType().stream()
                    .anyMatch(r -> "Accommodation".equals(r.getActivityType()) && r.getTotalRevenue() == 1500000L));
            assertTrue(result.getRevenueByActivityType().stream()
                    .anyMatch(r -> "Vehicle Rental".equals(r.getActivityType()) && r.getTotalRevenue() == 0L));

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should return zero revenue for month with no orders")
        void testGetMonthlyRevenueWithNoOrders() {
            // Arrange
            List<OrderedQuantity> orderedQuantities = List.of(orderedQuantity1);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act - December has no orders
            MonthlyRevenueResponseDTO result = statisticsService.getMonthlyRevenue(2024, 12);

            // Assert
            assertNotNull(result);
            assertEquals(2024, result.getYear());
            assertEquals(12, result.getMonth());
            assertEquals(0L, result.getTotalRevenue());
            assertEquals(3, result.getRevenueByActivityType().size());

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should exclude deleted OrderedQuantity from monthly revenue")
        void testGetMonthlyRevenueExcludesDeletedOrders() {
            // Arrange
            List<OrderedQuantity> orderedQuantities = List.of(orderedQuantity1, orderedQuantity4);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act
            MonthlyRevenueResponseDTO result = statisticsService.getMonthlyRevenue(2024, 3);

            // Assert
            assertNotNull(result);
            assertEquals(0L, result.getTotalRevenue()); // orderedQuantity4 is deleted

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should exclude non-fulfilled plans from monthly revenue")
        void testGetMonthlyRevenueExcludesNonFulfilledPlans() {
            // Arrange
            List<OrderedQuantity> orderedQuantities = List.of(orderedQuantity1, orderedQuantity5);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act
            MonthlyRevenueResponseDTO result = statisticsService.getMonthlyRevenue(2024, 4);

            // Assert
            assertNotNull(result);
            assertEquals(0L, result.getTotalRevenue()); // orderedQuantity5 has Pending plan

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should handle empty OrderedQuantity list")
        void testGetMonthlyRevenueWithEmptyList() {
            // Arrange
            when(orderedQuantityDb.findAll()).thenReturn(new ArrayList<>());

            // Act
            MonthlyRevenueResponseDTO result = statisticsService.getMonthlyRevenue(2024, 6);

            // Assert
            assertNotNull(result);
            assertEquals(0L, result.getTotalRevenue());
            assertEquals(3, result.getRevenueByActivityType().size());

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should ensure all three activity types are always present")
        void testGetMonthlyRevenueAlwaysHasAllActivityTypes() {
            // Arrange
            List<OrderedQuantity> orderedQuantities = List.of(orderedQuantity1);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act
            MonthlyRevenueResponseDTO result = statisticsService.getMonthlyRevenue(2024, 1);

            // Assert
            assertEquals(3, result.getRevenueByActivityType().size());
            
            List<String> activityTypes = result.getRevenueByActivityType().stream()
                    .map(RevenueByActivityTypeResponseDTO::getActivityType)
                    .toList();
            
            assertTrue(activityTypes.contains("Flight"));
            assertTrue(activityTypes.contains("Accommodation"));
            assertTrue(activityTypes.contains("Vehicle Rental"));

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should sort revenue by activity type in descending order")
        void testGetMonthlyRevenueSortsDescending() {
            // Arrange
            List<OrderedQuantity> orderedQuantities = List.of(orderedQuantity1, orderedQuantity2);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act
            MonthlyRevenueResponseDTO result = statisticsService.getMonthlyRevenue(2024, 1);

            // Assert
            List<RevenueByActivityTypeResponseDTO> revenueList = result.getRevenueByActivityType();
            for (int i = 0; i < revenueList.size() - 1; i++) {
                assertTrue(revenueList.get(i).getTotalRevenue() >= revenueList.get(i + 1).getTotalRevenue(),
                        "Revenue should be sorted in descending order");
            }

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should handle OrderedQuantity spanning multiple months")
        void testGetMonthlyRevenueWithMultiMonthOrder() {
            // Arrange
            OrderedQuantity multiMonthOrder = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(fulfilledPlan)
                    .activity(accommodationActivity)
                    .orderedQuota(2)
                    .quota(50)
                    .price(2000000L)
                    .startDate(LocalDateTime.of(2024, 6, 25, 14, 0))
                    .endDate(LocalDateTime.of(2024, 8, 5, 12, 0))
                    .deleted(false)
                    .build();
            
            List<OrderedQuantity> orderedQuantities = List.of(multiMonthOrder);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act - Check June
            MonthlyRevenueResponseDTO resultJune = statisticsService.getMonthlyRevenue(2024, 6);
            
            // Act - Check July
            MonthlyRevenueResponseDTO resultJuly = statisticsService.getMonthlyRevenue(2024, 7);
            
            // Act - Check August
            MonthlyRevenueResponseDTO resultAugust = statisticsService.getMonthlyRevenue(2024, 8);

            // Assert - All three months should have the revenue
            assertEquals(4000000L, resultJune.getTotalRevenue());
            assertEquals(4000000L, resultJuly.getTotalRevenue());
            assertEquals(4000000L, resultAugust.getTotalRevenue());

            verify(orderedQuantityDb, times(3)).findAll();
        }

        @Test
        @DisplayName("Should aggregate revenue for multiple orders in same month")
        void testGetMonthlyRevenueAggregatesMultipleOrders() {
            // Arrange
            OrderedQuantity anotherJanuaryOrder = OrderedQuantity.builder()
                    .id(UUID.randomUUID())
                    .plan(fulfilledPlan)
                    .activity(flightActivity)
                    .orderedQuota(1)
                    .quota(100)
                    .price(2500000L)
                    .startDate(LocalDateTime.of(2024, 1, 20, 8, 0))
                    .endDate(LocalDateTime.of(2024, 1, 20, 10, 0))
                    .deleted(false)
                    .build();
            
            List<OrderedQuantity> orderedQuantities = List.of(orderedQuantity1, orderedQuantity2, anotherJanuaryOrder);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act
            MonthlyRevenueResponseDTO result = statisticsService.getMonthlyRevenue(2024, 1);

            // Assert
            // orderedQuantity1: 2 * 2000000 = 4000000 (Flight)
            // orderedQuantity2: 1 * 1500000 = 1500000 (Accommodation)
            // anotherJanuaryOrder: 1 * 2500000 = 2500000 (Flight)
            // Total Flight: 6500000
            // Total: 8000000
            assertEquals(8000000L, result.getTotalRevenue());
            
            // Flight should have aggregated revenue
            assertTrue(result.getRevenueByActivityType().stream()
                    .anyMatch(r -> "Flight".equals(r.getActivityType()) && r.getTotalRevenue() == 6500000L));

            verify(orderedQuantityDb, times(1)).findAll();
        }

        @Test
        @DisplayName("Should handle different months of the same year")
        void testGetMonthlyRevenueForDifferentMonths() {
            // Arrange
            List<OrderedQuantity> orderedQuantities = List.of(orderedQuantity1, orderedQuantity3);
            when(orderedQuantityDb.findAll()).thenReturn(orderedQuantities);

            // Act
            MonthlyRevenueResponseDTO januaryResult = statisticsService.getMonthlyRevenue(2024, 1);
            MonthlyRevenueResponseDTO februaryResult = statisticsService.getMonthlyRevenue(2024, 2);

            // Assert January
            assertEquals(4000000L, januaryResult.getTotalRevenue());
            
            // Assert February
            assertEquals(500000L, februaryResult.getTotalRevenue());

            verify(orderedQuantityDb, times(2)).findAll();
        }
    }
}
    