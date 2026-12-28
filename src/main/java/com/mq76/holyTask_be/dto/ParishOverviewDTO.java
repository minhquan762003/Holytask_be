package com.mq76.holyTask_be.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Một giáo xứ trong bảng tổng quan giáo phận / giáo hạt. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParishOverviewDTO {

    private Integer parishId;
    private String parishName;
    private String location;
    private Integer deaneryId;
    private String deaneryName;
    private Integer dioceseId;
    private String dioceseName;
    private String pastorName;
    private Integer pastorPriestId;
    private long parishioners;
    private long sacramentsInYear;
    private long massesInYear;
}
