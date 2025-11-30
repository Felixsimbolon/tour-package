package apap.ti._5.tour_package_2306219575_be.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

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
    
    @Column(name = "created_by", nullable = false)
    private UUID createdBy;
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean isDeleted = false;
    
    @JsonIgnore
    @OneToMany(mappedBy = "activity", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OrderedQuantity> orderedQuantities;
}