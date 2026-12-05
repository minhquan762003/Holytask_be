package com.mq76.holyTask_be.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "mass_schedules")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MassSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "parish_id")
    private Parish parish;

    @ManyToOne
    @JoinColumn(name = "priest_id")
    private PriestProfile priest;

    private String title;
    private LocalDateTime datetime;
    private String location;

    @Lob
    private String description;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
