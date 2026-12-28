package com.mq76.holyTask_be.entity;

import jakarta.persistence.*;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "parishes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Parish {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;
    private String location;

    /** Giáo hạt chứa giáo xứ (null = chưa xếp vào giáo hạt nào). */
    @ManyToOne
    @JoinColumn(name = "deanery_id")
    private Deanery deanery;

    @Column(name = "updated_user")
    private String updatedUser;

    @Column(name = "created_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;

    @Column(name = "updated_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;

    @Column(name = "created_user")
    private String createdUser;

    @Column(name = "is_selected")
    private Integer isSelected;
}
