// package apap.ti._5.tour_package_2306219575_be.restservice;

// import apap.ti._5.tour_package_2306219575_be.model.Activity;
// import apap.ti._5.tour_package_2306219575_be.model.OrderedQuantity;
// import apap.ti._5.tour_package_2306219575_be.model.Package;
// import apap.ti._5.tour_package_2306219575_be.model.Plan;
// import apap.ti._5.tour_package_2306219575_be.repository.ActivityDb;
// import apap.ti._5.tour_package_2306219575_be.repository.OrderedQuantityDb;
// import apap.ti._5.tour_package_2306219575_be.repository.PackageDb;
// import apap.ti._5.tour_package_2306219575_be.repository.PlanDb;
// import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.CreatePackageRequestDTO;
// import apap.ti._5.tour_package_2306219575_be.restdto.request.packagedto.UpdatePackageRequestDTO;
// import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.PackageDetailResponseDTO;
// import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.PackageResponseDTO;
// import apap.ti._5.tour_package_2306219575_be.restdto.response.packagedto.ProcessPackageResponseDTO;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.mockito.junit.jupiter.MockitoExtension;

// import java.time.LocalDateTime;
// import java.util.*;

// import static org.hamcrest.MatcherAssert.assertThat;
// import static org.hamcrest.Matchers.*;
// import static org.junit.jupiter.api.Assertions.*;
// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.Mockito.*;

// @ExtendWith(MockitoExtension.class)
// class PackageRestServiceImplTest {

//     @Mock
//     private PackageDb packageDb;

//     @Mock
//     private PlanDb planDb;

//     @Mock
//     private OrderedQuantityDb orderedQuantityDb;

//     @Mock
//     private ActivityDb activityDb;

//     @InjectMocks
//     private PackageRestServiceImpl packageRestService;

//     private Package testPackage;
//     private Plan testPlan;
//     private Activity testActivity;
//     private OrderedQuantity testOrderedQuantity;
//     private CreatePackageRequestDTO validCreateDTO;
//     private UpdatePackageRequestDTO validUpdateDTO;
//     private UUID planId;

//     @BeforeEach
//     void setUp() {
//         planId = UUID.randomUUID();
        
//         testPackage = Package.builder()
//                 .id("PACK-USER001-001")
//                 .packageName("Test Package")
//                 .userId("USER001")
//                 .quota(10)
//                 .startDate(LocalDateTime.now().plusDays(1).withSecond(0).withNano(0))
//                 .endDate(LocalDateTime.now().plusDays(5).withSecond(0).withNano(0))
//                 .price(0L)
//                 .status("Pending")
//                 .listPlan(new ArrayList<>())
//                 .build();

//         testActivity = Activity.builder()
//                 .id("ACT-001")
//                 .activityName("Test Flight")
//                 .activityItem("Airplane")
//                 .capacity(100)
//                 .price(1000L)
//                 .activityType("Flight")
//                 .startDate(LocalDateTime.now().plusDays(1).withSecond(0).withNano(0))
//                 .endDate(LocalDateTime.now().plusDays(2).withSecond(0).withNano(0))
//                 .startLocation("Jakarta")
//                 .endLocation("Bali")
//                 .build();

//         testPlan = Plan.builder()
//                 .id(planId)
//                 .planName("Test Plan")
//                 .activityType("Flight")
//                 .price(1000L)
//                 .startDate(LocalDateTime.now().plusDays(1).withSecond(0).withNano(0))
//                 .endDate(LocalDateTime.now().plusDays(2).withSecond(0).withNano(0))
//                 .startLocation("Jakarta")
//                 .endLocation("Bali")
//                 .status("Pending")
//                 .packageEntity(testPackage)
//                 .orderedQuantities(new ArrayList<>())
//                 .build();

//         testOrderedQuantity = OrderedQuantity.builder()
//                 .id(UUID.randomUUID())
//                 .plan(testPlan)
//                 .activity(testActivity)
//                 .orderedQuota(10)
//                 .quota(10)
//                 .price(1000L)
//                 .startDate(LocalDateTime.now().plusDays(1).withSecond(0).withNano(0))
//                 .endDate(LocalDateTime.now().plusDays(2).withSecond(0).withNano(0))
//                 .deleted(false)
//                 .build();

