package apap.ti._5.tour_package_2306219575_be.restcontroller;

import apap.ti._5.tour_package_2306219575_be.restdto.request.activity.CreateActivityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.activity.UpdateActivityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.activity.ActivityResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restservice.ActivityRestService;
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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActivityRestControllerTest {

    @Mock
    private ActivityRestService activityRestService;

    @InjectMocks
    private ActivityRestController activityRestController;

    private ActivityResponseDTO activityResponseDTO;
    private CreateActivityRequestDTO createActivityRequestDTO;
    private UpdateActivityRequestDTO updateActivityRequestDTO;
    private UUID planId;

    @BeforeEach
    void setUp() {
        planId = UUID.randomUUID();

        activityResponseDTO = ActivityResponseDTO.builder()
                .id("ACT-001")
                .activityName("Garuda Indonesia Flight")
                .activityItem("Flight Ticket")
                .capacity(100)
                .price(2000000L)
                .activityType("Flight")
                .startDate(LocalDateTime.of(2024, 1, 15, 8, 0))
                .endDate(LocalDateTime.of(2024, 1, 15, 10, 0))
                .startLocation("Jakarta")
                .endLocation("Bali")
                .createdBy(UUID.randomUUID().toString())
                .build();

        createActivityRequestDTO = new CreateActivityRequestDTO();
        createActivityRequestDTO.setActivityName("Garuda Indonesia Flight");
        createActivityRequestDTO.setActivityItem("Flight Ticket");
        createActivityRequestDTO.setCapacity(100);
        createActivityRequestDTO.setPrice(2000000L);
        createActivityRequestDTO.setActivityType("Flight");
        createActivityRequestDTO.setStartDate(LocalDateTime.of(2024, 1, 15, 8, 0));
        createActivityRequestDTO.setEndDate(LocalDateTime.of(2024, 1, 15, 10, 0));
        createActivityRequestDTO.setStartLocation("Jakarta");
        createActivityRequestDTO.setEndLocation("Bali");

        updateActivityRequestDTO = new UpdateActivityRequestDTO();
        updateActivityRequestDTO.setActivityName("Updated Flight");
        updateActivityRequestDTO.setActivityItem("Flight Ticket Premium");
        updateActivityRequestDTO.setCapacity(150);
        updateActivityRequestDTO.setPrice(2500000L);
        updateActivityRequestDTO.setStartDate(LocalDateTime.of(2024, 1, 16, 8, 0));
        updateActivityRequestDTO.setEndDate(LocalDateTime.of(2024, 1, 16, 10, 0));
        updateActivityRequestDTO.setStartLocation("Jakarta");
        updateActivityRequestDTO.setEndLocation("Surabaya");
    }

    @Nested
    @DisplayName("getActivitiesForPlan Tests")
    class GetActivitiesForPlanTests {

        @Test
        @DisplayName("Should return activities for plan successfully")
        void testGetActivitiesForPlanSuccess() {
            // Arrange
            List<ActivityResponseDTO> activities = List.of(activityResponseDTO);
            when(activityRestService.getActivitiesForPlan(planId)).thenReturn(activities);

            // Act
            ResponseEntity<BaseResponseDTO<List<ActivityResponseDTO>>> response = 
                    activityRestController.getActivitiesForPlan(planId);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
            assertEquals("Activities retrieved successfully", response.getBody().getMessage());
            assertEquals(1, response.getBody().getData().size());
            assertNotNull(response.getBody().getTimestamp());

            verify(activityRestService, times(1)).getActivitiesForPlan(planId);
        }

        @Test
        @DisplayName("Should return empty list when no activities for plan")
        void testGetActivitiesForPlanEmpty() {
            // Arrange
            when(activityRestService.getActivitiesForPlan(planId)).thenReturn(new ArrayList<>());

            // Act
            ResponseEntity<BaseResponseDTO<List<ActivityResponseDTO>>> response = 
                    activityRestController.getActivitiesForPlan(planId);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(0, response.getBody().getData().size());

            verify(activityRestService, times(1)).getActivitiesForPlan(planId);
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when IllegalArgumentException thrown")
        void testGetActivitiesForPlanBadRequest() {
            // Arrange
            when(activityRestService.getActivitiesForPlan(planId))
                    .thenThrow(new IllegalArgumentException("Plan not found"));

            // Act
            ResponseEntity<BaseResponseDTO<List<ActivityResponseDTO>>> response = 
                    activityRestController.getActivitiesForPlan(planId);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
            assertEquals("Plan not found", response.getBody().getMessage());
            assertNull(response.getBody().getData());

            verify(activityRestService, times(1)).getActivitiesForPlan(planId);
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception thrown")
        void testGetActivitiesForPlanInternalError() {
            // Arrange
            when(activityRestService.getActivitiesForPlan(planId))
                    .thenThrow(new RuntimeException("Database error"));

            // Act
            ResponseEntity<BaseResponseDTO<List<ActivityResponseDTO>>> response = 
                    activityRestController.getActivitiesForPlan(planId);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getBody().getStatus());
            assertEquals("An error occurred while retrieving activities", response.getBody().getMessage());
            assertNull(response.getBody().getData());

            verify(activityRestService, times(1)).getActivitiesForPlan(planId);
        }
    }

    @Nested
    @DisplayName("getAllActivities Tests")
    class GetAllActivitiesTests {

        @Test
        @DisplayName("Should return all activities successfully without filters")
        void testGetAllActivitiesSuccess() {
            // Arrange
            List<ActivityResponseDTO> activities = List.of(activityResponseDTO);
            when(activityRestService.getAllActivities(null, null, null, null, false))
                    .thenReturn(activities);

            // Act
            ResponseEntity<BaseResponseDTO<List<ActivityResponseDTO>>> response = 
                    activityRestController.getAllActivities(null, null, null, null, false);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("All activities retrieved successfully", response.getBody().getMessage());
            assertEquals(1, response.getBody().getData().size());

            verify(activityRestService, times(1)).getAllActivities(null, null, null, null, false);
        }

        @Test
        @DisplayName("Should return activities with activity type filter")
        void testGetAllActivitiesWithActivityTypeFilter() {
            // Arrange
            List<ActivityResponseDTO> activities = List.of(activityResponseDTO);
            when(activityRestService.getAllActivities("Flight", null, null, null, false))
                    .thenReturn(activities);

            // Act
            ResponseEntity<BaseResponseDTO<List<ActivityResponseDTO>>> response = 
                    activityRestController.getAllActivities("Flight", null, null, null, false);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(1, response.getBody().getData().size());

            verify(activityRestService, times(1)).getAllActivities("Flight", null, null, null, false);
        }

        @Test
        @DisplayName("Should return activities with location filters")
        void testGetAllActivitiesWithLocationFilters() {
            // Arrange
            List<ActivityResponseDTO> activities = List.of(activityResponseDTO);
            when(activityRestService.getAllActivities(null, "Jakarta", "Bali", null, false))
                    .thenReturn(activities);

            // Act
            ResponseEntity<BaseResponseDTO<List<ActivityResponseDTO>>> response = 
                    activityRestController.getAllActivities(null, "Jakarta", "Bali", null, false);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(1, response.getBody().getData().size());

            verify(activityRestService, times(1)).getAllActivities(null, "Jakarta", "Bali", null, false);
        }

        @Test
        @DisplayName("Should return activities with search filter")
        void testGetAllActivitiesWithSearchFilter() {
            // Arrange
            List<ActivityResponseDTO> activities = List.of(activityResponseDTO);
            when(activityRestService.getAllActivities(null, null, null, "Garuda", false))
                    .thenReturn(activities);

            // Act
            ResponseEntity<BaseResponseDTO<List<ActivityResponseDTO>>> response = 
                    activityRestController.getAllActivities(null, null, null, "Garuda", false);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(1, response.getBody().getData().size());

            verify(activityRestService, times(1)).getAllActivities(null, null, null, "Garuda", false);
        }

        @Test
        @DisplayName("Should return activities including deleted")
        void testGetAllActivitiesIncludeDeleted() {
            // Arrange
            List<ActivityResponseDTO> activities = List.of(activityResponseDTO);
            when(activityRestService.getAllActivities(null, null, null, null, true))
                    .thenReturn(activities);

            // Act
            ResponseEntity<BaseResponseDTO<List<ActivityResponseDTO>>> response = 
                    activityRestController.getAllActivities(null, null, null, null, true);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());

            verify(activityRestService, times(1)).getAllActivities(null, null, null, null, true);
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception thrown")
        void testGetAllActivitiesInternalError() {
            // Arrange
            when(activityRestService.getAllActivities(any(), any(), any(), any(), anyBoolean()))
                    .thenThrow(new RuntimeException("Database error"));

            // Act
            ResponseEntity<BaseResponseDTO<List<ActivityResponseDTO>>> response = 
                    activityRestController.getAllActivities(null, null, null, null, false);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("Failed to retrieve activities"));

            verify(activityRestService, times(1)).getAllActivities(null, null, null, null, false);
        }

        @Test
        @DisplayName("Should return activities with all filters combined")
        void testGetAllActivitiesWithAllFilters() {
            // Arrange
            List<ActivityResponseDTO> activities = List.of(activityResponseDTO);
            when(activityRestService.getAllActivities("Flight", "Jakarta", "Bali", "Garuda", true))
                    .thenReturn(activities);

            // Act
            ResponseEntity<BaseResponseDTO<List<ActivityResponseDTO>>> response = 
                    activityRestController.getAllActivities("Flight", "Jakarta", "Bali", "Garuda", true);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());

            verify(activityRestService, times(1)).getAllActivities("Flight", "Jakarta", "Bali", "Garuda", true);
        }
    }

    @Nested
    @DisplayName("createActivity Tests")
    class CreateActivityTests {

        @Test
        @DisplayName("Should create activity successfully")
        void testCreateActivitySuccess() {
            // Arrange
            when(activityRestService.createActivity(any(CreateActivityRequestDTO.class)))
                    .thenReturn(activityResponseDTO);

            // Act
            ResponseEntity<BaseResponseDTO<ActivityResponseDTO>> response = 
                    activityRestController.createActivity(createActivityRequestDTO);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            assertEquals(HttpStatus.CREATED.value(), response.getBody().getStatus());
            assertEquals("Activity created successfully", response.getBody().getMessage());
            assertNotNull(response.getBody().getData());
            assertEquals("ACT-001", response.getBody().getData().getId());

            verify(activityRestService, times(1)).createActivity(any(CreateActivityRequestDTO.class));
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when IllegalArgumentException thrown")
        void testCreateActivityBadRequest() {
            // Arrange
            when(activityRestService.createActivity(any(CreateActivityRequestDTO.class)))
                    .thenThrow(new IllegalArgumentException("Invalid activity data"));

            // Act
            ResponseEntity<BaseResponseDTO<ActivityResponseDTO>> response = 
                    activityRestController.createActivity(createActivityRequestDTO);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
            assertEquals("Invalid activity data", response.getBody().getMessage());
            assertNull(response.getBody().getData());

            verify(activityRestService, times(1)).createActivity(any(CreateActivityRequestDTO.class));
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception thrown")
        void testCreateActivityInternalError() {
            // Arrange
            when(activityRestService.createActivity(any(CreateActivityRequestDTO.class)))
                    .thenThrow(new RuntimeException("Database error"));

            // Act
            ResponseEntity<BaseResponseDTO<ActivityResponseDTO>> response = 
                    activityRestController.createActivity(createActivityRequestDTO);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertEquals("An error occurred while creating activity", response.getBody().getMessage());

            verify(activityRestService, times(1)).createActivity(any(CreateActivityRequestDTO.class));
        }
    }

    @Nested
    @DisplayName("getActivityById Tests")
    class GetActivityByIdTests {

        @Test
        @DisplayName("Should return activity by id successfully")
        void testGetActivityByIdSuccess() {
            // Arrange
            String activityId = "ACT-001";
            when(activityRestService.getActivityById(activityId)).thenReturn(activityResponseDTO);

            // Act
            ResponseEntity<BaseResponseDTO<ActivityResponseDTO>> response = 
                    activityRestController.getActivityById(activityId);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Activity retrieved successfully", response.getBody().getMessage());
            assertEquals("ACT-001", response.getBody().getData().getId());

            verify(activityRestService, times(1)).getActivityById(activityId);
        }

        @Test
        @DisplayName("Should return NOT_FOUND when activity not found")
        void testGetActivityByIdNotFound() {
            // Arrange
            String activityId = "ACT-999";
            when(activityRestService.getActivityById(activityId))
                    .thenThrow(new IllegalArgumentException("Activity not found"));

            // Act
            ResponseEntity<BaseResponseDTO<ActivityResponseDTO>> response = 
                    activityRestController.getActivityById(activityId);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
            assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatus());
            assertEquals("Activity not found", response.getBody().getMessage());
            assertNull(response.getBody().getData());

            verify(activityRestService, times(1)).getActivityById(activityId);
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception thrown")
        void testGetActivityByIdInternalError() {
            // Arrange
            String activityId = "ACT-001";
            when(activityRestService.getActivityById(activityId))
                    .thenThrow(new RuntimeException("Database error"));

            // Act
            ResponseEntity<BaseResponseDTO<ActivityResponseDTO>> response = 
                    activityRestController.getActivityById(activityId);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertEquals("An error occurred while retrieving activity", response.getBody().getMessage());

            verify(activityRestService, times(1)).getActivityById(activityId);
        }
    }

    @Nested
    @DisplayName("updateActivity Tests")
    class UpdateActivityTests {

        @Test
        @DisplayName("Should update activity successfully")
        void testUpdateActivitySuccess() {
            // Arrange
            String activityId = "ACT-001";
            ActivityResponseDTO updatedActivity = ActivityResponseDTO.builder()
                    .id(activityId)
                    .activityName("Updated Flight")
                    .activityItem("Flight Ticket Premium")
                    .capacity(150)
                    .price(2500000L)
                    .activityType("Flight")
                    .startDate(LocalDateTime.of(2024, 1, 16, 8, 0))
                    .endDate(LocalDateTime.of(2024, 1, 16, 10, 0))
                    .startLocation("Jakarta")
                    .endLocation("Surabaya")
                    .build();
            
            when(activityRestService.updateActivity(eq(activityId), any(UpdateActivityRequestDTO.class)))
                    .thenReturn(updatedActivity);

            // Act
            ResponseEntity<BaseResponseDTO<ActivityResponseDTO>> response = 
                    activityRestController.updateActivity(activityId, updateActivityRequestDTO);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Activity updated successfully", response.getBody().getMessage());
            assertEquals("Updated Flight", response.getBody().getData().getActivityName());

            verify(activityRestService, times(1)).updateActivity(eq(activityId), any(UpdateActivityRequestDTO.class));
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when IllegalArgumentException thrown")
        void testUpdateActivityBadRequest() {
            // Arrange
            String activityId = "ACT-001";
            when(activityRestService.updateActivity(eq(activityId), any(UpdateActivityRequestDTO.class)))
                    .thenThrow(new IllegalArgumentException("Activity not found"));

            // Act
            ResponseEntity<BaseResponseDTO<ActivityResponseDTO>> response = 
                    activityRestController.updateActivity(activityId, updateActivityRequestDTO);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Activity not found", response.getBody().getMessage());
            assertNull(response.getBody().getData());

            verify(activityRestService, times(1)).updateActivity(eq(activityId), any(UpdateActivityRequestDTO.class));
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception thrown")
        void testUpdateActivityInternalError() {
            // Arrange
            String activityId = "ACT-001";
            when(activityRestService.updateActivity(eq(activityId), any(UpdateActivityRequestDTO.class)))
                    .thenThrow(new RuntimeException("Database error"));

            // Act
            ResponseEntity<BaseResponseDTO<ActivityResponseDTO>> response = 
                    activityRestController.updateActivity(activityId, updateActivityRequestDTO);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertEquals("An error occurred while updating activity", response.getBody().getMessage());

            verify(activityRestService, times(1)).updateActivity(eq(activityId), any(UpdateActivityRequestDTO.class));
        }
    }

    @Nested
    @DisplayName("deleteActivity Tests")
    class DeleteActivityTests {

        @Test
        @DisplayName("Should delete activity successfully")
        void testDeleteActivitySuccess() {
            // Arrange
            String activityId = "ACT-001";
            doNothing().when(activityRestService).deleteActivity(activityId);

            // Act
            ResponseEntity<BaseResponseDTO<Void>> response = 
                    activityRestController.deleteActivity(activityId);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Activity deleted successfully", response.getBody().getMessage());
            assertNull(response.getBody().getData());

            verify(activityRestService, times(1)).deleteActivity(activityId);
        }

        @Test
        @DisplayName("Should return BAD_REQUEST when IllegalArgumentException thrown")
        void testDeleteActivityBadRequest() {
            // Arrange
            String activityId = "ACT-999";
            doThrow(new IllegalArgumentException("Activity not found"))
                    .when(activityRestService).deleteActivity(activityId);

            // Act
            ResponseEntity<BaseResponseDTO<Void>> response = 
                    activityRestController.deleteActivity(activityId);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Activity not found", response.getBody().getMessage());

            verify(activityRestService, times(1)).deleteActivity(activityId);
        }

        @Test
        @DisplayName("Should return INTERNAL_SERVER_ERROR when exception thrown")
        void testDeleteActivityInternalError() {
            // Arrange
            String activityId = "ACT-001";
            doThrow(new RuntimeException("Database error"))
                    .when(activityRestService).deleteActivity(activityId);

            // Act
            ResponseEntity<BaseResponseDTO<Void>> response = 
                    activityRestController.deleteActivity(activityId);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertEquals("An error occurred while deleting activity", response.getBody().getMessage());

            verify(activityRestService, times(1)).deleteActivity(activityId);
        }
    }
}
