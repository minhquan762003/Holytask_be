package com.mq76.holyTask_be.dto;

import java.time.LocalDate;
import lombok.Data;

/** Dữ liệu tạo / cập nhật một hồ sơ bí tích. */
@Data
public class SacramentRecordRequest {

    private Long id;
    private Integer parishionerId;
    /** Mã loại bí tích (xem SacramentType.code) */
    private Integer type;
    private LocalDate receivedDate;
    private String receivedPlace;
    private String ministerName;
    private String certificateNumber;
    private String bookNumber;
    private String pageNumber;
    private String sponsorName;
    private String spouseName;
    private String notes;
}
