package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.MassSchedule;
import com.mq76.holyTask_be.service.MassScheduleService;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mass")
@RequiredArgsConstructor
public class MassScheduleController extends BaseController {

    private final MassScheduleService massScheduleService;

    @PostMapping
    public ResponseEntity<ResponseObject> createOrUpdateMass(@RequestBody MassSchedule mass) {
        return respond(massScheduleService.createOrUpdateMass(mass));
    }

    @GetMapping("/priest/{priestId}")
    public ResponseEntity<ResponseObject> getByPriestId(@PathVariable Integer priestId) {
        return respond(massScheduleService.getByPriestId(priestId));
    }

    @GetMapping("/range")
    public ResponseEntity<ResponseObject> getMassInRange(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
    ) {
        return respond(massScheduleService.findByDatetimeBetween(from, to));
    }
}