//         validCreateDTO = new CreatePackageRequestDTO();
//         validCreateDTO.setPackageName("New Package");
//         validCreateDTO.setUserId("USER001");
//         validCreateDTO.setQuota(20);
//         validCreateDTO.setStartDate(LocalDateTime.now().plusDays(1));
//         validCreateDTO.setEndDate(LocalDateTime.now().plusDays(10));

//         validUpdateDTO = new UpdatePackageRequestDTO();
//         validUpdateDTO.setPackageName("Updated Package");
//         validUpdateDTO.setQuota(15);
//         validUpdateDTO.setStartDate(LocalDateTime.now().plusDays(2));
//         validUpdateDTO.setEndDate(LocalDateTime.now().plusDays(8));
//     }

//     // ==================== CREATE PACKAGE ====================

//     @Test
//     void testCreatePackage_Success() {
//         when(packageDb.countByUserId("USER001")).thenReturn(0L);
//         when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

//         Package result = packageRestService.createPackage(validCreateDTO);

//         assertNotNull(result);
//         assertEquals("New Package", result.getPackageName());
//         assertEquals("USER001", result.getUserId());
//         assertEquals(20, result.getQuota());
//         assertEquals("Pending", result.getStatus());
//         assertEquals(0L, result.getPrice());
//         assertTrue(result.getId().startsWith("PACK-USER001-"));
//         verify(packageDb, times(1)).save(any(Package.class));
//     }

//     @Test
//     void testCreatePackage_GeneratePackageIdSequence() {
//         when(packageDb.countByUserId("USER001")).thenReturn(5L);
//         when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

//         Package result = packageRestService.createPackage(validCreateDTO);

//         assertNotNull(result);
//         assertEquals("PACK-USER001-006", result.getId());
//         verify(packageDb, times(1)).countByUserId("USER001");
//     }

//     @Test
//     void testCreatePackage_NullPackageName() {
//         validCreateDTO.setPackageName(null);

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.createPackage(validCreateDTO);
//         });

//         assertEquals("Package name is required", exception.getMessage());
//         verify(packageDb, never()).save(any(Package.class));
//     }

//     @Test
//     void testCreatePackage_EmptyPackageName() {
//         validCreateDTO.setPackageName("   ");

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.createPackage(validCreateDTO);
//         });

//         assertEquals("Package name is required", exception.getMessage());
//         verify(packageDb, never()).save(any(Package.class));
//     }

//     @Test
//     void testCreatePackage_NullUserId() {
//         validCreateDTO.setUserId(null);

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.createPackage(validCreateDTO);
//         });

//         assertEquals("User ID is required", exception.getMessage());
//         verify(packageDb, never()).save(any(Package.class));
//     }

//     @Test
//     void testCreatePackage_EmptyUserId() {
//         validCreateDTO.setUserId("  ");

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.createPackage(validCreateDTO);
//         });

//         assertEquals("User ID is required", exception.getMessage());
//         verify(packageDb, never()).save(any(Package.class));
//     }

//     @Test
//     void testCreatePackage_NullQuota() {
//         validCreateDTO.setQuota(null);

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.createPackage(validCreateDTO);
//         });

//         assertEquals("Quota must be greater than 0", exception.getMessage());
//         verify(packageDb, never()).save(any(Package.class));
//     }

//     @Test
//     void testCreatePackage_ZeroQuota() {
//         validCreateDTO.setQuota(0);

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.createPackage(validCreateDTO);
//         });

//         assertEquals("Quota must be greater than 0", exception.getMessage());
//         verify(packageDb, never()).save(any(Package.class));
//     }

//     @Test
//     void testCreatePackage_NegativeQuota() {
//         validCreateDTO.setQuota(-5);

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.createPackage(validCreateDTO);
//         });

//         assertEquals("Quota must be greater than 0", exception.getMessage());
//         verify(packageDb, never()).save(any(Package.class));
//     }

//     @Test
//     void testCreatePackage_NullStartDate() {
//         validCreateDTO.setStartDate(null);

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.createPackage(validCreateDTO);
//         });

//         assertEquals("Start date is required", exception.getMessage());
//         verify(packageDb, never()).save(any(Package.class));
//     }

//     @Test
//     void testCreatePackage_NullEndDate() {
//         validCreateDTO.setEndDate(null);

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.createPackage(validCreateDTO);
//         });

//         assertEquals("End date is required", exception.getMessage());
//         verify(packageDb, never()).save(any(Package.class));
//     }

//     @Test
//     void testCreatePackage_EndDateBeforeStartDate() {
//         validCreateDTO.setStartDate(LocalDateTime.now().plusDays(10));
//         validCreateDTO.setEndDate(LocalDateTime.now().plusDays(5));

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.createPackage(validCreateDTO);
//         });

