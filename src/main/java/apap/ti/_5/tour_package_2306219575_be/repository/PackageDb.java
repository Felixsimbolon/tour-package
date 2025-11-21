package apap.ti._5.tour_package_2306219575_be.repository;

import apap.ti._5.tour_package_2306219575_be.model.Package;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PackageDb extends JpaRepository<Package, String> {
    @Query("SELECT COUNT(p) FROM Package p WHERE p.userId = ?1")
    Long countByUserId(String userId);
    
    // Count packages created on the same date (by date pattern in ID)
    @Query("SELECT COUNT(p) FROM Package p WHERE p.id LIKE CONCAT('PKG-', :dateStr, '-%')")
    Long countByDatePattern(@Param("dateStr") String dateStr);
    
    // Fetch package with plans and activities for detail
    @Query("SELECT p FROM Package p LEFT JOIN FETCH p.listPlan WHERE p.id = ?1")
    Optional<Package> findByIdWithPlans(String id);
    
    // Find all packages that are not deleted
    @Query("SELECT p FROM Package p WHERE p.status != 'Deleted'")
    List<Package> findAllNotDeleted();
    
    // Find package by id that is not deleted
    @Query("SELECT p FROM Package p WHERE p.id = :id AND p.status != 'Deleted'")
    Optional<Package> findByIdNotDeleted(@Param("id") String id);
    
    // Find package by id with plans that is not deleted
    @Query("SELECT p FROM Package p LEFT JOIN FETCH p.listPlan WHERE p.id = :id AND p.status != 'Deleted'")
    Optional<Package> findByIdWithPlansNotDeleted(@Param("id") String id);

    @Query("SELECT COUNT(p) FROM Package p WHERE p.status != 'Deleted'")
    Long countNotDeleted();

    // New: Check if all plans in package are fulfilled
    @Query("SELECT CASE WHEN COUNT(pl) = COUNT(CASE WHEN pl.status = 'Fulfilled' THEN 1 END) " +
           "THEN true ELSE false END " +
           "FROM Plan pl WHERE pl.packageEntity.id = :packageId AND pl.status != 'Deleted'")
    boolean areAllPlansFulfilled(@Param("packageId") String packageId);
    // New: Count unfulfilled plans in package
    @Query("SELECT COUNT(pl) FROM Plan pl " +
       "WHERE pl.packageEntity.id = :packageId AND pl.status != 'Deleted' AND pl.status = 'Unfulfilled'")
    long countUnfulfilledPlans(@Param("packageId") String packageId);
    
    // RBAC: Find all packages with sorting by startDate ascending
    @Query("SELECT p FROM Package p WHERE p.status != 'Deleted' ORDER BY p.startDate ASC")
    List<Package> findAllNotDeletedSortedByStartDate();
    
    // RBAC: Find packages by userId (for Customer to see their own)
    @Query("SELECT p FROM Package p WHERE p.userId = :userId AND p.status != 'Deleted' ORDER BY p.startDate ASC")
    List<Package> findByUserIdNotDeleted(@Param("userId") String userId);
    
    // RBAC: Find packages created by vendors/admin (exclude Customer-created packages)
    @Query("SELECT p FROM Package p WHERE p.status != 'Deleted' ORDER BY p.startDate ASC")
    List<Package> findAllVendorAndAdminPackages();
}