package apap.ti._5.tour_package_2306219575_be.restcontroller;

import apap.ti._5.tour_package_2306219575_be.restdto.request.orderedactivity.CreateOrderedQuantityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.orderedactivity.UpdateOrderedQuantityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.orderedquantity.OrderedQuantityResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restservice.OrderedQuantityRestService;
import org.junit.jupiter.api.BeforeEach;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderedQuantityRestControllerTest {

    @Mock
    private OrderedQuantityRestService orderedQuantityRestService;

    @InjectMocks
    private OrderedQuantityRestController orderedQuantityRestController;

    private UUID testOrderedQuantityId;
    private UUID testPlanId;
    private String testActivityId;
    private CreateOrderedQuantityRequestDTO createDTO;
    private UpdateOrderedQuantityRequestDTO updateDTO;
    private OrderedQuantityResponseDTO orderedQuantityResponseDTO;

    @BeforeEach
    void setUp() {
        testOrderedQuantityId = UUID.randomUUID();
        testPlanId = UUID.randomUUID();
        testActivityId ="koboy123";

        // Setup CreateOrderedQuantityRequestDTO
        createDTO = new CreateOrderedQuantityRequestDTO();
        createDTO.setPlanId(testPlanId);
        createDTO.setActivityId(testActivityId);
        createDTO.setOrderedQuota(5);

        // Setup UpdateOrderedQuantityRequestDTO
        updateDTO = new UpdateOrderedQuantityRequestDTO();
        updateDTO.setOrderedQuota(10);

        // Setup OrderedQuantityResponseDTO
        orderedQuantityResponseDTO = OrderedQuantityResponseDTO.builder()
                .id(testOrderedQuantityId)
                .activityId(testActivityId)
                .activityName("Test Activity")
                .startDate(LocalDateTime.of(2024, 1, 1, 10, 0))
                .endDate(LocalDateTime.of(2024, 1, 1, 12, 0))
                .price(100000L)
                .quota(20)
                .orderedQuota(5)
                .total(500000L)
                .deleted(false)
                .build();
    }

    // ===== GET ORDERED ACTIVITIES BY PLAN TESTS =====
    
    @Test
    void testGetOrderedActivitiesByPlan_Success() {
        List<OrderedQuantityResponseDTO> orderedActivities = Arrays.asList(orderedQuantityResponseDTO);
        when(orderedQuantityRestService.getOrderedActivitiesByPlan(testPlanId))
                .thenReturn(orderedActivities);

        ResponseEntity<BaseResponseDTO<List<OrderedQuantityResponseDTO>>> response = 
                orderedQuantityRestController.getOrderedActivitiesByPlan(testPlanId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getStatus());
        assertEquals("Ordered activities retrieved successfully", response.getBody().getMessage());
        assertEquals(1, response.getBody().getData().size());
        assertNotNull(response.getBody().getTimestamp());

        verify(orderedQuantityRestService, times(1)).getOrderedActivitiesByPlan(testPlanId);
    }

    @Test
    void testGetOrderedActivitiesByPlan_RuntimeException() {
        when(orderedQuantityRestService.getOrderedActivitiesByPlan(testPlanId))
                .thenThrow(new RuntimeException("Database error"));

        ResponseEntity<BaseResponseDTO<List<OrderedQuantityResponseDTO>>> response = 
                orderedQuantityRestController.getOrderedActivitiesByPlan(testPlanId);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().getStatus());
        assertEquals("An error occurred while retrieving ordered activities", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(orderedQuantityRestService, times(1)).getOrderedActivitiesByPlan(testPlanId);
    }

    // ===== ADD ORDERED QUANTITY TO PLAN TESTS =====
    
    @Test
    void testAddOrderedQuantityToPlan_Success() {
        when(orderedQuantityRestService.addOrderedQuantityToPlan(any(CreateOrderedQuantityRequestDTO.class)))
                .thenReturn(orderedQuantityResponseDTO);

        ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> response = 
                orderedQuantityRestController.addOrderedQuantityToPlan(createDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(201, response.getBody().getStatus());
        assertEquals("Activity added to plan successfully", response.getBody().getMessage());
        assertEquals(orderedQuantityResponseDTO, response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(orderedQuantityRestService, times(1))
                .addOrderedQuantityToPlan(any(CreateOrderedQuantityRequestDTO.class));
    }

    @Test
    void testAddOrderedQuantityToPlan_IllegalArgumentException() {
        when(orderedQuantityRestService.addOrderedQuantityToPlan(any(CreateOrderedQuantityRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Plan not found"));

        ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> response = 
                orderedQuantityRestController.addOrderedQuantityToPlan(createDTO);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Plan not found", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(orderedQuantityRestService, times(1))
                .addOrderedQuantityToPlan(any(CreateOrderedQuantityRequestDTO.class));
    }

    @Test
    void testAddOrderedQuantityToPlan_RuntimeException() {
        when(orderedQuantityRestService.addOrderedQuantityToPlan(any(CreateOrderedQuantityRequestDTO.class)))
                .thenThrow(new RuntimeException("Database error"));

        ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> response = 
                orderedQuantityRestController.addOrderedQuantityToPlan(createDTO);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().getStatus());
        assertEquals("An error occurred while adding activity to plan", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(orderedQuantityRestService, times(1))
                .addOrderedQuantityToPlan(any(CreateOrderedQuantityRequestDTO.class));
    }

    // ===== UPDATE ORDERED QUANTITY TESTS =====
    
    @Test
    void testUpdateOrderedQuantity_Success() {
        OrderedQuantityResponseDTO updatedDTO = OrderedQuantityResponseDTO.builder()
                .id(testOrderedQuantityId)
                .activityId(testActivityId)
                .activityName("Test Activity")
                .startDate(LocalDateTime.of(2024, 1, 1, 10, 0))
                .endDate(LocalDateTime.of(2024, 1, 1, 12, 0))
                .price(100000L)
                .quota(20)
                .orderedQuota(10)
                .total(1000000L)
                .deleted(false)
                .build();

        when(orderedQuantityRestService.updateOrderedQuantity(eq(testOrderedQuantityId), any(UpdateOrderedQuantityRequestDTO.class)))
                .thenReturn(updatedDTO);

        ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> response = 
                orderedQuantityRestController.updateOrderedQuantity(testOrderedQuantityId, updateDTO);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getStatus());
        assertEquals("Ordered quantity updated successfully", response.getBody().getMessage());
        assertEquals(updatedDTO, response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(orderedQuantityRestService, times(1))
                .updateOrderedQuantity(eq(testOrderedQuantityId), any(UpdateOrderedQuantityRequestDTO.class));
    }

    @Test
    void testUpdateOrderedQuantity_IllegalArgumentException() {
        when(orderedQuantityRestService.updateOrderedQuantity(eq(testOrderedQuantityId), any(UpdateOrderedQuantityRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Ordered quantity not found"));

        ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> response = 
                orderedQuantityRestController.updateOrderedQuantity(testOrderedQuantityId, updateDTO);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Ordered quantity not found", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(orderedQuantityRestService, times(1))
                .updateOrderedQuantity(eq(testOrderedQuantityId), any(UpdateOrderedQuantityRequestDTO.class));
    }

    @Test
    void testUpdateOrderedQuantity_RuntimeException() {
        when(orderedQuantityRestService.updateOrderedQuantity(eq(testOrderedQuantityId), any(UpdateOrderedQuantityRequestDTO.class)))
                .thenThrow(new RuntimeException("Database error"));

        ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> response = 
                orderedQuantityRestController.updateOrderedQuantity(testOrderedQuantityId, updateDTO);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().getStatus());
        assertEquals("An error occurred while updating ordered quantity", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(orderedQuantityRestService, times(1))
                .updateOrderedQuantity(eq(testOrderedQuantityId), any(UpdateOrderedQuantityRequestDTO.class));
    }

    // ===== DELETE ORDERED QUANTITY TESTS =====
    
    @Test
    void testDeleteOrderedQuantity_Success() {
        doNothing().when(orderedQuantityRestService).deleteOrderedQuantity(testOrderedQuantityId);

        ResponseEntity<BaseResponseDTO<Void>> response = 
                orderedQuantityRestController.deleteOrderedQuantity(testOrderedQuantityId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getStatus());
        assertEquals("Ordered quantity deleted successfully", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(orderedQuantityRestService, times(1)).deleteOrderedQuantity(testOrderedQuantityId);
    }

    @Test
    void testDeleteOrderedQuantity_IllegalArgumentException() {
        doThrow(new IllegalArgumentException("Ordered quantity not found"))
                .when(orderedQuantityRestService).deleteOrderedQuantity(testOrderedQuantityId);

        ResponseEntity<BaseResponseDTO<Void>> response = 
                orderedQuantityRestController.deleteOrderedQuantity(testOrderedQuantityId);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Ordered quantity not found", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(orderedQuantityRestService, times(1)).deleteOrderedQuantity(testOrderedQuantityId);
    }

    @Test
    void testDeleteOrderedQuantity_RuntimeException() {
        doThrow(new RuntimeException("Database error"))
                .when(orderedQuantityRestService).deleteOrderedQuantity(testOrderedQuantityId);

        ResponseEntity<BaseResponseDTO<Void>> response = 
                orderedQuantityRestController.deleteOrderedQuantity(testOrderedQuantityId);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().getStatus());
        assertEquals("An error occurred while deleting ordered quantity", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(orderedQuantityRestService, times(1)).deleteOrderedQuantity(testOrderedQuantityId);
    }

    // ===== GET ORDERED QUANTITY BY ID TESTS =====
    
    @Test
    void testGetOrderedQuantityById_Success() {
        when(orderedQuantityRestService.getOrderedQuantityById(testOrderedQuantityId))
                .thenReturn(orderedQuantityResponseDTO);

        ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> response = 
                orderedQuantityRestController.getOrderedQuantityById(testOrderedQuantityId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getStatus());
        assertEquals("Ordered quantity retrieved successfully", response.getBody().getMessage());
        assertEquals(orderedQuantityResponseDTO, response.getBody().getData());

        verify(orderedQuantityRestService, times(1)).getOrderedQuantityById(testOrderedQuantityId);
    }
}
