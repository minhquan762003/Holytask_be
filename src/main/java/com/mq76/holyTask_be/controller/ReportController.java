package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Report;
import com.mq76.holyTask_be.enums.ReportType;
import com.mq76.holyTask_be.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class ReportController extends BaseController {

    private final ReportService reportService;

    @PostMapping("/add")
    public ResponseEntity<ResponseObject> createOrUpdateReport(@RequestBody Report report) {
        return respond(reportService.createOrUpdateReport(report));
    }

    @GetMapping("/{priestId}")
    public ResponseEntity<ResponseObject> findByPriestId(@PathVariable Integer priestId) {
        return respond(reportService.findByPriestId(priestId));
    }

    @GetMapping("/fingByType")
    public ResponseEntity<ResponseObject> findByType(@RequestParam ReportType type) {
        return respond(reportService.findByType(type));
    }
}
