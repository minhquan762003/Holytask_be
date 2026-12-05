package com.mq76.holyTask_be.repository;

import com.mq76.holyTask_be.entity.VisitSchedule;
import java.util.Date;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VisitScheduleRepository extends JpaRepository<VisitSchedule, Integer> {
    List<VisitSchedule> findByPriest_Id(Integer priestId);

    List<VisitSchedule> findByDatetimeBetween(Date from, Date to);

    /** @param targetDate ngày dạng dd/MM/yyyy */
    @Query(
        value = "SELECT * FROM visit_schedules WHERE TRUNC(datetime) = TO_DATE(:targetDate, 'DD/MM/YYYY')",
        nativeQuery = true
    )
    List<VisitSchedule> findVisitByDate(@Param("targetDate") String targetDate);

    /** @param targetDate ngày dạng dd/MM/yyyy */
    @Query(
        value = "SELECT * FROM visit_schedules WHERE TRUNC(datetime) = TO_DATE(:targetDate, 'DD/MM/YYYY')" +
            " AND priest_id = :priestId",
        nativeQuery = true
    )
    List<VisitSchedule> findVisitByPriestIdAndDate(
        @Param("targetDate") String targetDate,
        @Param("priestId") Integer priestId
    );

    @Query(value = "SELECT * FROM visit_schedules WHERE status = 1", nativeQuery = true)
    List<VisitSchedule> findAllVisitSchedulesActive();
}
