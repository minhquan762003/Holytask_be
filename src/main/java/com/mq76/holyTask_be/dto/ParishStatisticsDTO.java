package com.mq76.holyTask_be.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Số liệu thống kê mục vụ của một giáo xứ trong một năm. */
@Data
public class ParishStatisticsDTO {

    private int year;
    private long totalParishioners;
    private long newParishionersInYear;
    private List<CountItem> bySubParish = new ArrayList<>();
    private List<CountItem> byGroup = new ArrayList<>();
    /** CHILD (0-12), YOUTH (13-30), ADULT (31-59), ELDERLY (60+), UNKNOWN */
    private List<CountItem> byAgeGroup = new ArrayList<>();
    private long sacramentsInYear;
    private List<CountItem> sacramentsByType = new ArrayList<>();
    private long visitsInYear;
    private List<CountItem> visitsByType = new ArrayList<>();
    /** IN_PROGRESS (0), PENDING (1), DONE (2) */
    private List<CountItem> visitsByStatus = new ArrayList<>();
    private long massesInYear;
    private long intentionsInYear;
    private List<Birthday> upcomingBirthdays = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CountItem {

        private String key;
        private String label;
        private long count;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Birthday {

        private Integer parishionerId;
        private String fullName;
        private String subParishName;
        private String phoneNumber;
        private LocalDate birthday;
        private int turningAge;
        private long daysUntil;
    }
}
