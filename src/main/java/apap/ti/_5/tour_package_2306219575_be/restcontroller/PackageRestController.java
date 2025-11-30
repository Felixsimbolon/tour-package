package apap.ti._5.tour_package_2306219575_be.restcontroller;

import apap.ti._5.tour_package_2306219575_be.model.Package;
import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.CreatePackageRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.UpdatePackageRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.BaseResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.ErrorResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.PackageDetailResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.PackageResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.ProcessPackageResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restservice.PackageRestService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/package")
@Tag(name = "Package", description = "Tour package management APIs")
public class PackageRestController {

    private final PackageRestService packageRestService;

    public PackageRestController(PackageRestService packageRestService) {
        this.packageRestService = packageRestService;
    }

    @Operation(summary = "Create a new package", description = "Create a new tour package")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Package created successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request data",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/create")
    @PreAuthorize("hasAnyAuthority('Superadmin', 'Customer', 'Tour Package Vendor')")
    public ResponseEntity<BaseResponseDTO<Package>> createPackage(
            @Valid @RequestBody CreatePackageRequestDTO requestDTO) {
        try {
            Package createdPackage = packageRestService.createPackage(requestDTO);
            
            BaseResponseDTO<Package> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.CREATED.value());
            response.setMessage("Package created successfully");
            response.setData(createdPackage);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            BaseResponseDTO<Package> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            BaseResponseDTO<Package> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to create package: " + e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @Operation(summary = "Get all packages", description = "Retrieve all tour packages")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Packages retrieved successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "No packages found",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
        
    @GetMapping("")
    @PreAuthorize("hasAnyAuthority('Superadmin', 'Customer', 'Tour Package Vendor')")
    public ResponseEntity<BaseResponseDTO<List<PackageResponseDTO>>> getAllPackages() {
        try {
            List<PackageResponseDTO> packages = packageRestService.getAllPackages();
            
            BaseResponseDTO<List<PackageResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Successfully retrieved all packages");
            response.setData(packages);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            BaseResponseDTO<List<PackageResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.NOT_FOUND.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            BaseResponseDTO<List<PackageResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to retrieve packages: " + e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @Operation(summary = "Get package by ID", description = "Retrieve package details by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Package retrieved successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Package not found",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('Superadmin', 'Customer', 'Tour Package Vendor')")
    public ResponseEntity<BaseResponseDTO<PackageDetailResponseDTO>> getPackageById(
            @Parameter(description = "Package ID") @PathVariable String id) {
        try {
            PackageDetailResponseDTO packageDetail = packageRestService.getPackageById(id);
            
            BaseResponseDTO<PackageDetailResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Successfully retrieved package details");
            response.setData(packageDetail);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            BaseResponseDTO<PackageDetailResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.NOT_FOUND.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            BaseResponseDTO<PackageDetailResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to retrieve package details: " + e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @Operation(summary = "Delete package", description = "Soft delete a package by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Package deleted successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid package ID",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @DeleteMapping("/{id}/delete")
    @PreAuthorize("hasAnyAuthority('Superadmin', 'Customer', 'Tour Package Vendor')")
    public ResponseEntity<BaseResponseDTO<Package>> deletePackage(
            @Parameter(description = "Package ID") @PathVariable String id) {
        try {
            Package deletedPackage = packageRestService.deletePackage(id);
            
            BaseResponseDTO<Package> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Package deleted successfully");
            response.setData(deletedPackage);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            BaseResponseDTO<Package> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            BaseResponseDTO<Package> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to delete package: " + e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    @Operation(summary = "Get package for editing", description = "Retrieve package data for edit form")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Package retrieved successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Package not found",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/{id}/edit")
    @PreAuthorize("hasAnyAuthority('Superadmin', 'Customer', 'Tour Package Vendor')")
    public ResponseEntity<BaseResponseDTO<PackageDetailResponseDTO>> getPackageForEdit(
            @Parameter(description = "Package ID") @PathVariable String id) {
        try {
            PackageDetailResponseDTO packageDetail = packageRestService.getPackageById(id);
            
            BaseResponseDTO<PackageDetailResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Successfully retrieved package for editing");
            response.setData(packageDetail);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            BaseResponseDTO<PackageDetailResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.NOT_FOUND.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            BaseResponseDTO<PackageDetailResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to retrieve package: " + e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @Operation(summary = "Update package", description = "Update an existing package")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Package updated successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request data",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PutMapping("/{id}/edit")
    @PreAuthorize("hasAnyAuthority('Superadmin', 'Customer', 'Tour Package Vendor')")
    public ResponseEntity<BaseResponseDTO<Package>> updatePackage(
            @Parameter(description = "Package ID") @PathVariable String id,
            @Valid @RequestBody UpdatePackageRequestDTO requestDTO) {
        try {
            Package updatedPackage = packageRestService.updatePackage(id, requestDTO);
            
            BaseResponseDTO<Package> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Package updated successfully");
            response.setData(updatedPackage);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            BaseResponseDTO<Package> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            BaseResponseDTO<Package> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to update package: " + e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    // NEW ENDPOINT: Process Package (Customer only)
    @Operation(summary = "Process package", description = "Process package and generate bill (Customer only)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Package processed successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid package state",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Package not found",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PutMapping("/{id}/process")
    @PreAuthorize("hasAnyAuthority('Customer')")
    public ResponseEntity<BaseResponseDTO<ProcessPackageResponseDTO>> processPackage(
            @Parameter(description = "Package ID") @PathVariable String id) {
        try {
            ProcessPackageResponseDTO result = packageRestService.processPackage(id);
            
            BaseResponseDTO<ProcessPackageResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setData(result);
            response.setMessage("Package processed successfully");
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            BaseResponseDTO<ProcessPackageResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.NOT_FOUND.value());
            response.setData(null);
            response.setMessage(e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        } catch (IllegalStateException e) {
            BaseResponseDTO<ProcessPackageResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setData(null);
            response.setMessage(e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            BaseResponseDTO<ProcessPackageResponseDTO> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setData(null);
            response.setMessage("An error occurred while processing package");
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Get Processed Packages by User ID - for external Billing microservice
     * Authentication: X-API-Key header (validated by ApiKeyAuthFilter)
     * Returns all packages that have been processed (have billId) for a specific user
     * Excludes deleted and pending packages
     */
    @Operation(summary = "Get processed packages by user ID", description = "Retrieve all processed packages for a specific user (API Key required)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Packages retrieved successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid API Key",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "User not found",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/user/{userId}/processed")
    public ResponseEntity<BaseResponseDTO<List<PackageResponseDTO>>> getProcessedPackagesByUserId(
            @Parameter(description = "User ID (UUID)") @PathVariable String userId) {
        try {
            List<PackageResponseDTO> packages = packageRestService.getProcessedPackagesByUserId(userId);
            
            BaseResponseDTO<List<PackageResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Successfully retrieved processed packages for user");
            response.setData(packages);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            BaseResponseDTO<List<PackageResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.NOT_FOUND.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            BaseResponseDTO<List<PackageResponseDTO>> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to retrieve processed packages: " + e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Payment Confirmation Endpoint for external Billing microservice
     * Authentication: X-API-Key header (validated by ApiKeyAuthFilter)
     * Updates package payment status from "Waiting for Payment" to "Payment Confirmed"
     */
    @Operation(summary = "Confirm payment", description = "Confirm payment for a package (API Key required)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Payment confirmed successfully",
            content = @Content(schema = @Schema(implementation = BaseResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid package state",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid API Key",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Package not found",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/payment/confirm")
    public ResponseEntity<BaseResponseDTO<Package>> confirmPayment(
            @Valid @RequestBody apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.ConfirmPaymentRequestDTO requestDTO) {
        try {
            Package updatedPackage = packageRestService.confirmPayment(requestDTO);
            
            BaseResponseDTO<Package> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Payment confirmed successfully");
            response.setData(updatedPackage);
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            BaseResponseDTO<Package> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.NOT_FOUND.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (IllegalStateException e) {
            BaseResponseDTO<Package> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage(e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            BaseResponseDTO<Package> response = new BaseResponseDTO<>();
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to confirm payment: " + e.getMessage());
            response.setTimestamp(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
