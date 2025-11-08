package apap.ti._5.tour_package_2306219575_be.restcontroller;

import apap.ti._5.tour_package_2306219575_be.restdto.request.plan.CreatePlanRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.plan.UpdatePlanRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.CreatePlanResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.PlanDetailResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.PlanListResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restservice.PlanRestService;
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
class PlanRestControllerTest {

    @Mock
    private PlanRestService planRestService;

    @InjectMocks
    private PlanRestController planRestController;

    private UUID testPlanId;
    private String testPackageId;
    private CreatePlanRequestDTO createPlanDTO;
    private UpdatePlanRequestDTO updatePlanDTO;
    private CreatePlanResponseDTO createPlanResponseDTO;
    private PlanDetailResponseDTO planDetailResponseDTO;
    private PlanListResponseDTO planListResponseDTO;

    @BeforeEach
    void setUp() {
        testPlanId = UUID.randomUUID();
        testPackageId = "PACK-USER123-001";

        // Setup CreatePlanRequestDTO
        createPlanDTO = new CreatePlanRequestDTO();
        createPlanDTO.setPlanName("Test Plan");
        createPlanDTO.setActivityType("Culinary");
        createPlanDTO.setStartDate(LocalDateTime.of(2024, 1, 1, 10, 0));
        createPlanDTO.setEndDate(LocalDateTime.of(2024, 1, 1, 12, 0));
        createPlanDTO.setStartLocation("Jakarta");
        createPlanDTO.setEndLocation("Bandung");

        // Setup UpdatePlanRequestDTO
        updatePlanDTO = new UpdatePlanRequestDTO();
        updatePlanDTO.setPlanName("Updated Plan");
        updatePlanDTO.setStartDate(LocalDateTime.of(2024, 1, 2, 10, 0));
        updatePlanDTO.setEndDate(LocalDateTime.of(2024, 1, 2, 14, 0));
        updatePlanDTO.setStartLocation("Surabaya");
        updatePlanDTO.setEndLocation("Malang");

        // Setup CreatePlanResponseDTO
        createPlanResponseDTO = CreatePlanResponseDTO.builder()
                .id(testPlanId)
                .packageId(testPackageId)
                .planName("Test Plan")
                .activityType("Culinary")
                .startDate(LocalDateTime.of(2024, 1, 1, 10, 0))
                .endDate(LocalDateTime.of(2024, 1, 1, 12, 0))
                .startLocation("Jakarta")
                .endLocation("Bandung")
                .status("Pending")
                .price(0L)
                .build();

        // Setup PlanDetailResponseDTO
        planDetailResponseDTO = PlanDetailResponseDTO.builder()
                .id(testPlanId)
                .packageId(testPackageId)
                .planName("Test Plan")
                .activityType("Culinary")
                .startDate(LocalDateTime.of(2024, 1, 1, 10, 0))
                .endDate(LocalDateTime.of(2024, 1, 1, 12, 0))
                .startLocation("Jakarta")
                .endLocation("Bandung")
                .status("Pending")
                .price(500000L)
                .orderedQuantities(Arrays.asList())
                .build();

        // Setup PlanListResponseDTO
        planListResponseDTO = PlanListResponseDTO.builder()
                .id(testPlanId)
                .planName("Test Plan")
                .activityType("Culinary")
                .startDate(LocalDateTime.of(2024, 1, 1, 10, 0))
                .endDate(LocalDateTime.of(2024, 1, 1, 12, 0))
                .status("Pending")
                .price(500000L)
                .build();
    }

    // ===== CREATE PLAN TESTS =====
    
