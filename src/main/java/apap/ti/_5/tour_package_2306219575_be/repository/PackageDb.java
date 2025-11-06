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
}