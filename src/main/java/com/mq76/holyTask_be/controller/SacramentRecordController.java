package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.dto.SacramentRecordRequest;
import com.mq76.holyTask_be.security.UserPrincipal;
import com.mq76.holyTask_be.service.SacramentRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** Sổ bộ bí tích. */
@RestController
@RequestMapping("/api/sacrament")
@RequiredArgsConstructor
public class SacramentRecordController extends BaseController {

    private final SacramentRecordService sacramentRecordService;

    /** Danh sách hồ sơ của giáo xứ, lọc theo loại (mã) và từ khóa nếu có. */
    @GetMapping("/parish/{parishId}")
    @PreAuthorize("@access.can('SACRAMENT_VIEW', #parishId)")
    public ResponseEntity<ResponseObject> getByParish(
        @PathVariable Integer parishId,
        @RequestParam(required = false) Integer type,
        @RequestParam(required = false) String keyword
    ) {
        return respond(sacramentRecordService.getByParish(parishId, type, keyword));
    }

    @GetMapping("/parishioner/{parishionerId}")
    @PreAuthorize("@access.canOnParishioner('SACRAMENT_VIEW', #parishionerId)")
    public ResponseEntity<ResponseObject> getByParishioner(@PathVariable Integer parishionerId) {
        return respond(sacramentRecordService.getByParishioner(parishionerId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@access.canOnSacrament('SACRAMENT_VIEW', #id)")
    public ResponseEntity<ResponseObject> getById(@PathVariable Long id) {
        return respond(sacramentRecordService.getById(id));
    }

    @PostMapping("/save")
    @PreAuthorize("@access.canOnSacramentRequest('SACRAMENT_EDIT', #request)")
    public ResponseEntity<ResponseObject> save(
        @RequestBody SacramentRecordRequest request,
        @AuthenticationPrincipal UserPrincipal user
    ) {
        return respond(sacramentRecordService.save(request, user != null ? user.getUsername() : null));
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("@access.canOnSacrament('SACRAMENT_DELETE', #id)")
    public ResponseEntity<ResponseObject> delete(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal user) {
        return respond(sacramentRecordService.delete(id, user != null ? user.getUsername() : null));
    }
}
