package com.mq76.holyTask_be.repository;

import com.mq76.holyTask_be.entity.Report;
import com.mq76.holyTask_be.enums.ReportType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportRepository extends JpaRepository<Report, Integer> {
    List<Report> findByPriest_Id(Integer priestId);
    List<Report> findByType(ReportType type);
}