//         assertEquals("End date cannot be before start date", exception.getMessage());
//         verify(packageDb, never()).save(any(Package.class));
//     }

//     // ==================== GET ALL PACKAGES ====================

//     @Test
//     void testGetAllPackages_Success() {
//         List<Package> packages = Arrays.asList(testPackage);
//         when(packageDb.findAllNotDeleted()).thenReturn(packages);

//         List<PackageResponseDTO> result = packageRestService.getAllPackages();

//         assertThat(result, hasSize(1));
//         assertEquals("Test Package", result.get(0).getPackageName());
//         assertEquals("USER001", result.get(0).getUserId());
//         verify(packageDb, times(1)).findAllNotDeleted();
//     }

//     @Test
//     void testGetAllPackages_EmptyList() {
//         when(packageDb.findAllNotDeleted()).thenReturn(Collections.emptyList());

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.getAllPackages();
//         });

//         assertEquals("No packages found", exception.getMessage());
//         verify(packageDb, times(1)).findAllNotDeleted();
//     }

//     @Test
//     void testGetAllPackages_MultiplePackages() {
//         Package package2 = Package.builder()
//                 .id("PACK-USER002-001")
//                 .packageName("Second Package")
//                 .userId("USER002")
//                 .quota(5)
//                 .startDate(LocalDateTime.now().plusDays(1).withSecond(0).withNano(0))
//                 .endDate(LocalDateTime.now().plusDays(3).withSecond(0).withNano(0))
//                 .price(5000L)
//                 .status("Pending")
//                 .listPlan(new ArrayList<>())
//                 .build();

//         when(packageDb.findAllNotDeleted()).thenReturn(Arrays.asList(testPackage, package2));

//         List<PackageResponseDTO> result = packageRestService.getAllPackages();

//         assertThat(result, hasSize(2));
//         assertEquals("Test Package", result.get(0).getPackageName());
//         assertEquals("Second Package", result.get(1).getPackageName());
//     }

//     // ==================== GET PACKAGE BY ID ====================

//     @Test
//     void testGetPackageById_Success() {
//         testPackage.setListPlan(Arrays.asList(testPlan));
//         when(packageDb.findByIdWithPlansNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

//         PackageDetailResponseDTO result = packageRestService.getPackageById("PACK-USER001-001");

//         assertNotNull(result);
//         assertEquals("PACK-USER001-001", result.getId());
//         assertEquals("Test Package", result.getPackageName());
//         verify(packageDb, times(1)).findByIdWithPlansNotDeleted("PACK-USER001-001");
//     }

//     @Test
//     void testGetPackageById_NotFound() {
//         when(packageDb.findByIdWithPlansNotDeleted("INVALID-ID")).thenReturn(Optional.empty());

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.getPackageById("INVALID-ID");
//         });

//         assertEquals("Package not found with id: INVALID-ID", exception.getMessage());
//     }

//     @Test
//     void testGetPackageById_WithPlans() {
//         testPackage.setListPlan(Arrays.asList(testPlan));
//         when(packageDb.findByIdWithPlansNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

//         PackageDetailResponseDTO result = packageRestService.getPackageById("PACK-USER001-001");

//         assertNotNull(result);
//         assertNotNull(result.getListPlan());
//         assertThat(result.getListPlan(), hasSize(1));
//         assertEquals("Test Plan", result.getListPlan().get(0).getPlanName());
//     }

//     @Test
//     void testGetPackageById_ExcludeDeletedPlans() {
//         Plan deletedPlan = Plan.builder()
//                 .id(UUID.randomUUID())
//                 .planName("Deleted Plan")
//                 .activityType("Hotel")
//                 .price(500L)
//                 .startDate(LocalDateTime.now().plusDays(2).withSecond(0).withNano(0))
//                 .endDate(LocalDateTime.now().plusDays(3).withSecond(0).withNano(0))
//                 .startLocation("Bali")
//                 .endLocation("Bali")
//                 .status("Deleted")
//                 .packageEntity(testPackage)
//                 .orderedQuantities(new ArrayList<>())
//                 .build();

//         testPackage.setListPlan(Arrays.asList(testPlan, deletedPlan));
//         when(packageDb.findByIdWithPlansNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

//         PackageDetailResponseDTO result = packageRestService.getPackageById("PACK-USER001-001");

