package com.mq76.holyTask_be.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.mq76.holyTask_be.enums.IntentionType;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;

/** Ý lễ (sổ xin lễ) gắn với một Thánh lễ. */
@Entity
@Table(name = "mass_intentions")
@Data
@NoArgsConstructor
public class MassIntention {

    public static final int STATUS_PENDING = 0;
    public static final int STATUS_ANNOUNCED = 1;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mass_id", nullable = false)
    private MassSchedule mass;

    /** Người xin lễ */
    @Column(name = "requester_name", nullable = false)
    private String requesterName;

    @Column(name = "requester_phone")
    private String requesterPhone;

    @Enumerated(EnumType.STRING)
    @Column(name = "intention_type", nullable = false)
    private IntentionType intentionType;

    /** Nội dung ý lễ, ví dụ: "Cầu cho linh hồn Giuse". */
    @Column(name = "content", nullable = false, length = 1000)
    private String content;

    /** Bổng lễ (không bắt buộc). */
    @Column(name = "offering_amount", precision = 15, scale = 0)
    private BigDecimal offeringAmount;

    /** 0 = chưa đọc, 1 = đã đọc trong Thánh lễ */
    @Column(name = "status")
    private Integer status = STATUS_PENDING;

    @Column(name = "created_user")
    private String createdUser;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @JsonProperty("massId")
    public Integer getMassId() {
        return mass != null ? mass.getId() : null;
    }
}
