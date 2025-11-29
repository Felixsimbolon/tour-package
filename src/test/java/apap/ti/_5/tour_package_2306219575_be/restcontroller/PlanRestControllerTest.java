package apap.ti._5.tour_package_2306219575_be.restcontroller;

import apap.ti._5.tour_package_2306219575_be.restdto.request.plan.CreatePlanRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.plan.UpdatePlanRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.CreatePlanResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.PlanDetailResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.PlanListResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restservice.PlanRestService;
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
class PlanRestControllerTest {

    @Mock
    private PlanRestService planRestService;

    @InjectMocks
    private PlanRestController planRestController;

    private UUID planId;
    private String packageId;
    private CreatePlanResponseDTO createPlanResponse;
    private PlanDetailResponseDTO planDetail;
    private PlanListResponseDTO planList;
    private CreatePlanRequestDTO createRequest;
    private UpdatePlanRequestDTO updateRequest;

    @BeforeEach
    void setUp() {
        planId = UUID.randomUUID();
        packageId = "PKG-001";

        createPlanResponse = CreatePlanResponseDTO.builder()
                .id(planId)
                .planName("Day 1 - Bali Tour")
                .activityType("Flight")
                .price(2000000L)
                .startDate(LocalDateTime.of(2024, 6, 1, 8, 0))
                .endDate(LocalDateTime.of(2024, 6, 1, 12, 0))
                .startLocation("Jakarta")
                .endLocation("Bali")
                .status("Active")
                .packageId(packageId)
                .build();

        planDetail = PlanDetailResponseDTO.builder()
                .id(planId)
                .planName("Day 1 - Bali Tour")
                .activityType("Flight")
                .price(2000000L)
                .startDate(LocalDateTime.of(2024, 6, 1, 8, 0))
                .endDate(LocalDateTime.of(2024, 6, 1, 12, 0))
                .startLocation("Jakarta")
                .endLocation("Bali")
                .status("Active")
                .packageId(packageId)
                .packageName("Bali Tour Package")
                .packageStatus("Pending")
                .orderedQuantities(Arrays.asList())
                .build();

        planList = PlanListResponseDTO.builder()
                .id(planId)
                .planName("Day 1 - Bali Tour")
                .activityType("Flight")
                .price(2000000L)
                .startDate(LocalDateTime.of(2024, 6, 1, 8, 0))
                .endDate(LocalDateTime.of(2024, 6, 1, 12, 0))
                .startLocation("Jakarta")
                .endLocation("Bali")
                .status("Active")
                .activitiesCount(3)
                .build();

        createRequest = new CreatePlanRequestDTO();
        createRequest.setPlanName("Day 1 - Bali Tour");
        createRequest.setActivityType("Flight");
        createRequest.setStartDate(LocalDateTime.of(2024, 6, 1, 8, 0));
        createRequest.setEndDate(LocalDateTime.of(2024, 6, 1, 12, 0));
        createRequest.setStartLocation("Jakarta");
        createRequest.setEndLocation("Bali");

        updateRequest = new UpdatePlanRequestDTO();
        updateRequest.setPlanName("Day 1 - Updated Bali Tour");
        updateRequest.setStartDate(LocalDateTime.of(2024, 6, 2, 8, 0));
        updateRequest.setEndDate(LocalDateTime.of(2024, 6, 2, 12, 0));
        updateRequest.setStartLocation("Surabaya");
        updateRequest.setEndLocation("Bali");
    }

    // ==================== CREATE PLAN TESTS ====================
    @Nested
    @DisplayName("createPlan Tests")
    class CreatePlanTests {

