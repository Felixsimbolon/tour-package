package apap.ti._5.tour_package_2306219575_be.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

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

    @OneToMany(mappedBy = "packageEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Plan> listPlan;
}