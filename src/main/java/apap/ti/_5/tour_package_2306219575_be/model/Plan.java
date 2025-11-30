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
@Table(name = "plan")
public class Plan {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "package_id", nullable = false, referencedColumnName = "id")
    private Package packageEntity;
    
    @Column(nullable = false)
    private String planName;
    
    @Column(name = "activity_type", nullable = false)
    private String activityType;
    
    @Column(nullable = false)
    private Long price;
    
    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;
    
    @Column(name = "end_date", nullable = false)
    private LocalDateTime endDate;
    
    @Column(name = "start_location", nullable = false)
    private String startLocation;
    
    @Column(name = "end_location", nullable = false)
    private String endLocation;
    
    @Column(nullable = false)
    private String status;
    
    @JsonIgnore
    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderedQuantity> orderedQuantities;
    
    // Callback untuk memastikan waktu akurat hingga menit sebelum persist
    @PrePersist
    @PreUpdate
    private void ensureMinutePrecision() {
        if (this.startDate != null) {
            this.startDate = this.startDate.withSecond(0).withNano(0);
        }
        if (this.endDate != null) {
            this.endDate = this.endDate.withSecond(0).withNano(0);
        }
    }
}