//         assertNotNull(result);
//         assertThat(result.getListPlan(), hasSize(1));
//         assertEquals("Test Plan", result.getListPlan().get(0).getPlanName());
//     }

//     @Test
//     void testGetPackageById_CalculateTotalPrice() {
//         Plan plan2 = Plan.builder()
//                 .id(UUID.randomUUID())
//                 .planName("Test Plan 2")
//                 .activityType("Hotel")
//                 .price(500L)
//                 .startDate(LocalDateTime.now().plusDays(2).withSecond(0).withNano(0))
//                 .endDate(LocalDateTime.now().plusDays(3).withSecond(0).withNano(0))
//                 .startLocation("Bali")
//                 .endLocation("Bali")
//                 .status("Pending")
//                 .packageEntity(testPackage)
//                 .orderedQuantities(new ArrayList<>())
//                 .build();

//         testPackage.setListPlan(Arrays.asList(testPlan, plan2));
//         when(packageDb.findByIdWithPlansNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

//         PackageDetailResponseDTO result = packageRestService.getPackageById("PACK-USER001-001");

//         assertEquals(1500L, result.getTotalPrice()); // 1000 + 500
//     }

//     // ==================== DELETE PACKAGE ====================

//     @Test
//     void testDeletePackage_Success() {
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
//         when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Collections.emptyList());
//         when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

//         Package result = packageRestService.deletePackage("PACK-USER001-001");

//         assertNotNull(result);
//         assertEquals("Deleted", result.getStatus());
//         assertEquals(0L, result.getPrice());
//         verify(packageDb, times(1)).save(any(Package.class));
//     }

//     @Test
//     void testDeletePackage_NotFound() {
//         when(packageDb.findByIdNotDeleted("INVALID-ID")).thenReturn(Optional.empty());

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.deletePackage("INVALID-ID");
//         });

//         assertEquals("Package not found with id: INVALID-ID", exception.getMessage());
//         verify(packageDb, never()).save(any(Package.class));
//     }

//     @Test
//     void testDeletePackage_NonPendingStatus() {
//         testPackage.setStatus("Processed");
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.deletePackage("PACK-USER001-001");
//         });

//         assertEquals("Only packages with status 'Pending' can be deleted", exception.getMessage());
//         verify(packageDb, never()).save(any(Package.class));
//     }

//     @Test
//     void testDeletePackage_CascadeSoftDeletePlans() {
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
//         when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));
//         when(orderedQuantityDb.findByPlanIdNotDeleted(planId)).thenReturn(Collections.emptyList());
//         when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));
//         when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

//         Package result = packageRestService.deletePackage("PACK-USER001-001");

//         assertNotNull(result);
//         assertEquals("Deleted", result.getStatus());
//         verify(planDb, times(1)).save(testPlan);
//         verify(packageDb, times(1)).save(any(Package.class));
//     }

//     @Test
//     void testDeletePackage_CascadeSoftDeleteOrderedQuantities() {
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
//         when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));
//         when(orderedQuantityDb.findByPlanIdNotDeleted(planId)).thenReturn(Arrays.asList(testOrderedQuantity));
//         when(orderedQuantityDb.save(any(OrderedQuantity.class))).thenAnswer(invocation -> invocation.getArgument(0));
//         when(planDb.save(any(Plan.class))).thenAnswer(invocation -> invocation.getArgument(0));
//         when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

//         Package result = packageRestService.deletePackage("PACK-USER001-001");

//         assertNotNull(result);
//         verify(orderedQuantityDb, times(1)).save(testOrderedQuantity);
//         verify(planDb, times(1)).save(testPlan);
//     }

//     // ==================== UPDATE PACKAGE ====================

//     @Test
//     void testUpdatePackage_Success() {
//         testPlan.setStatus("Deleted");
//         testPackage.setListPlan(Arrays.asList(testPlan));
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
//         when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

//         Package result = packageRestService.updatePackage("PACK-USER001-001", validUpdateDTO);

//         assertNotNull(result);
//         assertEquals("Updated Package", result.getPackageName());
//         assertEquals(15, result.getQuota());
//         verify(packageDb, times(1)).save(any(Package.class));
//     }

//     @Test
//     void testUpdatePackage_NotFound() {
//         when(packageDb.findByIdNotDeleted("INVALID-ID")).thenReturn(Optional.empty());

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.updatePackage("INVALID-ID", validUpdateDTO);
//         });

