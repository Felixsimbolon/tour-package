package apap.ti._5.tour_package_2306219575_be.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "activity")
public class Activity {
    
    @Id
    @Column(nullable = false)
    private String id;
    
    @Column(nullable = false)
    private String activityName;
    
    @Column(nullable = false)
    private String activityItem;
    
    @Column(nullable = false)
    private int capacity;
    
    @Column(nullable = false)
    private Long price;
    
    @Column(nullable = false)
    private String activityType;
    
    @Column(nullable = false)
    private LocalDateTime startDate;
    
    @Column(nullable = false)
    private LocalDateTime endDate;
    
    @Column(nullable = false)
    private String startLocation;
    
    @Column(nullable = false)
    private String endLocation;
    
    @OneToMany(mappedBy = "activity", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OrderedQuantity> orderedQuantities;
}