package com.mq76.holyTask_be.entity;

import com.mq76.holyTask_be.enums.SacramentType;
import com.mq76.holyTask_be.enums.SacramentTypeConverter;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "SACRAMENT_RECORD")
@Getter
@Setter
public class SacramentRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    /**
     * Giáo dân sở hữu hồ sơ bí tích
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PARISHIONER_ID", nullable = false)
    private ParishionerProfile parishioner;

    /**
     * Loại bí tích
     */
    @Convert(converter = SacramentTypeConverter.class)
    @Column(name = "TYPE", nullable = false)
    private SacramentType type;

    /**
     * Ngày lãnh nhận bí tích
     */
    @Column(name = "RECEIVED_DATE")
    private LocalDate receivedDate;

    /**
     * Nơi lãnh nhận bí tích
     */
    @Column(name = "RECEIVED_PLACE")
    private String receivedPlace;

    /**
     * Linh mục / Giám mục chủ sự
     */
    @Column(name = "MINISTER_NAME")
    private String ministerName;

    /**
     * Số chứng thư
     */
    @Column(name = "CERTIFICATE_NUMBER")
    private String certificateNumber;

    /**
     * Số quyển sổ
     */
    @Column(name = "BOOK_NUMBER")
    private String bookNumber;

    /**
     * Số trang
     */
    @Column(name = "PAGE_NUMBER")
    private String pageNumber;

    /**
     * Người đỡ đầu
     */
    @Column(name = "SPONSOR_NAME")
    private String sponsorName;

    /**
     * Người phối ngẫu
     */
    @Column(name = "SPOUSE_NAME")
    private String spouseName;

    /**
     * Trạng thái hồ sơ
     */
    @Column(name = "STATUS")
    private Integer status = 1;

    /**
     * Ghi chú
     */
    @Column(name = "NOTES")
    private String notes;

    /**
     * Audit fields
     */
    @Column(name = "CREATED_AT", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;

    @Column(name = "CREATED_BY")
    private String createdBy;

    @Column(name = "UPDATED_BY")
    private String updatedBy;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
