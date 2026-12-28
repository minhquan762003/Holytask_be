package com.mq76.holyTask_be.service.impl;

import static org.assertj.core.api.Assertions.assertThat;

import com.mq76.holyTask_be.dto.ParishStatisticsDTO;
import com.mq76.holyTask_be.dto.ParishStatisticsDTO.Birthday;
import com.mq76.holyTask_be.dto.ParishStatisticsDTO.CountItem;
import com.mq76.holyTask_be.entity.MassSchedule;
import com.mq76.holyTask_be.entity.ParishionerProfile;
import com.mq76.holyTask_be.entity.SacramentRecord;
import com.mq76.holyTask_be.entity.SubParish;
import com.mq76.holyTask_be.entity.VisitSchedule;
import com.mq76.holyTask_be.enums.SacramentType;
import com.mq76.holyTask_be.enums.VisitType;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class ParishStatisticsCalculatorTest {

    static final LocalDate TODAY = LocalDate.of(2026, 12, 20);

    private ParishionerProfile person(int id, String name, LocalDate birth, String subParish) {
        ParishionerProfile p = new ParishionerProfile();
        p.setId(id);
        p.setFullName(name);
        p.setDateOfBirth(birth != null ? Date.valueOf(birth) : null);
        p.setCreatedAt(Date.valueOf(LocalDate.of(2026, 3, 1)));
        if (subParish != null) {
            SubParish sp = new SubParish();
            sp.setName(subParish);
            p.setSubParish(sp);
        }
        return p;
    }

    private long count(List<CountItem> items, String key) {
        return items.stream().filter(i -> i.getKey().equals(key)).findFirst().orElseThrow().getCount();
    }

    @Test
    void ageGroups_coverEveryBucket() {
        List<CountItem> groups = ParishStatisticsCalculator.ageGroups(
            List.of(
                person(1, "A", LocalDate.of(2020, 1, 1), null),
                person(2, "B", LocalDate.of(2000, 1, 1), null),
                person(3, "C", LocalDate.of(1980, 1, 1), null),
                person(4, "D", LocalDate.of(1950, 1, 1), null),
                person(5, "E", null, null)
            ),
            TODAY
        );
        assertThat(groups).extracting(CountItem::getCount).containsExactly(1L, 1L, 1L, 1L, 1L);
    }

    @Test
    void birthdays_wrapToNextYearAndSortByDays() {
        List<Birthday> list = ParishStatisticsCalculator.upcomingBirthdays(
            List.of(
                person(1, "Năm mới", LocalDate.of(1990, 1, 5), null),
                person(2, "Hôm nay", LocalDate.of(1990, 12, 20), null),
                person(3, "Đã qua", LocalDate.of(1990, 12, 1), null),
                person(4, "Xa", LocalDate.of(1990, 3, 1), null)
            ),
            TODAY,
            30
        );
        assertThat(list).extracting(Birthday::getFullName).containsExactly("Hôm nay", "Năm mới");
        assertThat(list.get(0).getTurningAge()).isEqualTo(36);
        assertThat(list.get(1).getBirthday()).isEqualTo(LocalDate.of(2027, 1, 5));
        assertThat(list.get(1).getDaysUntil()).isEqualTo(16);
    }

    @Test
    void leapDayBirthday_fallsOnFeb28InCommonYear() {
        assertThat(
            ParishStatisticsCalculator.nextBirthday(LocalDate.of(2000, 2, 29), LocalDate.of(2027, 2, 1))
        ).isEqualTo(LocalDate.of(2027, 2, 28));
    }

    @Test
    void calculate_countsOnlyTheRequestedYear() {
        ParishionerProfile a = person(1, "A", LocalDate.of(2000, 1, 1), "Giáo họ Thánh Giuse");
        ParishionerProfile b = person(2, "B", LocalDate.of(2001, 1, 1), "Giáo họ Thánh Giuse");
        ParishionerProfile c = person(3, "C", LocalDate.of(2002, 1, 1), null);

        SacramentRecord s2026 = new SacramentRecord();
        s2026.setType(SacramentType.BAPTISM);
        s2026.setReceivedDate(LocalDate.of(2026, 4, 5));
        SacramentRecord s2025 = new SacramentRecord();
        s2025.setType(SacramentType.BAPTISM);
        s2025.setReceivedDate(LocalDate.of(2025, 4, 5));

        VisitSchedule done = new VisitSchedule();
        done.setVisitType(VisitType.SICK);
        done.setStatus(2);
        done.setDatetime(Date.valueOf(LocalDate.of(2026, 6, 1)));
        VisitSchedule old = new VisitSchedule();
        old.setVisitType(VisitType.SICK);
        old.setStatus(1);
        old.setDatetime(Date.valueOf(LocalDate.of(2024, 6, 1)));

        MassSchedule m = new MassSchedule();
        m.setDatetime(LocalDateTime.of(2026, 12, 24, 22, 0));

        ParishStatisticsDTO dto = ParishStatisticsCalculator.calculate(
            2026,
            TODAY,
            List.of(a, b, c),
            List.of(s2026, s2025),
            List.of(done, old),
            List.of(m),
            4
        );

        assertThat(dto.getTotalParishioners()).isEqualTo(3);
        assertThat(dto.getNewParishionersInYear()).isEqualTo(3);
        assertThat(dto.getBySubParish().get(0).getLabel()).isEqualTo("Giáo họ Thánh Giuse");
        assertThat(dto.getBySubParish().get(0).getCount()).isEqualTo(2);
        assertThat(dto.getSacramentsInYear()).isEqualTo(1);
        assertThat(dto.getSacramentsByType()).hasSize(SacramentType.values().length);
        assertThat(count(dto.getSacramentsByType(), "1")).isEqualTo(1);
        assertThat(dto.getVisitsInYear()).isEqualTo(1);
        assertThat(count(dto.getVisitsByStatus(), "DONE")).isEqualTo(1);
        assertThat(count(dto.getVisitsByType(), "SICK")).isEqualTo(1);
        assertThat(dto.getMassesInYear()).isEqualTo(1);
        assertThat(dto.getIntentionsInYear()).isEqualTo(4);
    }
}
