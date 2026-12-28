package com.mq76.holyTask_be.repository;

import com.mq76.holyTask_be.entity.SacramentRecord;
import com.mq76.holyTask_be.enums.SacramentType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SacramentRecordRepository extends JpaRepository<SacramentRecord, Long> {
    /** Toàn bộ hồ sơ bí tích (còn hiệu lực) của các giáo dân thuộc một giáo xứ. */
    @Query(
        "SELECT r FROM SacramentRecord r JOIN FETCH r.parishioner p LEFT JOIN FETCH p.subParish sp " +
        "WHERE sp.parish.id = :parishId AND r.status = 1 ORDER BY r.receivedDate DESC, r.id DESC"
    )
    List<SacramentRecord> findActiveByParishId(@Param("parishId") Integer parishId);

    @Query(
        "SELECT r FROM SacramentRecord r JOIN FETCH r.parishioner p " +
        "WHERE p.id = :parishionerId AND r.status = 1 ORDER BY r.receivedDate ASC, r.id ASC"
    )
    List<SacramentRecord> findActiveByParishionerId(@Param("parishionerId") Integer parishionerId);

    @Query(
        "SELECT COUNT(r) FROM SacramentRecord r WHERE r.parishioner.id = :parishionerId " +
        "AND r.type = :type AND r.status = 1 AND (:excludeId IS NULL OR r.id <> :excludeId)"
    )
    long countActiveDuplicates(
        @Param("parishionerId") Integer parishionerId,
        @Param("type") SacramentType type,
        @Param("excludeId") Long excludeId
    );
}
