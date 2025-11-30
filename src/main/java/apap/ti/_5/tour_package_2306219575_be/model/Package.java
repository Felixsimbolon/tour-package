package apap.ti._5.tour_package_2306219575_be.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder    
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "package")
public class Package {
    @Id
    @Column(name = "id", nullable = false)
    private String id;

    @Column(name = "package_name", nullable = false)
    private String packageName;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "quota", nullable = false)
    private Integer quota;

    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDateTime endDate;

    @Column(name = "price", nullable = false)
    private Long price;

    @Column(name = "status", nullable = false)
    @Builder.Default
    private String status = "Pending";

    @Column(name = "bill_id")
    private UUID billId;

    @JsonIgnore
    @OneToMany(mappedBy = "packageEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Plan> listPlan;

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