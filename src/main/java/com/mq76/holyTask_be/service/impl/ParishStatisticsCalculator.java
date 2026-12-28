package com.mq76.holyTask_be.service.impl;

import com.mq76.holyTask_be.dto.ParishStatisticsDTO;
import com.mq76.holyTask_be.dto.ParishStatisticsDTO.Birthday;
import com.mq76.holyTask_be.dto.ParishStatisticsDTO.CountItem;
import com.mq76.holyTask_be.entity.MassSchedule;
import com.mq76.holyTask_be.entity.ParishionerProfile;
import com.mq76.holyTask_be.entity.SacramentRecord;
import com.mq76.holyTask_be.entity.VisitSchedule;
import com.mq76.holyTask_be.enums.SacramentType;
import com.mq76.holyTask_be.enums.VisitType;
import java.time.Instant;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/**
 * Tính toán số liệu thống kê từ dữ liệu đã nạp. Không truy cập DB để dễ kiểm thử.
 */
public final class ParishStatisticsCalculator {

    static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    static final int BIRTHDAY_WINDOW_DAYS = 30;

    private ParishStatisticsCalculator() {}

    public static ParishStatisticsDTO calculate(
        int year,
        LocalDate today,
        List<ParishionerProfile> parishioners,
        List<SacramentRecord> sacraments,
        List<VisitSchedule> visits,
        List<MassSchedule> masses,
        long intentionsInYear
    ) {
        ParishStatisticsDTO dto = new ParishStatisticsDTO();
        dto.setYear(year);

        // Giáo dân
        dto.setTotalParishioners(parishioners.size());
        dto.setNewParishionersInYear(
            parishioners.stream().filter(p -> yearOf(p.getCreatedAt()) == year).count()
        );
        dto.setBySubParish(
            countBy(parishioners, p -> p.getSubParish() != null ? p.getSubParish().getName() : "Chưa xếp giáo họ")
        );
        dto.setByGroup(
            countBy(parishioners, p -> p.getParishGroup() != null ? p.getParishGroup().getName() : "Chưa tham gia")
        );
        dto.setByAgeGroup(ageGroups(parishioners, today));
        dto.setUpcomingBirthdays(upcomingBirthdays(parishioners, today, BIRTHDAY_WINDOW_DAYS));

        // Bí tích trong năm (đủ 6 loại, kể cả loại bằng 0)
        List<SacramentRecord> sacramentsInYear = sacraments
            .stream()
            .filter(r -> r.getReceivedDate() != null && r.getReceivedDate().getYear() == year)
            .toList();
        dto.setSacramentsInYear(sacramentsInYear.size());
        List<CountItem> byType = new ArrayList<>();
        for (SacramentType t : SacramentType.values()) {
            long c = sacramentsInYear.stream().filter(r -> r.getType() == t).count();
            byType.add(new CountItem(String.valueOf(t.getCode()), t.getDescription(), c));
        }
        dto.setSacramentsByType(byType);

        // Lịch thăm viếng trong năm
        List<VisitSchedule> visitsInYear = visits.stream().filter(v -> yearOf(v.getDatetime()) == year).toList();
        dto.setVisitsInYear(visitsInYear.size());
        List<CountItem> visitTypes = new ArrayList<>();
        for (VisitType t : VisitType.values()) {
            long c = visitsInYear.stream().filter(v -> v.getVisitType() == t).count();
            visitTypes.add(new CountItem(t.name(), t.name(), c));
        }
        dto.setVisitsByType(visitTypes);
        dto.setVisitsByStatus(
            List.of(
                new CountItem("IN_PROGRESS", "Đang thực hiện", countStatus(visitsInYear, 0)),
                new CountItem("PENDING", "Chờ thực hiện", countStatus(visitsInYear, 1)),
                new CountItem("DONE", "Đã hoàn thành", countStatus(visitsInYear, 2))
            )
        );

        // Thánh lễ & ý lễ
        dto.setMassesInYear(
            masses.stream().filter(m -> m.getDatetime() != null && m.getDatetime().getYear() == year).count()
        );
        dto.setIntentionsInYear(intentionsInYear);
        return dto;
    }

    static List<CountItem> ageGroups(List<ParishionerProfile> parishioners, LocalDate today) {
        long child = 0, youth = 0, adult = 0, elderly = 0, unknown = 0;
        for (ParishionerProfile p : parishioners) {
            LocalDate birth = toLocalDate(p.getDateOfBirth());
            if (birth == null || birth.isAfter(today)) {
                unknown++;
                continue;
            }
            int age = (int) ChronoUnit.YEARS.between(birth, today);
            if (age <= 12) child++;
            else if (age <= 30) youth++;
            else if (age <= 59) adult++;
            else elderly++;
        }
        return List.of(
            new CountItem("CHILD", "Thiếu nhi (0-12)", child),
            new CountItem("YOUTH", "Giới trẻ (13-30)", youth),
            new CountItem("ADULT", "Trung niên (31-59)", adult),
            new CountItem("ELDERLY", "Cao niên (60+)", elderly),
            new CountItem("UNKNOWN", "Chưa rõ ngày sinh", unknown)
        );
    }

    /** Sinh nhật trong `windowDays` ngày tới (tính cả hôm nay), sắp xếp theo ngày gần nhất. */
    static List<Birthday> upcomingBirthdays(List<ParishionerProfile> parishioners, LocalDate today, int windowDays) {
        List<Birthday> result = new ArrayList<>();
        for (ParishionerProfile p : parishioners) {
            LocalDate birth = toLocalDate(p.getDateOfBirth());
            if (birth == null || birth.isAfter(today)) {
                continue;
            }
            LocalDate next = nextBirthday(birth, today);
            long days = ChronoUnit.DAYS.between(today, next);
            if (days <= windowDays) {
                result.add(
                    new Birthday(
                        p.getId(),
                        p.getFullName(),
                        p.getSubParish() != null ? p.getSubParish().getName() : null,
                        p.getPhoneNumber(),
                        next,
                        next.getYear() - birth.getYear(),
                        days
                    )
                );
            }
        }
        result.sort(Comparator.comparingLong(Birthday::getDaysUntil).thenComparing(Birthday::getFullName, Comparator.nullsLast(Comparator.naturalOrder())));
        return result;
    }

    /** Ngày sinh nhật kế tiếp; người sinh 29/2 được tính vào 28/2 ở năm không nhuận. */
    static LocalDate nextBirthday(LocalDate birth, LocalDate today) {
        MonthDay md = MonthDay.from(birth);
        LocalDate candidate = md.atYear(today.getYear());
        if (candidate.isBefore(today)) {
            candidate = md.atYear(today.getYear() + 1);
        }
        return candidate;
    }

    static LocalDate toLocalDate(Date date) {
        return date == null ? null : Instant.ofEpochMilli(date.getTime()).atZone(VN_ZONE).toLocalDate();
    }

    private static int yearOf(Date date) {
        LocalDate d = toLocalDate(date);
        return d == null ? -1 : d.getYear();
    }

    private static long countStatus(List<VisitSchedule> visits, int status) {
        return visits.stream().filter(v -> Objects.equals(v.getStatus(), status)).count();
    }

    private static <T> List<CountItem> countBy(List<T> items, Function<T, String> keyFn) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (T item : items) {
            counts.merge(keyFn.apply(item), 1L, Long::sum);
        }
        return counts
            .entrySet()
            .stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .map(e -> new CountItem(e.getKey(), e.getKey(), e.getValue()))
            .toList();
    }
}
