package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Report;
import com.mq76.holyTask_be.enums.ReportType;
import com.mq76.holyTask_be.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class ReportController extends BaseController {

    private final ReportService reportService;

    @PostMapping("/add")
    @PreAuthorize("@access.has('PASTORAL_WORK') and @access.isSelfPriest(#report.priest?.id)")
    public ResponseEntity<ResponseObject> createOrUpdateReport(@RequestBody Report report) {
        return respond(reportService.createOrUpdateReport(report));
    }

    @GetMapping("/{priestId}")
    @PreAuthorize("@access.isSelfPriest(#priestId)")
    public ResponseEntity<ResponseObject> findByPriestId(@PathVariable Integer priestId) {
        return respond(reportService.findByPriestId(priestId));
    }

    @GetMapping("/fingByType")
    @PreAuthorize("@access.has('SYSTEM_ADMIN')")
    public ResponseEntity<ResponseObject> findByType(@RequestParam ReportType type) {
        return respond(reportService.findByType(type));
    }
}
