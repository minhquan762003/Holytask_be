package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** Thống kê mục vụ. */
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController extends BaseController {

    private final StatisticsService statisticsService;

    @GetMapping("/parish/{parishId}")
    @PreAuthorize("@access.can('STATISTICS_VIEW', #parishId) and (#priestId == null or @access.priestInParish(#priestId, #parishId))")
    public ResponseEntity<ResponseObject> getParishStatistics(
        @PathVariable Integer parishId,
        @RequestParam(required = false) Integer priestId,
        @RequestParam(required = false) Integer year
    ) {
        return respond(statisticsService.getParishStatistics(parishId, priestId, year));
    }
}
