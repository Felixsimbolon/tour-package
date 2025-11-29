package apap.ti._5.tour_package_2306219575_be.restcontroller;

import apap.ti._5.tour_package_2306219575_be.restdto.request.orderedactivity.CreateOrderedQuantityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.orderedactivity.UpdateOrderedQuantityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.orderedquantity.OrderedQuantityResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restservice.OrderedQuantityRestService;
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

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderedQuantityRestControllerTest {

    @Mock
    private OrderedQuantityRestService orderedQuantityRestService;

    @InjectMocks
    private OrderedQuantityRestController orderedQuantityRestController;

    private UUID orderedQuantityId;
    private UUID planId;
    private OrderedQuantityResponseDTO orderedQuantityResponse;
    private CreateOrderedQuantityRequestDTO createRequest;
    private UpdateOrderedQuantityRequestDTO updateRequest;

    @BeforeEach
    void setUp() {
        orderedQuantityId = UUID.randomUUID();
        planId = UUID.randomUUID();

        orderedQuantityResponse = OrderedQuantityResponseDTO.builder()
                .id(orderedQuantityId)
                .activityName("Garuda Indonesia Flight")
                .activityId("ACT-001")
                .startDate(LocalDateTime.of(2024, 6, 1, 8, 0))
                .endDate(LocalDateTime.of(2024, 6, 1, 10, 0))
                .price(2000000L)
                .quota(100)
                .orderedQuota(5)
                .total(10000000L)
                .deleted(false)
                .build();

        createRequest = new CreateOrderedQuantityRequestDTO();
        createRequest.setPlanId(planId);
        createRequest.setActivityId("ACT-001");
        createRequest.setOrderedQuota(5);

        updateRequest = new UpdateOrderedQuantityRequestDTO();
        updateRequest.setOrderedQuota(10);
    }

    // ==================== GET ORDERED ACTIVITIES BY PLAN TESTS ====================
    @Nested
    @DisplayName("getOrderedActivitiesByPlan Tests")
    class GetOrderedActivitiesByPlanTests {

        @Test
        @DisplayName("Should get ordered activities by plan successfully")
        void getOrderedActivitiesByPlan_Success() {
            List<OrderedQuantityResponseDTO> activities = Arrays.asList(orderedQuantityResponse);
            when(orderedQuantityRestService.getOrderedActivitiesByPlan(planId)).thenReturn(activities);

            ResponseEntity<BaseResponseDTO<List<OrderedQuantityResponseDTO>>> response = 
                    orderedQuantityRestController.getOrderedActivitiesByPlan(planId);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
            assertEquals("Ordered activities retrieved successfully", response.getBody().getMessage());
            assertEquals(1, response.getBody().getData().size());
            assertEquals(orderedQuantityId, response.getBody().getData().get(0).getId());
            assertNotNull(response.getBody().getTimestamp());

            verify(orderedQuantityRestService, times(1)).getOrderedActivitiesByPlan(planId);
        }

        @Test
        @DisplayName("Should return empty list when no ordered activities")
        void getOrderedActivitiesByPlan_Empty() {
            when(orderedQuantityRestService.getOrderedActivitiesByPlan(planId)).thenReturn(Arrays.asList());

            ResponseEntity<BaseResponseDTO<List<OrderedQuantityResponseDTO>>> response = 
                    orderedQuantityRestController.getOrderedActivitiesByPlan(planId);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertTrue(response.getBody().getData().isEmpty());

            verify(orderedQuantityRestService, times(1)).getOrderedActivitiesByPlan(planId);
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void getOrderedActivitiesByPlan_InternalServerError() {
            when(orderedQuantityRestService.getOrderedActivitiesByPlan(any(UUID.class)))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseEntity<BaseResponseDTO<List<OrderedQuantityResponseDTO>>> response = 
                    orderedQuantityRestController.getOrderedActivitiesByPlan(planId);

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertEquals("An error occurred while retrieving ordered activities", response.getBody().getMessage());
            assertNull(response.getBody().getData());

            verify(orderedQuantityRestService, times(1)).getOrderedActivitiesByPlan(planId);
        }

        @Test
        @DisplayName("Should get multiple ordered activities successfully")
        void getOrderedActivitiesByPlan_MultipleActivities() {
            OrderedQuantityResponseDTO secondActivity = OrderedQuantityResponseDTO.builder()
                    .id(UUID.randomUUID())
                    .activityName("Hotel Booking")
                    .activityId("ACT-002")
                    .orderedQuota(2)
                    .build();
            List<OrderedQuantityResponseDTO> activities = Arrays.asList(orderedQuantityResponse, secondActivity);
            when(orderedQuantityRestService.getOrderedActivitiesByPlan(planId)).thenReturn(activities);

            ResponseEntity<BaseResponseDTO<List<OrderedQuantityResponseDTO>>> response = 
                    orderedQuantityRestController.getOrderedActivitiesByPlan(planId);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(2, response.getBody().getData().size());

            verify(orderedQuantityRestService, times(1)).getOrderedActivitiesByPlan(planId);
        }
    }

    // ==================== ADD ORDERED QUANTITY TO PLAN TESTS ====================
    @Nested
    @DisplayName("addOrderedQuantityToPlan Tests")
    class AddOrderedQuantityToPlanTests {

        @Test
        @DisplayName("Should add ordered quantity to plan successfully")
        void addOrderedQuantityToPlan_Success() {
            when(orderedQuantityRestService.addOrderedQuantityToPlan(any(CreateOrderedQuantityRequestDTO.class)))
                    .thenReturn(orderedQuantityResponse);

            ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> response = 
                    orderedQuantityRestController.addOrderedQuantityToPlan(createRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            assertEquals(HttpStatus.CREATED.value(), response.getBody().getStatus());
            assertEquals("Activity added to plan successfully", response.getBody().getMessage());
            assertEquals(orderedQuantityId, response.getBody().getData().getId());
            assertEquals(5, response.getBody().getData().getOrderedQuota());
            assertNotNull(response.getBody().getTimestamp());

            verify(orderedQuantityRestService, times(1)).addOrderedQuantityToPlan(any(CreateOrderedQuantityRequestDTO.class));
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when plan not found")
        void addOrderedQuantityToPlan_PlanNotFound() {
            when(orderedQuantityRestService.addOrderedQuantityToPlan(any(CreateOrderedQuantityRequestDTO.class)))
                    .thenThrow(new IllegalArgumentException("Plan not found"));

            ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> response = 
                    orderedQuantityRestController.addOrderedQuantityToPlan(createRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Plan not found", response.getBody().getMessage());
            assertNull(response.getBody().getData());

            verify(orderedQuantityRestService, times(1)).addOrderedQuantityToPlan(any(CreateOrderedQuantityRequestDTO.class));
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when activity not found")
        void addOrderedQuantityToPlan_ActivityNotFound() {
            when(orderedQuantityRestService.addOrderedQuantityToPlan(any(CreateOrderedQuantityRequestDTO.class)))
                    .thenThrow(new IllegalArgumentException("Activity not found"));

            ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> response = 
                    orderedQuantityRestController.addOrderedQuantityToPlan(createRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Activity not found", response.getBody().getMessage());

            verify(orderedQuantityRestService, times(1)).addOrderedQuantityToPlan(any(CreateOrderedQuantityRequestDTO.class));
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when insufficient quota")
        void addOrderedQuantityToPlan_InsufficientQuota() {
            when(orderedQuantityRestService.addOrderedQuantityToPlan(any(CreateOrderedQuantityRequestDTO.class)))
                    .thenThrow(new IllegalArgumentException("Insufficient quota available"));

            ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> response = 
                    orderedQuantityRestController.addOrderedQuantityToPlan(createRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Insufficient quota available", response.getBody().getMessage());

            verify(orderedQuantityRestService, times(1)).addOrderedQuantityToPlan(any(CreateOrderedQuantityRequestDTO.class));
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void addOrderedQuantityToPlan_InternalServerError() {
            when(orderedQuantityRestService.addOrderedQuantityToPlan(any(CreateOrderedQuantityRequestDTO.class)))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> response = 
                    orderedQuantityRestController.addOrderedQuantityToPlan(createRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertEquals("An error occurred while adding activity to plan", response.getBody().getMessage());
            assertNull(response.getBody().getData());

            verify(orderedQuantityRestService, times(1)).addOrderedQuantityToPlan(any(CreateOrderedQuantityRequestDTO.class));
        }
    }

    // ==================== UPDATE ORDERED QUANTITY TESTS ====================
    @Nested
    @DisplayName("updateOrderedQuantity Tests")
    class UpdateOrderedQuantityTests {

        @Test
        @DisplayName("Should update ordered quantity successfully")
        void updateOrderedQuantity_Success() {
            OrderedQuantityResponseDTO updatedResponse = OrderedQuantityResponseDTO.builder()
                    .id(orderedQuantityId)
                    .activityName("Garuda Indonesia Flight")
                    .orderedQuota(10)
                    .total(20000000L)
                    .build();
            when(orderedQuantityRestService.updateOrderedQuantity(eq(orderedQuantityId), any(UpdateOrderedQuantityRequestDTO.class)))
                    .thenReturn(updatedResponse);

            ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> response = 
                    orderedQuantityRestController.updateOrderedQuantity(orderedQuantityId, updateRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Ordered quantity updated successfully", response.getBody().getMessage());
            assertEquals(10, response.getBody().getData().getOrderedQuota());
            assertNotNull(response.getBody().getTimestamp());

            verify(orderedQuantityRestService, times(1)).updateOrderedQuantity(eq(orderedQuantityId), any(UpdateOrderedQuantityRequestDTO.class));
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when ordered quantity not found")
        void updateOrderedQuantity_NotFound() {
            UUID invalidId = UUID.randomUUID();
            when(orderedQuantityRestService.updateOrderedQuantity(eq(invalidId), any(UpdateOrderedQuantityRequestDTO.class)))
                    .thenThrow(new IllegalArgumentException("Ordered quantity not found"));

            ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> response = 
                    orderedQuantityRestController.updateOrderedQuantity(invalidId, updateRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Ordered quantity not found", response.getBody().getMessage());
            assertNull(response.getBody().getData());

            verify(orderedQuantityRestService, times(1)).updateOrderedQuantity(eq(invalidId), any(UpdateOrderedQuantityRequestDTO.class));
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when invalid quantity")
        void updateOrderedQuantity_InvalidQuantity() {
            when(orderedQuantityRestService.updateOrderedQuantity(any(UUID.class), any(UpdateOrderedQuantityRequestDTO.class)))
                    .thenThrow(new IllegalArgumentException("Ordered quota must be greater than 0"));

            ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> response = 
                    orderedQuantityRestController.updateOrderedQuantity(orderedQuantityId, updateRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Ordered quota must be greater than 0", response.getBody().getMessage());

            verify(orderedQuantityRestService, times(1)).updateOrderedQuantity(any(UUID.class), any(UpdateOrderedQuantityRequestDTO.class));
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void updateOrderedQuantity_InternalServerError() {
            when(orderedQuantityRestService.updateOrderedQuantity(any(UUID.class), any(UpdateOrderedQuantityRequestDTO.class)))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> response = 
                    orderedQuantityRestController.updateOrderedQuantity(orderedQuantityId, updateRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertEquals("An error occurred while updating ordered quantity", response.getBody().getMessage());
            assertNull(response.getBody().getData());

            verify(orderedQuantityRestService, times(1)).updateOrderedQuantity(any(UUID.class), any(UpdateOrderedQuantityRequestDTO.class));
        }
    }

    // ==================== DELETE ORDERED QUANTITY TESTS ====================
    @Nested
    @DisplayName("deleteOrderedQuantity Tests")
    class DeleteOrderedQuantityTests {

        @Test
        @DisplayName("Should delete ordered quantity successfully")
        void deleteOrderedQuantity_Success() {
            doNothing().when(orderedQuantityRestService).deleteOrderedQuantity(orderedQuantityId);

            ResponseEntity<BaseResponseDTO<Void>> response = 
                    orderedQuantityRestController.deleteOrderedQuantity(orderedQuantityId);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Ordered quantity deleted successfully", response.getBody().getMessage());
            assertNull(response.getBody().getData());
            assertNotNull(response.getBody().getTimestamp());

            verify(orderedQuantityRestService, times(1)).deleteOrderedQuantity(orderedQuantityId);
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when ordered quantity not found")
        void deleteOrderedQuantity_NotFound() {
            UUID invalidId = UUID.randomUUID();
            doThrow(new IllegalArgumentException("Ordered quantity not found"))
                    .when(orderedQuantityRestService).deleteOrderedQuantity(invalidId);

            ResponseEntity<BaseResponseDTO<Void>> response = 
                    orderedQuantityRestController.deleteOrderedQuantity(invalidId);

            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Ordered quantity not found", response.getBody().getMessage());

            verify(orderedQuantityRestService, times(1)).deleteOrderedQuantity(invalidId);
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when already deleted")
        void deleteOrderedQuantity_AlreadyDeleted() {
            doThrow(new IllegalArgumentException("Ordered quantity already deleted"))
                    .when(orderedQuantityRestService).deleteOrderedQuantity(orderedQuantityId);

            ResponseEntity<BaseResponseDTO<Void>> response = 
                    orderedQuantityRestController.deleteOrderedQuantity(orderedQuantityId);

            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Ordered quantity already deleted", response.getBody().getMessage());

            verify(orderedQuantityRestService, times(1)).deleteOrderedQuantity(orderedQuantityId);
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void deleteOrderedQuantity_InternalServerError() {
            doThrow(new RuntimeException("Database error"))
                    .when(orderedQuantityRestService).deleteOrderedQuantity(any(UUID.class));

            ResponseEntity<BaseResponseDTO<Void>> response = 
                    orderedQuantityRestController.deleteOrderedQuantity(orderedQuantityId);

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertEquals("An error occurred while deleting ordered quantity", response.getBody().getMessage());

            verify(orderedQuantityRestService, times(1)).deleteOrderedQuantity(orderedQuantityId);
        }
    }

    // ==================== GET ORDERED QUANTITY BY ID TESTS ====================
    @Nested
    @DisplayName("getOrderedQuantityById Tests")
    class GetOrderedQuantityByIdTests {

        @Test
        @DisplayName("Should get ordered quantity by ID successfully")
        void getOrderedQuantityById_Success() {
            when(orderedQuantityRestService.getOrderedQuantityById(orderedQuantityId))
                    .thenReturn(orderedQuantityResponse);

            ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> response = 
                    orderedQuantityRestController.getOrderedQuantityById(orderedQuantityId);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Ordered quantity retrieved successfully", response.getBody().getMessage());
            assertEquals(orderedQuantityId, response.getBody().getData().getId());
            assertEquals("Garuda Indonesia Flight", response.getBody().getData().getActivityName());
            assertEquals(5, response.getBody().getData().getOrderedQuota());

            verify(orderedQuantityRestService, times(1)).getOrderedQuantityById(orderedQuantityId);
        }

        @Test
        @DisplayName("Should get ordered quantity with all fields")
        void getOrderedQuantityById_AllFields() {
            when(orderedQuantityRestService.getOrderedQuantityById(orderedQuantityId))
                    .thenReturn(orderedQuantityResponse);

            ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> response = 
                    orderedQuantityRestController.getOrderedQuantityById(orderedQuantityId);

            assertNotNull(response);
            OrderedQuantityResponseDTO data = response.getBody().getData();
            assertEquals("ACT-001", data.getActivityId());
            assertEquals(LocalDateTime.of(2024, 6, 1, 8, 0), data.getStartDate());
            assertEquals(LocalDateTime.of(2024, 6, 1, 10, 0), data.getEndDate());
            assertEquals(2000000L, data.getPrice());
            assertEquals(100, data.getQuota());
            assertEquals(10000000L, data.getTotal());
            assertFalse(data.getDeleted());

            verify(orderedQuantityRestService, times(1)).getOrderedQuantityById(orderedQuantityId);
        }

        @Test
        @DisplayName("Should get ordered quantity for different IDs")
        void getOrderedQuantityById_DifferentIds() {
            UUID anotherId = UUID.randomUUID();
            OrderedQuantityResponseDTO anotherResponse = OrderedQuantityResponseDTO.builder()
                    .id(anotherId)
                    .activityName("Hotel Booking")
                    .orderedQuota(2)
                    .build();
            when(orderedQuantityRestService.getOrderedQuantityById(anotherId)).thenReturn(anotherResponse);

            ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> response = 
                    orderedQuantityRestController.getOrderedQuantityById(anotherId);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(anotherId, response.getBody().getData().getId());
            assertEquals("Hotel Booking", response.getBody().getData().getActivityName());

            verify(orderedQuantityRestService, times(1)).getOrderedQuantityById(anotherId);
        }
    }
}
