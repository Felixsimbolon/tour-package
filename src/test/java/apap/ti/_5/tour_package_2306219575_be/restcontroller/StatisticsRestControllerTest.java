package apap.ti._5.tour_package_2306219575_be.restcontroller;

import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.MonthlyRevenueResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.RevenueByActivityTypeResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.StatisticsResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.YearlyRevenueResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restservice.StatisticsRestService;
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

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatisticsRestControllerTest {

    @Mock
    private StatisticsRestService statisticsRestService;

    @InjectMocks
    private StatisticsRestController statisticsRestController;

    private StatisticsResponseDTO statisticsResponse;
    private YearlyRevenueResponseDTO yearlyRevenue;
    private MonthlyRevenueResponseDTO monthlyRevenue;
    private RevenueByActivityTypeResponseDTO activityTypeRevenue;

    @BeforeEach
    void setUp() {
        activityTypeRevenue = RevenueByActivityTypeResponseDTO.builder()
                .activityType("Flight")
                .totalRevenue(5000000L)
                .build();

        statisticsResponse = StatisticsResponseDTO.builder()
                .year(2024)
                .month(1)
                .revenueByActivityType(Arrays.asList(activityTypeRevenue))
                .totalRevenue(10000000L)
                .build();

        yearlyRevenue = YearlyRevenueResponseDTO.builder()
                .year(2024)
                .month(1)
                .totalRevenue(5000000L)
                .build();

        monthlyRevenue = MonthlyRevenueResponseDTO.builder()
                .year(2024)
                .month(1)
                .totalRevenue(5000000L)
                .revenueByActivityType(Arrays.asList(activityTypeRevenue))
                .build();
    }

    // ==================== GET REVENUE TESTS ====================
    @Nested
    @DisplayName("getRevenue Tests")
    class GetRevenueTests {

        @Test
        @DisplayName("Should get revenue successfully with year only")
        void getRevenue_YearOnly_Success() {
            when(statisticsRestService.getPotentialRevenue(2024, null)).thenReturn(statisticsResponse);

            ResponseEntity<BaseResponseDTO<StatisticsResponseDTO>> response = 
                    statisticsRestController.getRevenue(2024, null);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
            assertEquals("Statistics retrieved successfully", response.getBody().getMessage());
            assertEquals(2024, response.getBody().getData().getYear());
            assertEquals(10000000L, response.getBody().getData().getTotalRevenue());

            verify(statisticsRestService, times(1)).getPotentialRevenue(2024, null);
        }

        @Test
        @DisplayName("Should get revenue successfully with year and month")
        void getRevenue_YearAndMonth_Success() {
            when(statisticsRestService.getPotentialRevenue(2024, 6)).thenReturn(statisticsResponse);

            ResponseEntity<BaseResponseDTO<StatisticsResponseDTO>> response = 
                    statisticsRestController.getRevenue(2024, 6);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Statistics retrieved successfully", response.getBody().getMessage());

            verify(statisticsRestService, times(1)).getPotentialRevenue(2024, 6);
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when month is less than 1")
        void getRevenue_MonthLessThan1_BadRequest() {
            ResponseEntity<BaseResponseDTO<StatisticsResponseDTO>> response = 
                    statisticsRestController.getRevenue(2024, 0);

            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
            assertEquals("Month must be between 1 and 12", response.getBody().getMessage());
            assertNull(response.getBody().getData());

            verify(statisticsRestService, never()).getPotentialRevenue(anyInt(), anyInt());
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when month is greater than 12")
        void getRevenue_MonthGreaterThan12_BadRequest() {
            ResponseEntity<BaseResponseDTO<StatisticsResponseDTO>> response = 
                    statisticsRestController.getRevenue(2024, 13);

            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Month must be between 1 and 12", response.getBody().getMessage());
            assertNull(response.getBody().getData());

            verify(statisticsRestService, never()).getPotentialRevenue(anyInt(), anyInt());
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when month is negative")
        void getRevenue_MonthNegative_BadRequest() {
            ResponseEntity<BaseResponseDTO<StatisticsResponseDTO>> response = 
                    statisticsRestController.getRevenue(2024, -1);

            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Month must be between 1 and 12", response.getBody().getMessage());

            verify(statisticsRestService, never()).getPotentialRevenue(anyInt(), anyInt());
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void getRevenue_InternalServerError() {
            when(statisticsRestService.getPotentialRevenue(anyInt(), isNull()))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseEntity<BaseResponseDTO<StatisticsResponseDTO>> response = 
                    statisticsRestController.getRevenue(2024, null);

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getBody().getStatus());
            assertTrue(response.getBody().getMessage().contains("Database error"));
            assertNull(response.getBody().getData());

            verify(statisticsRestService, times(1)).getPotentialRevenue(2024, null);
        }

        @Test
        @DisplayName("Should handle valid month boundary - January (1)")
        void getRevenue_MonthJanuary_Success() {
            when(statisticsRestService.getPotentialRevenue(2024, 1)).thenReturn(statisticsResponse);

            ResponseEntity<BaseResponseDTO<StatisticsResponseDTO>> response = 
                    statisticsRestController.getRevenue(2024, 1);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());

            verify(statisticsRestService, times(1)).getPotentialRevenue(2024, 1);
        }

        @Test
        @DisplayName("Should handle valid month boundary - December (12)")
        void getRevenue_MonthDecember_Success() {
            when(statisticsRestService.getPotentialRevenue(2024, 12)).thenReturn(statisticsResponse);

            ResponseEntity<BaseResponseDTO<StatisticsResponseDTO>> response = 
                    statisticsRestController.getRevenue(2024, 12);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());

            verify(statisticsRestService, times(1)).getPotentialRevenue(2024, 12);
        }
    }

    // ==================== GET YEARLY REVENUE TESTS ====================
    @Nested
    @DisplayName("getYearlyRevenue Tests")
    class GetYearlyRevenueTests {

        @Test
        @DisplayName("Should get yearly revenue successfully")
        void getYearlyRevenue_Success() {
            List<YearlyRevenueResponseDTO> yearlyRevenueList = Arrays.asList(
                    YearlyRevenueResponseDTO.builder().year(2024).month(1).totalRevenue(1000000L).build(),
                    YearlyRevenueResponseDTO.builder().year(2024).month(2).totalRevenue(1500000L).build(),
                    YearlyRevenueResponseDTO.builder().year(2024).month(3).totalRevenue(2000000L).build()
            );
            when(statisticsRestService.getYearlyRevenue(2024)).thenReturn(yearlyRevenueList);

            ResponseEntity<BaseResponseDTO<List<YearlyRevenueResponseDTO>>> response = 
                    statisticsRestController.getYearlyRevenue(2024);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
            assertEquals("Yearly revenue retrieved successfully", response.getBody().getMessage());
            assertEquals(3, response.getBody().getData().size());
            assertNotNull(response.getBody().getTimestamp());

            verify(statisticsRestService, times(1)).getYearlyRevenue(2024);
        }

        @Test
        @DisplayName("Should get yearly revenue with empty result")
        void getYearlyRevenue_EmptyResult() {
            when(statisticsRestService.getYearlyRevenue(2020)).thenReturn(Arrays.asList());

            ResponseEntity<BaseResponseDTO<List<YearlyRevenueResponseDTO>>> response = 
                    statisticsRestController.getYearlyRevenue(2020);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertTrue(response.getBody().getData().isEmpty());

            verify(statisticsRestService, times(1)).getYearlyRevenue(2020);
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void getYearlyRevenue_InternalServerError() {
            when(statisticsRestService.getYearlyRevenue(anyInt()))
                    .thenThrow(new RuntimeException("Database connection failed"));

            ResponseEntity<BaseResponseDTO<List<YearlyRevenueResponseDTO>>> response = 
                    statisticsRestController.getYearlyRevenue(2024);

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getBody().getStatus());
            assertTrue(response.getBody().getMessage().contains("Database connection failed"));
            assertNull(response.getBody().getData());
            assertNotNull(response.getBody().getTimestamp());

            verify(statisticsRestService, times(1)).getYearlyRevenue(2024);
        }

        @Test
        @DisplayName("Should get yearly revenue for different years")
        void getYearlyRevenue_DifferentYears() {
            List<YearlyRevenueResponseDTO> revenue2023 = Arrays.asList(
                    YearlyRevenueResponseDTO.builder().year(2023).month(12).totalRevenue(3000000L).build()
            );
            when(statisticsRestService.getYearlyRevenue(2023)).thenReturn(revenue2023);

            ResponseEntity<BaseResponseDTO<List<YearlyRevenueResponseDTO>>> response = 
                    statisticsRestController.getYearlyRevenue(2023);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(2023, response.getBody().getData().get(0).getYear());

            verify(statisticsRestService, times(1)).getYearlyRevenue(2023);
        }

        @Test
        @DisplayName("Should get yearly revenue with all 12 months data")
        void getYearlyRevenue_AllMonths() {
            List<YearlyRevenueResponseDTO> allMonthsRevenue = Arrays.asList(
                    YearlyRevenueResponseDTO.builder().year(2024).month(1).totalRevenue(1000000L).build(),
                    YearlyRevenueResponseDTO.builder().year(2024).month(2).totalRevenue(1100000L).build(),
                    YearlyRevenueResponseDTO.builder().year(2024).month(3).totalRevenue(1200000L).build(),
                    YearlyRevenueResponseDTO.builder().year(2024).month(4).totalRevenue(1300000L).build(),
                    YearlyRevenueResponseDTO.builder().year(2024).month(5).totalRevenue(1400000L).build(),
                    YearlyRevenueResponseDTO.builder().year(2024).month(6).totalRevenue(1500000L).build(),
                    YearlyRevenueResponseDTO.builder().year(2024).month(7).totalRevenue(1600000L).build(),
                    YearlyRevenueResponseDTO.builder().year(2024).month(8).totalRevenue(1700000L).build(),
                    YearlyRevenueResponseDTO.builder().year(2024).month(9).totalRevenue(1800000L).build(),
                    YearlyRevenueResponseDTO.builder().year(2024).month(10).totalRevenue(1900000L).build(),
                    YearlyRevenueResponseDTO.builder().year(2024).month(11).totalRevenue(2000000L).build(),
                    YearlyRevenueResponseDTO.builder().year(2024).month(12).totalRevenue(2100000L).build()
            );
            when(statisticsRestService.getYearlyRevenue(2024)).thenReturn(allMonthsRevenue);

            ResponseEntity<BaseResponseDTO<List<YearlyRevenueResponseDTO>>> response = 
                    statisticsRestController.getYearlyRevenue(2024);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(12, response.getBody().getData().size());

            verify(statisticsRestService, times(1)).getYearlyRevenue(2024);
        }
    }

    // ==================== GET MONTHLY REVENUE TESTS ====================
    @Nested
    @DisplayName("getMonthlyRevenue Tests")
    class GetMonthlyRevenueTests {

        @Test
        @DisplayName("Should get monthly revenue successfully")
        void getMonthlyRevenue_Success() {
            when(statisticsRestService.getMonthlyRevenue(2024, 6)).thenReturn(monthlyRevenue);

            ResponseEntity<BaseResponseDTO<MonthlyRevenueResponseDTO>> response = 
                    statisticsRestController.getMonthlyRevenue(2024, 6);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
            assertEquals("Monthly revenue retrieved successfully", response.getBody().getMessage());
            assertEquals(2024, response.getBody().getData().getYear());
            assertEquals(5000000L, response.getBody().getData().getTotalRevenue());
            assertNotNull(response.getBody().getTimestamp());

            verify(statisticsRestService, times(1)).getMonthlyRevenue(2024, 6);
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when month is less than 1")
        void getMonthlyRevenue_MonthLessThan1_BadRequest() {
            ResponseEntity<BaseResponseDTO<MonthlyRevenueResponseDTO>> response = 
                    statisticsRestController.getMonthlyRevenue(2024, 0);

            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
            assertEquals("Month must be between 1 and 12", response.getBody().getMessage());
            assertNull(response.getBody().getData());

            verify(statisticsRestService, never()).getMonthlyRevenue(anyInt(), anyInt());
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when month is greater than 12")
        void getMonthlyRevenue_MonthGreaterThan12_BadRequest() {
            ResponseEntity<BaseResponseDTO<MonthlyRevenueResponseDTO>> response = 
                    statisticsRestController.getMonthlyRevenue(2024, 13);

            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Month must be between 1 and 12", response.getBody().getMessage());
            assertNull(response.getBody().getData());

            verify(statisticsRestService, never()).getMonthlyRevenue(anyInt(), anyInt());
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when month is negative")
        void getMonthlyRevenue_MonthNegative_BadRequest() {
            ResponseEntity<BaseResponseDTO<MonthlyRevenueResponseDTO>> response = 
                    statisticsRestController.getMonthlyRevenue(2024, -5);

            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Month must be between 1 and 12", response.getBody().getMessage());

            verify(statisticsRestService, never()).getMonthlyRevenue(anyInt(), anyInt());
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void getMonthlyRevenue_InternalServerError() {
            when(statisticsRestService.getMonthlyRevenue(anyInt(), anyInt()))
                    .thenThrow(new RuntimeException("Service unavailable"));

            ResponseEntity<BaseResponseDTO<MonthlyRevenueResponseDTO>> response = 
                    statisticsRestController.getMonthlyRevenue(2024, 6);

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getBody().getStatus());
            assertTrue(response.getBody().getMessage().contains("Service unavailable"));
            assertNull(response.getBody().getData());
            assertNotNull(response.getBody().getTimestamp());

            verify(statisticsRestService, times(1)).getMonthlyRevenue(2024, 6);
        }

        @Test
        @DisplayName("Should handle valid month boundary - January (1)")
        void getMonthlyRevenue_MonthJanuary_Success() {
            MonthlyRevenueResponseDTO januaryRevenue = MonthlyRevenueResponseDTO.builder()
                    .year(2024)
                    .month(1)
                    .totalRevenue(2000000L)
                    .revenueByActivityType(Arrays.asList(activityTypeRevenue))
                    .build();
            when(statisticsRestService.getMonthlyRevenue(2024, 1)).thenReturn(januaryRevenue);

            ResponseEntity<BaseResponseDTO<MonthlyRevenueResponseDTO>> response = 
                    statisticsRestController.getMonthlyRevenue(2024, 1);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(1, response.getBody().getData().getMonth());

            verify(statisticsRestService, times(1)).getMonthlyRevenue(2024, 1);
        }

        @Test
        @DisplayName("Should handle valid month boundary - December (12)")
        void getMonthlyRevenue_MonthDecember_Success() {
            MonthlyRevenueResponseDTO decemberRevenue = MonthlyRevenueResponseDTO.builder()
                    .year(2024)
                    .month(12)
                    .totalRevenue(3000000L)
                    .revenueByActivityType(Arrays.asList(activityTypeRevenue))
                    .build();
            when(statisticsRestService.getMonthlyRevenue(2024, 12)).thenReturn(decemberRevenue);

            ResponseEntity<BaseResponseDTO<MonthlyRevenueResponseDTO>> response = 
                    statisticsRestController.getMonthlyRevenue(2024, 12);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(12, response.getBody().getData().getMonth());

            verify(statisticsRestService, times(1)).getMonthlyRevenue(2024, 12);
        }

        @Test
        @DisplayName("Should get monthly revenue with activity type breakdown")
        void getMonthlyRevenue_WithActivityTypeBreakdown() {
            List<RevenueByActivityTypeResponseDTO> activityTypes = Arrays.asList(
                    RevenueByActivityTypeResponseDTO.builder().activityType("Flight").totalRevenue(2000000L).build(),
                    RevenueByActivityTypeResponseDTO.builder().activityType("Accommodation").totalRevenue(1500000L).build(),
                    RevenueByActivityTypeResponseDTO.builder().activityType("Car Rental").totalRevenue(500000L).build()
            );
            MonthlyRevenueResponseDTO revenueWithBreakdown = MonthlyRevenueResponseDTO.builder()
                    .year(2024)
                    .month(6)
                    .totalRevenue(4000000L)
                    .revenueByActivityType(activityTypes)
                    .build();
            when(statisticsRestService.getMonthlyRevenue(2024, 6)).thenReturn(revenueWithBreakdown);

            ResponseEntity<BaseResponseDTO<MonthlyRevenueResponseDTO>> response = 
                    statisticsRestController.getMonthlyRevenue(2024, 6);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(3, response.getBody().getData().getRevenueByActivityType().size());
            assertEquals(4000000L, response.getBody().getData().getTotalRevenue());

            verify(statisticsRestService, times(1)).getMonthlyRevenue(2024, 6);
        }

        @Test
        @DisplayName("Should get monthly revenue for different years")
        void getMonthlyRevenue_DifferentYear() {
            MonthlyRevenueResponseDTO revenue2023 = MonthlyRevenueResponseDTO.builder()
                    .year(2023)
                    .month(11)
                    .totalRevenue(1800000L)
                    .revenueByActivityType(Arrays.asList(activityTypeRevenue))
                    .build();
            when(statisticsRestService.getMonthlyRevenue(2023, 11)).thenReturn(revenue2023);

            ResponseEntity<BaseResponseDTO<MonthlyRevenueResponseDTO>> response = 
                    statisticsRestController.getMonthlyRevenue(2023, 11);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(2023, response.getBody().getData().getYear());
            assertEquals(11, response.getBody().getData().getMonth());

            verify(statisticsRestService, times(1)).getMonthlyRevenue(2023, 11);
        }
    }
}
