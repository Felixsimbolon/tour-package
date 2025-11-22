package apap.ti._5.tour_package_2306219575_be.restcontroller;

import apap.ti._5.tour_package_2306219575_be.restdto.request.orderedactivity.CreateOrderedQuantityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.orderedactivity.UpdateOrderedQuantityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.orderedquantity.OrderedQuantityResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restservice.OrderedQuantityRestService;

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
public class OrderedQuantityRestController {

    private final OrderedQuantityRestService orderedQuantityRestService;

    public OrderedQuantityRestController(OrderedQuantityRestService orderedQuantityRestService) {
        this.orderedQuantityRestService = orderedQuantityRestService;
    }

    @PreAuthorize("hasAnyAuthority('Superadmin', 'Customer', 'Tour Package Vendor')")
    @GetMapping("/plan/{planId}")
    public ResponseEntity<BaseResponseDTO<List<OrderedQuantityResponseDTO>>> getOrderedActivitiesByPlan(@PathVariable UUID planId) {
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

    @PreAuthorize("hasAnyAuthority('Superadmin', 'Customer', 'Tour Package Vendor')")
    @PutMapping("/{id}/edit")
    public ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> updateOrderedQuantity(
            @PathVariable UUID id,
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

    @PreAuthorize("hasAnyAuthority('Superadmin', 'Customer', 'Tour Package Vendor')")
    @DeleteMapping("/{id}/delete")
    public ResponseEntity<BaseResponseDTO<Void>> deleteOrderedQuantity(@PathVariable UUID id) {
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
    @PreAuthorize("hasAnyAuthority('Superadmin', 'Customer', 'Tour Package Vendor')")
    @GetMapping("/{orderedQuantityId}")
    public ResponseEntity<BaseResponseDTO<OrderedQuantityResponseDTO>> getOrderedQuantityById(
            @PathVariable UUID orderedQuantityId) {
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