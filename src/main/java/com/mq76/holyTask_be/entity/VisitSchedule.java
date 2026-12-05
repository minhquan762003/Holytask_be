package com.mq76.holyTask_be.entity;

import com.mq76.holyTask_be.enums.VisitType;
import jakarta.persistence.*;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "visit_schedules")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VisitSchedule {

    /** Trạng thái: 0 = đang diễn ra, 1 = chờ thực hiện, 2 = đã hoàn thành. */
    public static final int STATUS_IN_PROGRESS = 0;
    public static final int STATUS_PENDING = 1;
    public static final int STATUS_DONE = 2;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "priest_id")
    private PriestProfile priest;

    @Enumerated(EnumType.STRING)
    private VisitType visitType;

    private Date datetime;
    private String address;

    @Column(name = "created_user")
    private String createdUser;

    @Lob
    private String notes;

    @Column(name = "headline")
    private String headline;

    @Column(name = "status")
    private Integer status;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @CreationTimestamp
    private Date createdAt;

    @UpdateTimestamp
    private Date updatedAt;
}