    @Test
    void testCreatePlan_Success() {
        when(planRestService.createPlan(eq(testPackageId), any(CreatePlanRequestDTO.class)))
                .thenReturn(createPlanResponseDTO);

        ResponseEntity<BaseResponseDTO<CreatePlanResponseDTO>> response = 
                planRestController.createPlan(testPackageId, createPlanDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(201, response.getBody().getStatus());
        assertEquals("Plan created successfully", response.getBody().getMessage());
        assertEquals(createPlanResponseDTO, response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(planRestService, times(1))
                .createPlan(eq(testPackageId), any(CreatePlanRequestDTO.class));
    }

    @Test
    void testCreatePlan_IllegalArgumentException() {
        when(planRestService.createPlan(eq(testPackageId), any(CreatePlanRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Package not found"));

        ResponseEntity<BaseResponseDTO<CreatePlanResponseDTO>> response = 
                planRestController.createPlan(testPackageId, createPlanDTO);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Package not found", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(planRestService, times(1))
                .createPlan(eq(testPackageId), any(CreatePlanRequestDTO.class));
    }

    @Test
    void testCreatePlan_RuntimeException() {
        when(planRestService.createPlan(eq(testPackageId), any(CreatePlanRequestDTO.class)))
                .thenThrow(new RuntimeException("Database error"));

        ResponseEntity<BaseResponseDTO<CreatePlanResponseDTO>> response = 
                planRestController.createPlan(testPackageId, createPlanDTO);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Failed to create plan"));
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(planRestService, times(1))
                .createPlan(eq(testPackageId), any(CreatePlanRequestDTO.class));
    }

    // ===== GET PLANS BY PACKAGE ID TESTS =====
    
    @Test
    void testGetPlansByPackageId_Success() {
        List<PlanListResponseDTO> plans = Arrays.asList(planListResponseDTO);
        when(planRestService.getPlansByPackageId(testPackageId)).thenReturn(plans);

        ResponseEntity<BaseResponseDTO<List<PlanListResponseDTO>>> response = 
                planRestController.getPlansByPackageId(testPackageId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getStatus());
        assertEquals("Successfully retrieved plans for package", response.getBody().getMessage());
        assertEquals(1, response.getBody().getData().size());
        assertNotNull(response.getBody().getTimestamp());

        verify(planRestService, times(1)).getPlansByPackageId(testPackageId);
    }

    @Test
    void testGetPlansByPackageId_IllegalArgumentException() {
        when(planRestService.getPlansByPackageId(testPackageId))
                .thenThrow(new IllegalArgumentException("Package not found"));

        ResponseEntity<BaseResponseDTO<List<PlanListResponseDTO>>> response = 
                planRestController.getPlansByPackageId(testPackageId);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().getStatus());
        assertEquals("Package not found", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(planRestService, times(1)).getPlansByPackageId(testPackageId);
    }

    @Test
    void testGetPlansByPackageId_RuntimeException() {
        when(planRestService.getPlansByPackageId(testPackageId))
                .thenThrow(new RuntimeException("Database error"));

        ResponseEntity<BaseResponseDTO<List<PlanListResponseDTO>>> response = 
                planRestController.getPlansByPackageId(testPackageId);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Failed to retrieve plans"));
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(planRestService, times(1)).getPlansByPackageId(testPackageId);
    }

    // ===== GET PLAN BY ID TESTS =====
    
    @Test
    void testGetPlanById_Success() {
        when(planRestService.getPlanById(testPlanId)).thenReturn(planDetailResponseDTO);

        ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                planRestController.getPlanById(testPlanId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getStatus());
        assertEquals("Successfully retrieved plan details", response.getBody().getMessage());
        assertEquals(planDetailResponseDTO, response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(planRestService, times(1)).getPlanById(testPlanId);
    }

    @Test
    void testGetPlanById_IllegalArgumentException() {
        when(planRestService.getPlanById(testPlanId))
                .thenThrow(new IllegalArgumentException("Plan not found"));

        ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                planRestController.getPlanById(testPlanId);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().getStatus());
        assertEquals("Plan not found", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(planRestService, times(1)).getPlanById(testPlanId);
    }

    @Test
    void testGetPlanById_RuntimeException() {
        when(planRestService.getPlanById(testPlanId))
                .thenThrow(new RuntimeException("Unexpected error"));

        ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                planRestController.getPlanById(testPlanId);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Failed to retrieve plan details"));
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(planRestService, times(1)).getPlanById(testPlanId);
    }

    // ===== GET PLAN FOR EDIT TESTS =====
    
    @Test
    void testGetPlanForEdit_Success() {
        when(planRestService.getPlanForEdit(testPlanId)).thenReturn(planDetailResponseDTO);

        ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                planRestController.getPlanForEdit(testPlanId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getStatus());
        assertEquals("Successfully retrieved plan for editing", response.getBody().getMessage());
        assertEquals(planDetailResponseDTO, response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(planRestService, times(1)).getPlanForEdit(testPlanId);
    }

    @Test
    void testGetPlanForEdit_IllegalArgumentException() {
        when(planRestService.getPlanForEdit(testPlanId))
                .thenThrow(new IllegalArgumentException("Plan not found"));

        ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                planRestController.getPlanForEdit(testPlanId);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().getStatus());
        assertEquals("Plan not found", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(planRestService, times(1)).getPlanForEdit(testPlanId);
    }

    @Test
    void testGetPlanForEdit_RuntimeException() {
        when(planRestService.getPlanForEdit(testPlanId))
                .thenThrow(new RuntimeException("Server error"));

        ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                planRestController.getPlanForEdit(testPlanId);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Failed to retrieve plan"));
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(planRestService, times(1)).getPlanForEdit(testPlanId);
    }

    // ===== UPDATE PLAN TESTS =====
    
    @Test
    void testUpdatePlan_Success() {
        PlanDetailResponseDTO updatedPlan = PlanDetailResponseDTO.builder()
                .id(testPlanId)
                .packageId(testPackageId)
                .planName("Updated Plan")
                .activityType("Tourism")
                .startDate(LocalDateTime.of(2024, 1, 2, 10, 0))
                .endDate(LocalDateTime.of(2024, 1, 2, 14, 0))
                .startLocation("Surabaya")
                .endLocation("Malang")
                .status("Pending")
                .price(750000L)
                .orderedQuantities(Arrays.asList())
                .build();

        when(planRestService.updatePlan(eq(testPlanId), any(UpdatePlanRequestDTO.class)))
                .thenReturn(updatedPlan);

        ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                planRestController.updatePlan(testPlanId, updatePlanDTO);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getStatus());
        assertEquals("Plan updated successfully", response.getBody().getMessage());
        assertEquals(updatedPlan, response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(planRestService, times(1))
                .updatePlan(eq(testPlanId), any(UpdatePlanRequestDTO.class));
    }

    @Test
    void testUpdatePlan_IllegalArgumentException() {
        when(planRestService.updatePlan(eq(testPlanId), any(UpdatePlanRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Plan name is required"));

        ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                planRestController.updatePlan(testPlanId, updatePlanDTO);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Plan name is required", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(planRestService, times(1))
                .updatePlan(eq(testPlanId), any(UpdatePlanRequestDTO.class));
    }

    @Test
    void testUpdatePlan_RuntimeException() {
        when(planRestService.updatePlan(eq(testPlanId), any(UpdatePlanRequestDTO.class)))
                .thenThrow(new RuntimeException("Database error"));

        ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                planRestController.updatePlan(testPlanId, updatePlanDTO);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Failed to update plan"));
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(planRestService, times(1))
                .updatePlan(eq(testPlanId), any(UpdatePlanRequestDTO.class));
    }

    // ===== DELETE PLAN TESTS =====
    
    @Test
    void testDeletePlan_Success() {
        PlanDetailResponseDTO deletedPlan = PlanDetailResponseDTO.builder()
                .id(testPlanId)
                .packageId(testPackageId)
                .planName("Test Plan")
                .activityType("Culinary")
                .startDate(LocalDateTime.of(2024, 1, 1, 10, 0))
                .endDate(LocalDateTime.of(2024, 1, 1, 12, 0))
                .startLocation("Jakarta")
                .endLocation("Bandung")
                .status("Deleted")
                .price(0L)
                .orderedQuantities(Arrays.asList())
                .build();

        when(planRestService.deletePlan(testPlanId)).thenReturn(deletedPlan);

        ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                planRestController.deletePlan(testPlanId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getStatus());
        assertEquals("Plan deleted successfully", response.getBody().getMessage());
        assertEquals(deletedPlan, response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(planRestService, times(1)).deletePlan(testPlanId);
    }

    @Test
    void testDeletePlan_IllegalArgumentException() {
        when(planRestService.deletePlan(testPlanId))
                .thenThrow(new IllegalArgumentException("Plan not found"));

        ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                planRestController.deletePlan(testPlanId);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Plan not found", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(planRestService, times(1)).deletePlan(testPlanId);
    }

    @Test
    void testDeletePlan_RuntimeException() {
        when(planRestService.deletePlan(testPlanId))
                .thenThrow(new RuntimeException("Database error"));

        ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                planRestController.deletePlan(testPlanId);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Failed to delete plan"));
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(planRestService, times(1)).deletePlan(testPlanId);
    }

    // ===== GET CREATE PLAN FORM TESTS =====
    
    @Test
    void testGetCreatePlanForm_Success() {
        CreatePlanResponseDTO formData = CreatePlanResponseDTO.builder()
                .packageId(testPackageId)
                .build();

        when(planRestService.getCreatePlanForm(testPackageId)).thenReturn(formData);

        ResponseEntity<BaseResponseDTO<CreatePlanResponseDTO>> response = 
                planRestController.getCreatePlanForm(testPackageId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getStatus());
        assertEquals("Create plan form data retrieved successfully", response.getBody().getMessage());
        assertEquals(formData, response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(planRestService, times(1)).getCreatePlanForm(testPackageId);
    }

    @Test
    void testGetCreatePlanForm_IllegalArgumentException() {
        when(planRestService.getCreatePlanForm(testPackageId))
                .thenThrow(new IllegalArgumentException("Package not found"));

        ResponseEntity<BaseResponseDTO<CreatePlanResponseDTO>> response = 
                planRestController.getCreatePlanForm(testPackageId);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Package not found", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(planRestService, times(1)).getCreatePlanForm(testPackageId);
    }

    @Test
    void testGetCreatePlanForm_RuntimeException() {
        when(planRestService.getCreatePlanForm(testPackageId))
                .thenThrow(new RuntimeException("Server error"));

        ResponseEntity<BaseResponseDTO<CreatePlanResponseDTO>> response = 
                planRestController.getCreatePlanForm(testPackageId);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Failed to get create plan form"));
        assertNull(response.getBody().getData());
        assertNotNull(response.getBody().getTimestamp());

        verify(planRestService, times(1)).getCreatePlanForm(testPackageId);
    }
}