//         assertEquals("Package not found with id: INVALID-ID", exception.getMessage());
//         verify(packageDb, never()).save(any(Package.class));
//     }

//     @Test
//     void testUpdatePackage_NonPendingStatus() {
//         testPackage.setStatus("Processed");
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.updatePackage("PACK-USER001-001", validUpdateDTO);
//         });

//         assertEquals("Only packages with status 'Pending' can be edited", exception.getMessage());
//     }

//     @Test
//     void testUpdatePackage_HasActivePlans() {
//         testPackage.setListPlan(Arrays.asList(testPlan));
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.updatePackage("PACK-USER001-001", validUpdateDTO);
//         });

//         assertEquals("Cannot edit package that has associated plans", exception.getMessage());
//     }

//     @Test
//     void testUpdatePackage_OnlyDeletedPlans() {
//         testPlan.setStatus("Deleted");
//         testPackage.setListPlan(Arrays.asList(testPlan));
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
//         when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

//         Package result = packageRestService.updatePackage("PACK-USER001-001", validUpdateDTO);

//         assertNotNull(result);
//         assertEquals("Updated Package", result.getPackageName());
//     }

//     @Test
//     void testUpdatePackage_NullPackageName() {
//         validUpdateDTO.setPackageName(null);
//         testPackage.setListPlan(Collections.emptyList());
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.updatePackage("PACK-USER001-001", validUpdateDTO);
//         });

//         assertEquals("Package name is required", exception.getMessage());
//     }

//     @Test
//     void testUpdatePackage_EmptyPackageName() {
//         validUpdateDTO.setPackageName("  ");
//         testPackage.setListPlan(Collections.emptyList());
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.updatePackage("PACK-USER001-001", validUpdateDTO);
//         });

//         assertEquals("Package name is required", exception.getMessage());
//     }

//     @Test
//     void testUpdatePackage_NullQuota() {
//         validUpdateDTO.setQuota(null);
//         testPackage.setListPlan(Collections.emptyList());
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.updatePackage("PACK-USER001-001", validUpdateDTO);
//         });

//         assertEquals("Quota must be greater than 0", exception.getMessage());
//     }

//     @Test
//     void testUpdatePackage_ZeroQuota() {
//         validUpdateDTO.setQuota(0);
//         testPackage.setListPlan(Collections.emptyList());
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.updatePackage("PACK-USER001-001", validUpdateDTO);
//         });

//         assertEquals("Quota must be greater than 0", exception.getMessage());
//     }

//     @Test
//     void testUpdatePackage_NegativeQuota() {
//         validUpdateDTO.setQuota(-5);
//         testPackage.setListPlan(Collections.emptyList());
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.updatePackage("PACK-USER001-001", validUpdateDTO);
//         });

//         assertEquals("Quota must be greater than 0", exception.getMessage());
//     }

//     @Test
//     void testUpdatePackage_NullStartDate() {
//         validUpdateDTO.setStartDate(null);
//         testPackage.setListPlan(Collections.emptyList());
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.updatePackage("PACK-USER001-001", validUpdateDTO);
//         });

//         assertEquals("Start date is required", exception.getMessage());
//     }

//     @Test
//     void testUpdatePackage_NullEndDate() {
//         validUpdateDTO.setEndDate(null);
//         testPackage.setListPlan(Collections.emptyList());
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.updatePackage("PACK-USER001-001", validUpdateDTO);
//         });

//         assertEquals("End date is required", exception.getMessage());
//     }

//     @Test
//     void testUpdatePackage_EndDateBeforeStartDate() {
//         validUpdateDTO.setStartDate(LocalDateTime.now().plusDays(10));
//         validUpdateDTO.setEndDate(LocalDateTime.now().plusDays(5));
//         testPackage.setListPlan(Collections.emptyList());
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.updatePackage("PACK-USER001-001", validUpdateDTO);
//         });

//         assertEquals("End date cannot be before start date", exception.getMessage());
//     }

//     // ==================== PROCESS PACKAGE ====================

//     @Test
//     void testProcessPackage_Success() {
//         testPlan.setStatus("Fulfilled");
//         testPlan.setOrderedQuantities(Arrays.asList(testOrderedQuantity));
        
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
//         when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));
//         when(planDb.findByPackageIdWithOrderedQuantities("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));
//         when(activityDb.save(any(Activity.class))).thenAnswer(invocation -> invocation.getArgument(0));
//         when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

//         ProcessPackageResponseDTO result = packageRestService.processPackage("PACK-USER001-001");

