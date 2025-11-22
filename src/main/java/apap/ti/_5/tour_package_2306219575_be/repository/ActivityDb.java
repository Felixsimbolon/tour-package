package apap.ti._5.tour_package_2306219575_be.repository;

import apap.ti._5.tour_package_2306219575_be.model.Activity;
import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ActivityDb extends JpaRepository<Activity, String> {
    
    // Count activities created on the same date (by date pattern in ID)
    @Query("SELECT COUNT(a) FROM Activity a WHERE a.id LIKE CONCAT('ACT-', :dateStr, '-%')")
    Long countByDatePattern(@Param("dateStr") String dateStr);
    
    // Find all active activities (isDeleted = FALSE) sorted by startDate ascending
    @Query("SELECT a FROM Activity a WHERE a.isDeleted = FALSE ORDER BY a.startDate ASC")
    List<Activity> findAllActiveActivitiesSorted();
    
    // Find activity by ID and active only (isDeleted = FALSE)
    @Query("SELECT a FROM Activity a WHERE a.id = :id AND a.isDeleted = FALSE")
    Optional<Activity> findByIdAndActive(@Param("id") String id);
    
    @Query("SELECT a FROM Activity a WHERE " +
           "a.activityType = :activityType AND " +
           "a.startDate >= :planStartDate AND " +
           "a.endDate <= :planEndDate AND " +
           "a.startLocation = :startLocation AND " +
           "a.endLocation = :endLocation")
    List<Activity> findActivitiesForPlan(
            @Param("activityType") String activityType,
            @Param("planStartDate") LocalDateTime planStartDate,
            @Param("planEndDate") LocalDateTime planEndDate,
            @Param("startLocation") String startLocation,
            @Param("endLocation") String endLocation
    );

    // Fix: Add @Transactional and @Modifying with clearAutomatically
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("UPDATE Activity a SET a.capacity = a.capacity - :orderedQuota WHERE a.id = :activityId")
    void reduceCapacity(@Param("activityId") String activityId, @Param("orderedQuota") Integer orderedQuota);
}