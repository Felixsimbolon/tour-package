package apap.ti._5.tour_package_2306219575_be.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ordered_quantity")
public class OrderedQuantity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false, referencedColumnName = "id")
    private Plan plan;
    
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "activity_id", nullable = false, referencedColumnName = "id")
    private Activity activity;
    
    @Column(nullable = false)
    private int orderedQuota;
    
    @Column(nullable = false)
    private int quota;
    
    @Column(nullable = false)
    private Long price;
    
    @Column(nullable = false)
    private LocalDateTime startDate;
    
    @Column(nullable = true)
    private LocalDateTime endDate;

    @Column(nullable = false)
    @Builder.Default
    private Boolean deleted = false;
}