//         assertNotNull(result);
//         assertEquals("PACK-USER001-001", result.getPackageId());
//         assertEquals("Processed", result.getStatus());
//         verify(activityDb, times(1)).save(testActivity);
//         verify(packageDb, times(1)).save(any(Package.class));
//     }

//     @Test
//     void testProcessPackage_NotFound() {
//         when(packageDb.findByIdNotDeleted("INVALID-ID")).thenReturn(Optional.empty());

//         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//             packageRestService.processPackage("INVALID-ID");
//         });

//         assertEquals("Package not found with id: INVALID-ID", exception.getMessage());
//     }

//     @Test
//     void testProcessPackage_AlreadyProcessed() {
//         testPackage.setStatus("Processed");
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

//         IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
//             packageRestService.processPackage("PACK-USER001-001");
//         });

//         assertEquals("Package is already processed", exception.getMessage());
//     }

//     @Test
//     void testProcessPackage_NoPlans() {
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
//         when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Collections.emptyList());

//         IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
//             packageRestService.processPackage("PACK-USER001-001");
//         });

//         assertEquals("Package has no plans to process", exception.getMessage());
//     }

//     @Test
//     void testProcessPackage_NullPlans() {
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
//         when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(null);

//         IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
//             packageRestService.processPackage("PACK-USER001-001");
//         });

//         assertEquals("Package has no plans to process", exception.getMessage());
//     }

//     @Test
//     void testProcessPackage_NotAllPlansFulfilled() {
//         // testPlan has status "Pending", not "Fulfilled"
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
//         when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));

//         IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
//             packageRestService.processPackage("PACK-USER001-001");
//         });

//         assertTrue(exception.getMessage().contains("1 of 1 plan(s) are not fulfilled"));
//     }

//     @Test
//     void testProcessPackage_MultiplePlansOneNotFulfilled() {
//         testPlan.setStatus("Fulfilled");
        
//         Plan plan2 = Plan.builder()
//                 .id(UUID.randomUUID())
//                 .planName("Test Plan 2")
//                 .activityType("Hotel")
//                 .price(500L)
//                 .startDate(LocalDateTime.now().plusDays(2).withSecond(0).withNano(0))
//                 .endDate(LocalDateTime.now().plusDays(3).withSecond(0).withNano(0))
//                 .startLocation("Bali")
//                 .endLocation("Bali")
//                 .status("Pending")
//                 .packageEntity(testPackage)
//                 .orderedQuantities(new ArrayList<>())
//                 .build();

//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
//         when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan, plan2));

//         IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
//             packageRestService.processPackage("PACK-USER001-001");
//         });

//         assertTrue(exception.getMessage().contains("1 of 2 plan(s) are not fulfilled"));
//     }

//     @Test
//     void testProcessPackage_InsufficientActivityCapacity() {
//         testPlan.setStatus("Fulfilled");
//         testPlan.setOrderedQuantities(Arrays.asList(testOrderedQuantity));
//         testActivity.setCapacity(5); // Less than ordered quota (10)
        
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
//         when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));
//         when(planDb.findByPackageIdWithOrderedQuantities("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));

//         IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
//             packageRestService.processPackage("PACK-USER001-001");
//         });

//         assertTrue(exception.getMessage().contains("Insufficient capacity"));
//     }

//     @Test
//     void testProcessPackage_ReduceActivityCapacity() {
//         testPlan.setStatus("Fulfilled");
//         testPlan.setOrderedQuantities(Arrays.asList(testOrderedQuantity));
//         int initialCapacity = testActivity.getCapacity();
        
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
//         when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));
//         when(planDb.findByPackageIdWithOrderedQuantities("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));
//         when(activityDb.save(any(Activity.class))).thenAnswer(invocation -> {
//             Activity savedActivity = invocation.getArgument(0);
//             assertEquals(initialCapacity - 10, savedActivity.getCapacity());
//             return savedActivity;
//         });
//         when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

//         ProcessPackageResponseDTO result = packageRestService.processPackage("PACK-USER001-001");

//         assertNotNull(result);
//         verify(activityDb, times(1)).save(testActivity);
//     }

//     @Test
//     void testProcessPackage_SkipDeletedOrderedQuantities() {
//         testPlan.setStatus("Fulfilled");
        
