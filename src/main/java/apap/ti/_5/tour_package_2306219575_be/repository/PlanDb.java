package apap.ti._5.tour_package_2306219575_be.repository;

import apap.ti._5.tour_package_2306219575_be.model.Plan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PlanDb extends JpaRepository<Plan, UUID> {
    @Query("SELECT COUNT(p) FROM Plan p WHERE p.packageEntity.id = :packageId")
    Long countByPackageId(@Param("packageId") String packageId);
    
    @Query("SELECT p FROM Plan p WHERE p.packageEntity.id = :packageId AND p.status != 'Deleted'")
    List<Plan> findByPackageId(@Param("packageId") String packageId);
    
    @Query("SELECT p FROM Plan p WHERE p.id = :planId AND p.status != 'Deleted'")
    Optional<Plan> findByIdNotDeleted(@Param("planId") UUID planId);
    
    @Query("SELECT p FROM Plan p WHERE p.id = :planId AND p.packageEntity.id = :packageId AND p.status != 'Deleted'")
    Optional<Plan> findByIdAndPackageId(@Param("planId") UUID planId, @Param("packageId") String packageId);

    @Query("SELECT COUNT(p) FROM Plan p WHERE p.packageEntity.id = :packageId AND p.status != 'Deleted'")
    Long countByPackageIdNotDeleted(@Param("packageId") String packageId);
    
    @Query("SELECT p FROM Plan p WHERE p.packageEntity.id = :packageId AND p.status != 'Deleted'")
    List<Plan> findByPackageIdNotDeleted(@Param("packageId") String packageId);
    
    @Query("SELECT p FROM Plan p WHERE p.id = :planId AND p.packageEntity.id = :packageId AND p.status != 'Deleted'")
    Optional<Plan> findByIdAndPackageIdNotDeleted(@Param("planId") UUID planId, @Param("packageId") String packageId);
    
    @Query("SELECT COUNT(p) FROM Plan p WHERE p.status != 'Deleted'")
    Long countNotDeleted();
    // NEW: Query with eager loading of OrderedQuantities and Activity
    @Query("SELECT DISTINCT p FROM Plan p " +
           "LEFT JOIN FETCH p.orderedQuantities oq " +
           "LEFT JOIN FETCH oq.activity " +
           "WHERE p.packageEntity.id = :packageId AND p.status != 'Deleted'")
    List<Plan> findByPackageIdWithOrderedQuantities(@Param("packageId") String packageId);
}