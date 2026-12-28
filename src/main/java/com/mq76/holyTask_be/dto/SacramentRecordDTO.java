package com.mq76.holyTask_be.dto;

import com.mq76.holyTask_be.entity.ParishionerProfile;
import com.mq76.holyTask_be.entity.SacramentRecord;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import lombok.Data;

/** Hồ sơ bí tích trả về cho client (kèm thông tin tóm tắt của giáo dân). */
@Data
public class SacramentRecordDTO {

    private Long id;
    private Integer parishionerId;
    private String parishionerName;
    private Date parishionerBirthDate;
    private String subParishName;
    private Integer type;
    private String typeName;
    private LocalDate receivedDate;
    private String receivedPlace;
    private String ministerName;
    private String certificateNumber;
    private String bookNumber;
    private String pageNumber;
    private String sponsorName;
    private String spouseName;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static SacramentRecordDTO from(SacramentRecord r) {
        SacramentRecordDTO dto = new SacramentRecordDTO();
        dto.setId(r.getId());
        ParishionerProfile p = r.getParishioner();
        if (p != null) {
            dto.setParishionerId(p.getId());
            dto.setParishionerName(p.getFullName());
            dto.setParishionerBirthDate(p.getDateOfBirth());
            dto.setSubParishName(p.getSubParish() != null ? p.getSubParish().getName() : null);
        }
        if (r.getType() != null) {
            dto.setType(r.getType().getCode());
            dto.setTypeName(r.getType().getDescription());
        }
        dto.setReceivedDate(r.getReceivedDate());
        dto.setReceivedPlace(r.getReceivedPlace());
        dto.setMinisterName(r.getMinisterName());
        dto.setCertificateNumber(r.getCertificateNumber());
        dto.setBookNumber(r.getBookNumber());
        dto.setPageNumber(r.getPageNumber());
        dto.setSponsorName(r.getSponsorName());
        dto.setSpouseName(r.getSpouseName());
        dto.setNotes(r.getNotes());
        dto.setCreatedAt(r.getCreatedAt());
        dto.setUpdatedAt(r.getUpdatedAt());
        return dto;
    }
}
