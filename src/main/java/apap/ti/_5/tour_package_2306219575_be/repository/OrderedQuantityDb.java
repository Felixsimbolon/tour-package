package apap.ti._5.tour_package_2306219575_be.repository;

import apap.ti._5.tour_package_2306219575_be.model.OrderedQuantity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderedQuantityDb extends JpaRepository<OrderedQuantity, UUID> {
    
    @Query("SELECT COALESCE(SUM(oq.orderedQuota), 0) FROM OrderedQuantity oq WHERE oq.plan.id = :planId AND oq.deleted = false")
    Integer sumOrderedQuotaByPlanId(@Param("planId") UUID planId);
    
    @Query("SELECT COALESCE(SUM(oq.orderedQuota), 0) FROM OrderedQuantity oq WHERE oq.plan.packageEntity.id = :packageId AND oq.deleted = false")
    Integer sumOrderedQuotaByPackageId(@Param("packageId") String packageId);
    
    @Query("SELECT oq FROM OrderedQuantity oq WHERE oq.id = :id AND oq.deleted = false")
    Optional<OrderedQuantity> findByIdNotDeleted(@Param("id") UUID id);
    
    @Query("SELECT oq FROM OrderedQuantity oq WHERE oq.plan.id = :planId AND oq.deleted = false")
    List<OrderedQuantity> findByPlanIdNotDeleted(@Param("planId") UUID planId);
    
    // NEW: Sum ordered quota untuk plan tertentu (hanya yang tidak deleted)
    @Query("SELECT COALESCE(SUM(oq.orderedQuota), 0) FROM OrderedQuantity oq " +
           "WHERE oq.plan.id = :planId AND oq.deleted = false")
    Integer sumOrderedQuotaByPlanIdNotDeleted(@Param("planId") UUID planId);
    
    // NEW: Find fulfilled OrderedQuantity by Activity ID
    @Query("SELECT oq FROM OrderedQuantity oq WHERE oq.activity.id = :activityId AND oq.plan.status = 'Fulfilled' AND oq.deleted = false")
    List<OrderedQuantity> findFulfilledByActivityId(@Param("activityId") String activityId);
    
    // NEW: Find all OrderedQuantity by Activity ID (for cascade delete)
    @Query("SELECT oq FROM OrderedQuantity oq WHERE oq.activity.id = :activityId AND oq.deleted = false")
    List<OrderedQuantity> findByActivityIdNotDeleted(@Param("activityId") String activityId);
}