        @Test
        @DisplayName("Should create plan successfully")
        void createPlan_Success() {
            when(planRestService.createPlan(eq(packageId), any(CreatePlanRequestDTO.class)))
                    .thenReturn(createPlanResponse);

            ResponseEntity<BaseResponseDTO<CreatePlanResponseDTO>> response = 
                    planRestController.createPlan(packageId, createRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            assertEquals(HttpStatus.CREATED.value(), response.getBody().getStatus());
            assertEquals("Plan created successfully", response.getBody().getMessage());
            assertEquals(planId, response.getBody().getData().getId());
            assertEquals("Day 1 - Bali Tour", response.getBody().getData().getPlanName());
            assertNotNull(response.getBody().getTimestamp());

            verify(planRestService, times(1)).createPlan(eq(packageId), any(CreatePlanRequestDTO.class));
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when IllegalArgumentException")
        void createPlan_BadRequest() {
            when(planRestService.createPlan(anyString(), any(CreatePlanRequestDTO.class)))
                    .thenThrow(new IllegalArgumentException("Package not found"));

            ResponseEntity<BaseResponseDTO<CreatePlanResponseDTO>> response = 
                    planRestController.createPlan(packageId, createRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
            assertEquals("Package not found", response.getBody().getMessage());
            assertNull(response.getBody().getData());

            verify(planRestService, times(1)).createPlan(anyString(), any(CreatePlanRequestDTO.class));
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void createPlan_InternalServerError() {
            when(planRestService.createPlan(anyString(), any(CreatePlanRequestDTO.class)))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseEntity<BaseResponseDTO<CreatePlanResponseDTO>> response = 
                    planRestController.createPlan(packageId, createRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("Failed to create plan"));
            assertNull(response.getBody().getData());

            verify(planRestService, times(1)).createPlan(anyString(), any(CreatePlanRequestDTO.class));
        }
    }

    // ==================== GET PLANS BY PACKAGE ID TESTS ====================
    @Nested
    @DisplayName("getPlansByPackageId Tests")
    class GetPlansByPackageIdTests {

        @Test
        @DisplayName("Should get plans by package ID successfully")
        void getPlansByPackageId_Success() {
            List<PlanListResponseDTO> plans = Arrays.asList(planList);
            when(planRestService.getPlansByPackageId(packageId)).thenReturn(plans);

            ResponseEntity<BaseResponseDTO<List<PlanListResponseDTO>>> response = 
                    planRestController.getPlansByPackageId(packageId);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Successfully retrieved plans for package", response.getBody().getMessage());
            assertEquals(1, response.getBody().getData().size());
            assertEquals(planId, response.getBody().getData().get(0).getId());

            verify(planRestService, times(1)).getPlansByPackageId(packageId);
        }

        @Test
        @DisplayName("Should return empty list when no plans")
        void getPlansByPackageId_Empty() {
            when(planRestService.getPlansByPackageId(packageId)).thenReturn(Arrays.asList());

            ResponseEntity<BaseResponseDTO<List<PlanListResponseDTO>>> response = 
                    planRestController.getPlansByPackageId(packageId);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertTrue(response.getBody().getData().isEmpty());

            verify(planRestService, times(1)).getPlansByPackageId(packageId);
        }

        @Test
        @DisplayName("Should return NOT_FOUND when package not found")
        void getPlansByPackageId_NotFound() {
            when(planRestService.getPlansByPackageId("INVALID"))
                    .thenThrow(new IllegalArgumentException("Package not found"));

            ResponseEntity<BaseResponseDTO<List<PlanListResponseDTO>>> response = 
                    planRestController.getPlansByPackageId("INVALID");

            assertNotNull(response);
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
            assertEquals("Package not found", response.getBody().getMessage());

            verify(planRestService, times(1)).getPlansByPackageId("INVALID");
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void getPlansByPackageId_InternalServerError() {
            when(planRestService.getPlansByPackageId(anyString()))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseEntity<BaseResponseDTO<List<PlanListResponseDTO>>> response = 
                    planRestController.getPlansByPackageId(packageId);

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("Failed to retrieve plans"));

            verify(planRestService, times(1)).getPlansByPackageId(packageId);
        }
    }

    // ==================== GET PLAN BY ID TESTS ====================
    @Nested
    @DisplayName("getPlanById Tests")
    class GetPlanByIdTests {

        @Test
        @DisplayName("Should get plan by ID successfully")
        void getPlanById_Success() {
            when(planRestService.getPlanById(planId)).thenReturn(planDetail);

            ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                    planRestController.getPlanById(planId);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Successfully retrieved plan details", response.getBody().getMessage());
            assertEquals(planId, response.getBody().getData().getId());
            assertEquals("Day 1 - Bali Tour", response.getBody().getData().getPlanName());

            verify(planRestService, times(1)).getPlanById(planId);
        }

        @Test
        @DisplayName("Should return NOT_FOUND when plan not found")
        void getPlanById_NotFound() {
            UUID invalidId = UUID.randomUUID();
            when(planRestService.getPlanById(invalidId))
                    .thenThrow(new IllegalArgumentException("Plan not found"));

            ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                    planRestController.getPlanById(invalidId);

            assertNotNull(response);
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
            assertEquals("Plan not found", response.getBody().getMessage());
            assertNull(response.getBody().getData());

            verify(planRestService, times(1)).getPlanById(invalidId);
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void getPlanById_InternalServerError() {
            when(planRestService.getPlanById(any(UUID.class)))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                    planRestController.getPlanById(planId);

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("Failed to retrieve plan details"));

            verify(planRestService, times(1)).getPlanById(planId);
        }
    }

    // ==================== GET PLAN FOR EDIT TESTS ====================
    @Nested
    @DisplayName("getPlanForEdit Tests")
    class GetPlanForEditTests {

        @Test
        @DisplayName("Should get plan for edit successfully")
        void getPlanForEdit_Success() {
            when(planRestService.getPlanForEdit(planId)).thenReturn(planDetail);

            ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                    planRestController.getPlanForEdit(planId);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Successfully retrieved plan for editing", response.getBody().getMessage());
            assertEquals(planId, response.getBody().getData().getId());

            verify(planRestService, times(1)).getPlanForEdit(planId);
        }

        @Test
        @DisplayName("Should return NOT_FOUND when plan not found")
        void getPlanForEdit_NotFound() {
            UUID invalidId = UUID.randomUUID();
            when(planRestService.getPlanForEdit(invalidId))
                    .thenThrow(new IllegalArgumentException("Plan not found"));

            ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                    planRestController.getPlanForEdit(invalidId);

            assertNotNull(response);
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
            assertEquals("Plan not found", response.getBody().getMessage());

            verify(planRestService, times(1)).getPlanForEdit(invalidId);
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void getPlanForEdit_InternalServerError() {
            when(planRestService.getPlanForEdit(any(UUID.class)))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                    planRestController.getPlanForEdit(planId);

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("Failed to retrieve plan"));

            verify(planRestService, times(1)).getPlanForEdit(planId);
        }
    }

    // ==================== UPDATE PLAN TESTS ====================
    @Nested
    @DisplayName("updatePlan Tests")
    class UpdatePlanTests {

        @Test
        @DisplayName("Should update plan successfully")
        void updatePlan_Success() {
            PlanDetailResponseDTO updatedPlan = PlanDetailResponseDTO.builder()
                    .id(planId)
                    .planName("Day 1 - Updated Bali Tour")
                    .startLocation("Surabaya")
                    .endLocation("Bali")
                    .build();
            when(planRestService.updatePlan(eq(planId), any(UpdatePlanRequestDTO.class)))
                    .thenReturn(updatedPlan);

            ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                    planRestController.updatePlan(planId, updateRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Plan updated successfully", response.getBody().getMessage());
            assertEquals("Day 1 - Updated Bali Tour", response.getBody().getData().getPlanName());

            verify(planRestService, times(1)).updatePlan(eq(planId), any(UpdatePlanRequestDTO.class));
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when IllegalArgumentException")
        void updatePlan_BadRequest() {
            when(planRestService.updatePlan(any(UUID.class), any(UpdatePlanRequestDTO.class)))
                    .thenThrow(new IllegalArgumentException("Invalid plan data"));

            ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                    planRestController.updatePlan(planId, updateRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Invalid plan data", response.getBody().getMessage());

            verify(planRestService, times(1)).updatePlan(any(UUID.class), any(UpdatePlanRequestDTO.class));
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void updatePlan_InternalServerError() {
            when(planRestService.updatePlan(any(UUID.class), any(UpdatePlanRequestDTO.class)))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                    planRestController.updatePlan(planId, updateRequest);

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("Failed to update plan"));

            verify(planRestService, times(1)).updatePlan(any(UUID.class), any(UpdatePlanRequestDTO.class));
        }
    }

    // ==================== DELETE PLAN TESTS ====================
    @Nested
    @DisplayName("deletePlan Tests")
    class DeletePlanTests {

        @Test
        @DisplayName("Should delete plan successfully")
        void deletePlan_Success() {
            when(planRestService.deletePlan(planId)).thenReturn(planDetail);

            ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                    planRestController.deletePlan(planId);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Plan deleted successfully", response.getBody().getMessage());
            assertEquals(planId, response.getBody().getData().getId());

            verify(planRestService, times(1)).deletePlan(planId);
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when IllegalArgumentException")
        void deletePlan_BadRequest() {
            UUID invalidId = UUID.randomUUID();
            when(planRestService.deletePlan(invalidId))
                    .thenThrow(new IllegalArgumentException("Plan not found"));

            ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                    planRestController.deletePlan(invalidId);

            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Plan not found", response.getBody().getMessage());

            verify(planRestService, times(1)).deletePlan(invalidId);
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void deletePlan_InternalServerError() {
            when(planRestService.deletePlan(any(UUID.class)))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> response = 
                    planRestController.deletePlan(planId);

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("Failed to delete plan"));

            verify(planRestService, times(1)).deletePlan(planId);
        }
    }

    // ==================== GET CREATE PLAN FORM TESTS ====================
    @Nested
    @DisplayName("getCreatePlanForm Tests")
    class GetCreatePlanFormTests {

        @Test
        @DisplayName("Should get create plan form successfully")
        void getCreatePlanForm_Success() {
            when(planRestService.getCreatePlanForm(packageId)).thenReturn(createPlanResponse);

            ResponseEntity<BaseResponseDTO<CreatePlanResponseDTO>> response = 
                    planRestController.getCreatePlanForm(packageId);

            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Create plan form data retrieved successfully", response.getBody().getMessage());
            assertEquals(packageId, response.getBody().getData().getPackageId());

            verify(planRestService, times(1)).getCreatePlanForm(packageId);
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when package not found")
        void getCreatePlanForm_BadRequest() {
            when(planRestService.getCreatePlanForm("INVALID"))
                    .thenThrow(new IllegalArgumentException("Package not found or not in Pending status"));

            ResponseEntity<BaseResponseDTO<CreatePlanResponseDTO>> response = 
                    planRestController.getCreatePlanForm("INVALID");

            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Package not found or not in Pending status", response.getBody().getMessage());

            verify(planRestService, times(1)).getCreatePlanForm("INVALID");
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception occurs")
        void getCreatePlanForm_InternalServerError() {
            when(planRestService.getCreatePlanForm(anyString()))
                    .thenThrow(new RuntimeException("Database error"));

            ResponseEntity<BaseResponseDTO<CreatePlanResponseDTO>> response = 
                    planRestController.getCreatePlanForm(packageId);

            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("Failed to get create plan form"));

            verify(planRestService, times(1)).getCreatePlanForm(packageId);
        }
    }
}
