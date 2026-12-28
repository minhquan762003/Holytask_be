package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.dto.MassIntentionRequest;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.MassSchedule;
import com.mq76.holyTask_be.security.UserPrincipal;
import com.mq76.holyTask_be.service.MassScheduleService;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** Lịch Thánh lễ và sổ xin lễ (ý lễ). */
@RestController
@RequestMapping("/api/mass")
@RequiredArgsConstructor
public class MassScheduleController extends BaseController {

    private final MassScheduleService massScheduleService;

    @PostMapping
    @PreAuthorize("@access.canOnMassBody('MASS_EDIT', #mass)")
    public ResponseEntity<ResponseObject> createOrUpdateMass(@RequestBody MassSchedule mass) {
        return respond(massScheduleService.createOrUpdateMass(mass));
    }

    @GetMapping("/priest/{priestId}")
    @PreAuthorize("@access.isSelfPriest(#priestId)")
    public ResponseEntity<ResponseObject> getByPriestId(@PathVariable Integer priestId) {
        return respond(massScheduleService.getByPriestId(priestId));
    }

    @GetMapping("/range")
    @PreAuthorize("@access.has('SYSTEM_ADMIN')")
    public ResponseEntity<ResponseObject> getMassInRange(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
    ) {
        return respond(massScheduleService.findByDatetimeBetween(from, to));
    }

    /** Thánh lễ của một giáo xứ trong khoảng [from, to]. */
    @GetMapping("/parish/{parishId}")
    @PreAuthorize("@access.can('MASS_VIEW', #parishId)")
    public ResponseEntity<ResponseObject> getByParishInRange(
        @PathVariable Integer parishId,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
    ) {
        return respond(massScheduleService.getByParishInRange(parishId, from, to));
    }

    @DeleteMapping("/{massId}")
    @PreAuthorize("@access.canOnMass('MASS_EDIT', #massId)")
    public ResponseEntity<ResponseObject> deleteMass(@PathVariable Integer massId) {
        return respond(massScheduleService.deleteMass(massId));
    }

    @GetMapping("/{massId}/intentions")
    @PreAuthorize("@access.canOnMass('MASS_VIEW', #massId)")
    public ResponseEntity<ResponseObject> getIntentions(@PathVariable Integer massId) {
        return respond(massScheduleService.getIntentions(massId));
    }

    @PostMapping("/intention/save")
    @PreAuthorize("@access.canOnIntentionRequest('INTENTION_EDIT', #request)")
    public ResponseEntity<ResponseObject> saveIntention(
        @RequestBody MassIntentionRequest request,
        @AuthenticationPrincipal UserPrincipal user
    ) {
        return respond(massScheduleService.saveIntention(request, user != null ? user.getUsername() : null));
    }

    @DeleteMapping("/intention/{intentionId}")
    @PreAuthorize("@access.canOnIntention('INTENTION_EDIT', #intentionId)")
    public ResponseEntity<ResponseObject> deleteIntention(@PathVariable Integer intentionId) {
        return respond(massScheduleService.deleteIntention(intentionId));
    }

    /** status: 0 = chưa đọc, 1 = đã đọc. */
    @PutMapping("/intention/{intentionId}/status/{status}")
    @PreAuthorize("@access.canOnIntention('INTENTION_EDIT', #intentionId)")
    public ResponseEntity<ResponseObject> setIntentionStatus(
        @PathVariable Integer intentionId,
        @PathVariable Integer status
    ) {
        return respond(massScheduleService.setIntentionStatus(intentionId, status));
    }
}