//         OrderedQuantity deletedOq = OrderedQuantity.builder()
//                 .id(UUID.randomUUID())
//                 .plan(testPlan)
//                 .activity(testActivity)
//                 .orderedQuota(50)
//                 .quota(50)
//                 .price(5000L)
//                 .startDate(LocalDateTime.now().plusDays(1).withSecond(0).withNano(0))
//                 .endDate(LocalDateTime.now().plusDays(2).withSecond(0).withNano(0))
//                 .deleted(true)
//                 .build();
        
//         testPlan.setOrderedQuantities(Arrays.asList(testOrderedQuantity, deletedOq));
//         int initialCapacity = testActivity.getCapacity();
        
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
//         when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));
//         when(planDb.findByPackageIdWithOrderedQuantities("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));
//         when(activityDb.save(any(Activity.class))).thenAnswer(invocation -> {
//             Activity savedActivity = invocation.getArgument(0);
//             assertEquals(initialCapacity - 10, savedActivity.getCapacity()); // Only reduced by 10, not 60
//             return savedActivity;
//         });
//         when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

//         ProcessPackageResponseDTO result = packageRestService.processPackage("PACK-USER001-001");

//         assertNotNull(result);
//         verify(activityDb, times(1)).save(testActivity);
//     }

//     @Test
//     void testProcessPackage_MultipleOrderedQuantities() {
//         testPlan.setStatus("Fulfilled");
        
//         Activity activity2 = Activity.builder()
//                 .id("ACT-002")
//                 .activityName("Test Hotel")
//                 .activityItem("Hotel Room")
//                 .capacity(50)
//                 .price(500L)
//                 .activityType("Hotel")
//                 .startDate(LocalDateTime.now().plusDays(2).withSecond(0).withNano(0))
//                 .endDate(LocalDateTime.now().plusDays(3).withSecond(0).withNano(0))
//                 .startLocation("Bali")
//                 .endLocation("Bali")
//                 .build();
        
//         OrderedQuantity oq2 = OrderedQuantity.builder()
//                 .id(UUID.randomUUID())
//                 .plan(testPlan)
//                 .activity(activity2)
//                 .orderedQuota(10)
//                 .quota(10)
//                 .price(500L)
//                 .startDate(LocalDateTime.now().plusDays(2).withSecond(0).withNano(0))
//                 .endDate(LocalDateTime.now().plusDays(3).withSecond(0).withNano(0))
//                 .deleted(false)
//                 .build();
        
//         testPlan.setOrderedQuantities(Arrays.asList(testOrderedQuantity, oq2));
        
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
//         when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));
//         when(planDb.findByPackageIdWithOrderedQuantities("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));
//         when(activityDb.save(any(Activity.class))).thenAnswer(invocation -> invocation.getArgument(0));
//         when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

//         ProcessPackageResponseDTO result = packageRestService.processPackage("PACK-USER001-001");

//         assertNotNull(result);
//         verify(activityDb, times(2)).save(any(Activity.class));
//     }

//     @Test
//     void testProcessPackage_NullActivity() {
//         testPlan.setStatus("Fulfilled");
//         testOrderedQuantity.setActivity(null);
//         testPlan.setOrderedQuantities(Arrays.asList(testOrderedQuantity));
        
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
//         when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));
//         when(planDb.findByPackageIdWithOrderedQuantities("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));

//         IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
//             packageRestService.processPackage("PACK-USER001-001");
//         });

//         assertTrue(exception.getMessage().contains("Activity not found"));
//     }

//     @Test
//     void testProcessPackage_NullOrderedQuantities() {
//         testPlan.setStatus("Fulfilled");
//         testPlan.setOrderedQuantities(null);
        
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
//         when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));
//         when(planDb.findByPackageIdWithOrderedQuantities("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));
//         when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

//         ProcessPackageResponseDTO result = packageRestService.processPackage("PACK-USER001-001");

//         assertNotNull(result);
//         assertEquals("Processed", result.getStatus());
//     }

//     @Test
//     void testProcessPackage_EmptyOrderedQuantities() {
//         testPlan.setStatus("Fulfilled");
//         testPlan.setOrderedQuantities(Collections.emptyList());
        
//         when(packageDb.findByIdNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));
//         when(planDb.findByPackageIdNotDeleted("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));
//         when(planDb.findByPackageIdWithOrderedQuantities("PACK-USER001-001")).thenReturn(Arrays.asList(testPlan));
//         when(packageDb.save(any(Package.class))).thenAnswer(invocation -> invocation.getArgument(0));

//         ProcessPackageResponseDTO result = packageRestService.processPackage("PACK-USER001-001");

