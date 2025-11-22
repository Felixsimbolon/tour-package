package apap.ti._5.tour_package_2306219575_be.restcontroller;

import apap.ti._5.tour_package_2306219575_be.restdto.request.plan.CreatePlanRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.plan.UpdatePlanRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.CreatePlanResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.PlanDetailResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.PlanListResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restservice.PlanRestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class PlanRestController {

    private final PlanRestService planRestService;

    public PlanRestController(PlanRestService planRestService) {
        this.planRestService = planRestService;
    }

    @PreAuthorize("hasAnyAuthority('Superadmin', 'Customer', 'Tour Package Vendor')")
    @PostMapping("/package/{packageId}/plans/create")
    public ResponseEntity<BaseResponseDTO<CreatePlanResponseDTO>> createPlan(
            @PathVariable String packageId,
            @RequestBody CreatePlanRequestDTO requestDTO) {
        try {
            CreatePlanResponseDTO createdPlan = planRestService.createPlan(packageId, requestDTO);
            
            BaseResponseDTO<CreatePlanResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.CREATED.value());
            response.setMessage("Plan created successfully");
            response.setData(createdPlan);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            BaseResponseDTO<CreatePlanResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            BaseResponseDTO<CreatePlanResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to create plan: " + e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PreAuthorize("hasAnyAuthority('Superadmin', 'Customer', 'Tour Package Vendor')")
    @GetMapping("/package/{packageId}/plans")
    public ResponseEntity<BaseResponseDTO<List<PlanListResponseDTO>>> getPlansByPackageId(
            @PathVariable String packageId) {
        try {
            List<PlanListResponseDTO> plans = planRestService.getPlansByPackageId(packageId);
            
            BaseResponseDTO<List<PlanListResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Successfully retrieved plans for package");
            response.setData(plans);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            BaseResponseDTO<List<PlanListResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.NOT_FOUND.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            BaseResponseDTO<List<PlanListResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to retrieve plans: " + e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PreAuthorize("hasAnyAuthority('Superadmin', 'Customer', 'Tour Package Vendor')")
    @GetMapping("/plans/{id}")
    public ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> getPlanById(@PathVariable UUID id) {
        try {
            PlanDetailResponseDTO plan = planRestService.getPlanById(id);
            
            BaseResponseDTO<PlanDetailResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Successfully retrieved plan details");
            response.setData(plan);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            BaseResponseDTO<PlanDetailResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.NOT_FOUND.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            BaseResponseDTO<PlanDetailResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to retrieve plan details: " + e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PreAuthorize("hasAnyAuthority('Superadmin', 'Tour Package Vendor','Customer')")
    @GetMapping("/plans/{id}/edit")
    public ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> getPlanForEdit(@PathVariable UUID id) {
        try {
            PlanDetailResponseDTO plan = planRestService.getPlanForEdit(id);
            
            BaseResponseDTO<PlanDetailResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Successfully retrieved plan for editing");
            response.setData(plan);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            BaseResponseDTO<PlanDetailResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.NOT_FOUND.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            BaseResponseDTO<PlanDetailResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to retrieve plan: " + e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PreAuthorize("hasAnyAuthority('Superadmin', 'Tour Package Vendor','Customer')")
    @PutMapping("/plans/{id}/edit")
    public ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> updatePlan(
            @PathVariable UUID id,
            @RequestBody UpdatePlanRequestDTO requestDTO) {
        try {
            PlanDetailResponseDTO updatedPlan = planRestService.updatePlan(id, requestDTO);
            
            BaseResponseDTO<PlanDetailResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Plan updated successfully");
            response.setData(updatedPlan);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            BaseResponseDTO<PlanDetailResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            BaseResponseDTO<PlanDetailResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to update plan: " + e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PreAuthorize("hasAnyAuthority('Superadmin', 'Tour Package Vendor','Customer')")
    @DeleteMapping("/plans/{id}/delete")
    public ResponseEntity<BaseResponseDTO<PlanDetailResponseDTO>> deletePlan(@PathVariable UUID id) {
        try {
            PlanDetailResponseDTO deletedPlan = planRestService.deletePlan(id);
            
            BaseResponseDTO<PlanDetailResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Plan deleted successfully");
            response.setData(deletedPlan);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            BaseResponseDTO<PlanDetailResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            BaseResponseDTO<PlanDetailResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to delete plan: " + e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    // ...existing code...

    @PreAuthorize("hasAnyAuthority('Superadmin', 'Customer', 'Tour Package Vendor')")
    @GetMapping("/package/{packageId}/plans/create")
    public ResponseEntity<BaseResponseDTO<CreatePlanResponseDTO>> getCreatePlanForm(
            @PathVariable String packageId) {
        try {
            // Validasi package exists dan status Pending
            CreatePlanResponseDTO formData = planRestService.getCreatePlanForm(packageId);
            
            BaseResponseDTO<CreatePlanResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Create plan form data retrieved successfully");
            response.setData(formData);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            BaseResponseDTO<CreatePlanResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            BaseResponseDTO<CreatePlanResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to get create plan form: " + e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

// ...existing code...
    
}