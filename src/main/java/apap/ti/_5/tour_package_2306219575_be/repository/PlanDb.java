package apap.ti._5.tour_package_2306219575_be.repository;
import apap.ti._5.tour_package_2306219575_be.model.Plan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import apap.ti._5.tour_package_2306219575_be.model.Plan;

import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Repository
public interface PlanDb extends JpaRepository<Plan, UUID> {
    @Query("SELECT COUNT(p) FROM Plan p WHERE p.packageEntity.id = :packageId")
    Long countByPackageId(@Param("packageId") String packageId);
    
    @Query("SELECT p FROM Plan p WHERE p.packageEntity.id = :packageId")
    List<Plan> findByPackageId(@Param("packageId") String packageId);
}
