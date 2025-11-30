package apap.ti._5.tour_package_2306219575_be.restcontroller;

import apap.ti._5.tour_package_2306219575_be.restdto.request.orderedactivity.CreateOrderedQuantityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.orderedactivity.UpdateOrderedQuantityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.orderedquantity.OrderedQuantityResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restservice.OrderedQuantityRestService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import apap.ti._5.tour_package_2306219575_be.restdto.response.ErrorResponseDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/ordered-activities")
@Tag(name = "Ordered Activity", description = "APIs for managing ordered activities in plans")
public class OrderedQuantityRestController {

    private final OrderedQuantityRestService orderedQuantityRestService;

    public OrderedQuantityRestController(OrderedQuantityRestService orderedQuantityRestService) {
        this.orderedQuantityRestService = orderedQuantityRestService;
    }

    @Operation(summary = "Get ordered activities by plan", description = "Retrieve all ordered activities for a specific plan")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Ordered activities retrieved successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Plan not found",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PreAuthorize("hasAnyAuthority('Superadmin', 'Customer', 'Tour Package Vendor')")
    @GetMapping("/plan/{planId}")
    public ResponseEntity<BaseResponseDTO<List<OrderedQuantityResponseDTO>>> getOrderedActivitiesByPlan(
            @Parameter(description = "Plan ID (UUID)") @PathVariable UUID planId) {
        try {
            List<OrderedQuantityResponseDTO> orderedActivities = orderedQuantityRestService.getOrderedActivitiesByPlan(planId);
            
            BaseResponseDTO<List<OrderedQuantityResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setData(orderedActivities);
            response.setMessage("Ordered activities retrieved successfully");
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            BaseResponseDTO<List<OrderedQuantityResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setData(null);
            response.setMessage("An error occurred while retrieving ordered activities");
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(summary = "Add activity to plan", description = "Add a new ordered activity to a plan")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Activity added to plan successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request data",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PreAuthorize("hasAnyAuthority('Superadmin', 'Customer', 'Tour Package Vendor')")
    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> addOrderedQuantityToPlan(
            @RequestBody CreateOrderedQuantityRequestDTO requestDTO) {
        try {
            OrderedQuantityResponseDTO result = orderedQuantityRestService.addOrderedQuantityToPlan(requestDTO);
            
            BaseResponseDTO<OrderedQuantityResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.CREATED.value());
            response.setData(result);
            response.setMessage("Activity added to plan successfully");
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            BaseResponseDTO<OrderedQuantityResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setData(null);
            response.setMessage(e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            BaseResponseDTO<OrderedQuantityResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setData(null);
            response.setMessage("An error occurred while adding activity to plan");
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(summary = "Update ordered activity", description = "Update the quantity of an ordered activity")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Ordered quantity updated successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request data",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Ordered activity not found",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PreAuthorize("hasAnyAuthority('Superadmin', 'Customer', 'Tour Package Vendor')")
    @PutMapping("/{id}/edit")
    public ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> updateOrderedQuantity(
            @Parameter(description = "Ordered activity ID (UUID)") @PathVariable UUID id,
            @RequestBody UpdateOrderedQuantityRequestDTO requestDTO) {
        try {
            OrderedQuantityResponseDTO result = orderedQuantityRestService.updateOrderedQuantity(id, requestDTO);
            
            BaseResponseDTO<OrderedQuantityResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setData(result);
            response.setMessage("Ordered quantity updated successfully");
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            BaseResponseDTO<OrderedQuantityResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setData(null);
            response.setMessage(e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            BaseResponseDTO<OrderedQuantityResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setData(null);
            response.setMessage("An error occurred while updating ordered quantity");
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(summary = "Delete ordered activity", description = "Soft delete an ordered activity from a plan")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Ordered quantity deleted successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request or ordered activity not found",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PreAuthorize("hasAnyAuthority('Superadmin', 'Customer', 'Tour Package Vendor')")
    @DeleteMapping("/{id}/delete")
    public ResponseEntity<BaseResponseDTO<Void>> deleteOrderedQuantity(
            @Parameter(description = "Ordered activity ID (UUID)") @PathVariable UUID id) {
        try {
            orderedQuantityRestService.deleteOrderedQuantity(id);
            
            BaseResponseDTO<Void> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setData(null);
            response.setMessage("Ordered quantity deleted successfully");
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            BaseResponseDTO<Void> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setData(null);
            response.setMessage(e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            BaseResponseDTO<Void> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setData(null);
            response.setMessage("An error occurred while deleting ordered quantity");
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @Operation(summary = "Get ordered activity by ID", description = "Retrieve a specific ordered activity by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Ordered quantity retrieved successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Ordered activity not found",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PreAuthorize("hasAnyAuthority('Superadmin', 'Customer', 'Tour Package Vendor')")
    @GetMapping("/{orderedQuantityId}")
    public ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> getOrderedQuantityById(
            @Parameter(description = "Ordered activity ID (UUID)") @PathVariable UUID orderedQuantityId) {
        // Need to implement in service
        var result = orderedQuantityRestService.getOrderedQuantityById(orderedQuantityId);
        var response = new BaseResponseDTO<>(
                HttpStatus.OK.value(),
                "Ordered quantity retrieved successfully",
                null,
                result
        );
        return ResponseEntity.ok(response);
    }
}