//         assertNotNull(result);
//         verify(activityDb, never()).save(any(Activity.class));
//     }

//     // ==================== CONVERT TO DTO ====================

//     @Test
//     void testConvertToPackageResponseDTO() {
//         when(packageDb.findAllNotDeleted()).thenReturn(Arrays.asList(testPackage));

//         List<PackageResponseDTO> result = packageRestService.getAllPackages();

//         assertThat(result, hasSize(1));
//         PackageResponseDTO dto = result.get(0);
//         assertEquals(testPackage.getId(), dto.getId());
//         assertEquals(testPackage.getPackageName(), dto.getPackageName());
//         assertEquals(testPackage.getUserId(), dto.getUserId());
//         assertEquals(testPackage.getQuota(), dto.getQuota());
//         assertEquals(testPackage.getPrice(), dto.getTotalPrice());
//         assertEquals(testPackage.getStatus(), dto.getStatus());
//     }

//     @Test
//     void testConvertToPackageDetailResponseDTO_WithNullListPlan() {
//         testPackage.setListPlan(null);
//         when(packageDb.findByIdWithPlansNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

//         PackageDetailResponseDTO result = packageRestService.getPackageById("PACK-USER001-001");

//         assertNotNull(result);
//         assertNotNull(result.getListPlan());
//         assertThat(result.getListPlan(), hasSize(0));
//         assertEquals(0L, result.getTotalPrice());
//     }

//     @Test
//     void testConvertToPackageDetailResponseDTO_WithEmptyListPlan() {
//         testPackage.setListPlan(Collections.emptyList());
//         when(packageDb.findByIdWithPlansNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

//         PackageDetailResponseDTO result = packageRestService.getPackageById("PACK-USER001-001");

//         assertNotNull(result);
//         assertThat(result.getListPlan(), hasSize(0));
//         assertEquals(0L, result.getTotalPrice());
//     }

//     @Test
//     void testConvertToPackageDetailResponseDTO_WithOrderedQuantities() {
//         testOrderedQuantity.setActivity(testActivity);
//         testPlan.setOrderedQuantities(Arrays.asList(testOrderedQuantity));
//         testPackage.setListPlan(Arrays.asList(testPlan));
//         when(packageDb.findByIdWithPlansNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

//         PackageDetailResponseDTO result = packageRestService.getPackageById("PACK-USER001-001");

//         assertNotNull(result);
//         assertThat(result.getListPlan(), hasSize(1));
//         assertThat(result.getListPlan().get(0).getListActivity(), hasSize(1));
//         assertEquals("Test Flight", result.getListPlan().get(0).getListActivity().get(0).getActivityName());
//     }

//     @Test
//     void testConvertToPackageDetailResponseDTO_ExcludeDeletedOrderedQuantities() {
//         testOrderedQuantity.setActivity(testActivity);
        
//         OrderedQuantity deletedOq = OrderedQuantity.builder()
//                 .id(UUID.randomUUID())
//                 .plan(testPlan)
//                 .activity(testActivity)
//                 .orderedQuota(50)
//                 .quota(50)
//                 .price(5000L)
//                 .startDate(LocalDateTime.now().plusDays(1).withSecond(0).withNano(0))
//                 .endDate(LocalDateTime.now().plusDays(2).withSecond(0).withNano(0))
//                 .deleted(true)
//                 .build();
        
//         testPlan.setOrderedQuantities(Arrays.asList(testOrderedQuantity, deletedOq));
//         testPackage.setListPlan(Arrays.asList(testPlan));
//         when(packageDb.findByIdWithPlansNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

//         PackageDetailResponseDTO result = packageRestService.getPackageById("PACK-USER001-001");

//         assertNotNull(result);
//         assertThat(result.getListPlan().get(0).getListActivity(), hasSize(1));
//     }

//     @Test
//     void testConvertToPackageDetailResponseDTO_WithNullOrderedQuantities() {
//         testPlan.setOrderedQuantities(null);
//         testPackage.setListPlan(Arrays.asList(testPlan));
//         when(packageDb.findByIdWithPlansNotDeleted("PACK-USER001-001")).thenReturn(Optional.of(testPackage));

//         PackageDetailResponseDTO result = packageRestService.getPackageById("PACK-USER001-001");

//         assertNotNull(result);
//         assertThat(result.getListPlan(), hasSize(1));
//         assertThat(result.getListPlan().get(0).getListActivity(), hasSize(0));
//     }
// }
