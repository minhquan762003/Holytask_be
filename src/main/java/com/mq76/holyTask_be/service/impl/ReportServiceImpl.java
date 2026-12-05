package com.mq76.holyTask_be.service.impl;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Report;
import com.mq76.holyTask_be.enums.ReportType;
import com.mq76.holyTask_be.repository.ReportRepository;
import com.mq76.holyTask_be.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ReportRepository reportRepository;

    @Override
    public ResponseObject createOrUpdateReport(Report report) {
        try {
            return ResponseObject.success(reportRepository.save(report));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject findByPriestId(Integer priestId) {
        try {
            return ResponseObject.success(reportRepository.findByPriest_Id(priestId));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject findByType(ReportType type) {
        try {
            return ResponseObject.success(reportRepository.findByType(type));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }
}
