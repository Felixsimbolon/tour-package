package apap.ti._5.tour_package_2306219575_be.repository;

import apap.ti._5.tour_package_2306219575_be.model.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface ActivityDb extends JpaRepository<Activity, String> {
    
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
}