package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.dto.SendEmailRequest;
import com.mq76.holyTask_be.entity.VisitSchedule;
import com.mq76.holyTask_be.service.VisitScheduleService;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/visitSchedule")
@RequiredArgsConstructor
@PreAuthorize("@access.has('PASTORAL_WORK')")
public class VisitScheduleController extends BaseController {

    private final VisitScheduleService visitScheduleService;

    @PostMapping("/add")
    @PreAuthorize("@access.has('PASTORAL_WORK') and @access.isSelfPriest(#visitSchedule.priest?.id)")
    public ResponseEntity<ResponseObject> createScheduleVisit(@RequestBody VisitSchedule visitSchedule) {
        return respond(visitScheduleService.createScheduleVisit(visitSchedule));
    }

    @GetMapping("/{priestId}")
    @PreAuthorize("@access.isSelfPriest(#priestId)")
    public ResponseEntity<ResponseObject> getVisitsByPriestId(@PathVariable Integer priestId) {
        return respond(visitScheduleService.getVisitsByPriestId(priestId));
    }

    @GetMapping("/range")
    @PreAuthorize("@access.has('SYSTEM_ADMIN')")
    public ResponseEntity<ResponseObject> getVisitsInRange(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date to
    ) {
        return respond(visitScheduleService.findByDatetimeBetween(from, to));
    }

    @PutMapping("/update/{id}")
    @PreAuthorize("@access.ownsVisit(#id)")
    public ResponseEntity<ResponseObject> updateScheduleById(
        @RequestBody VisitSchedule visitSchedule,
        @PathVariable Integer id
    ) {
        return respond(visitScheduleService.updateScheduleVisit(visitSchedule, id));
    }

    @GetMapping("/idVisit/{id}")
    @PreAuthorize("@access.ownsVisit(#id)")
    public ResponseEntity<ResponseObject> getByIdVisit(@PathVariable Integer id) {
        return respond(visitScheduleService.findById(id));
    }

    @PostMapping("/sendEmail")
    @PreAuthorize("@access.ownsVisit(#request.idVisit)")
    public ResponseEntity<ResponseObject> sendEmailForVisit(@RequestBody SendEmailRequest request) {
        return respond(visitScheduleService.sendEmailNotification(request.getIdVisit(), request.getEmail()));
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("@access.ownsVisit(#id)")
    public ResponseEntity<ResponseObject> deleteScheduleById(@PathVariable Integer id) {
        return respond(visitScheduleService.deleteScheduleVisit(id));
    }

    /** @param strDate ngày dạng dd/MM/yyyy */
    @GetMapping("/byDate/priestId/{priestId}")
    @PreAuthorize("@access.isSelfPriest(#priestId)")
    public ResponseEntity<ResponseObject> findVisitByDate(
        @RequestParam String strDate,
        @PathVariable Integer priestId
    ) {
        return respond(visitScheduleService.findVisitByPriestIdAndDate(strDate, priestId));
    }

    @GetMapping("/scheduleId/{scheduleId}")
    @PreAuthorize("@access.ownsVisit(#scheduleId)")
    public ResponseEntity<ResponseObject> getScheduleById(@PathVariable Integer scheduleId) {
        return respond(visitScheduleService.getVisitByScheduleId(scheduleId));
    }

    @PutMapping("/setStatus/{scheduleId}")
    @PreAuthorize("@access.ownsVisit(#scheduleId)")
    public ResponseEntity<ResponseObject> setStatusByScheduleId(@PathVariable Integer scheduleId) {
        return respond(visitScheduleService.setStatusByScheduleId(scheduleId));
    }
}
