package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.dto.ParishionerRequest;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.service.ParishionerProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/parishionerProfile")
@RequiredArgsConstructor
public class ParishionerProfileController extends BaseController {

    private final ParishionerProfileService parishionerProfileService;

    @PostMapping("/add")
    @PreAuthorize("@access.canOnParishionerRequest('PARISHIONER_EDIT', #request)")
    public ResponseEntity<ResponseObject> createProfile(@RequestBody ParishionerRequest request) {
        return respond(parishionerProfileService.createParishioner(request));
    }

    @PutMapping("/update")
    @PreAuthorize("@access.canOnParishionerRequest('PARISHIONER_EDIT', #request)")
    public ResponseEntity<ResponseObject> updateProfile(@RequestBody ParishionerRequest request) {
        return respond(parishionerProfileService.updateParishioner(request));
    }

    @GetMapping("/subParish/{subParishId}")
    @PreAuthorize("@access.canOnSubParish('PARISHIONER_VIEW', #subParishId)")
    public ResponseEntity<ResponseObject> getBySubParishId(@PathVariable Integer subParishId) {
        return respond(parishionerProfileService.getBySubParishId(subParishId));
    }

    @GetMapping("/parish/{parishId}")
    @PreAuthorize("@access.can('PARISHIONER_VIEW', #parishId)")
    public ResponseEntity<ResponseObject> getByParishId(@PathVariable Integer parishId) {
        return respond(parishionerProfileService.getByParishId(parishId));
    }

    /** groupId = -1 và name = "null" nghĩa là không lọc theo tiêu chí đó. */
    @GetMapping("/parish/group/{parishId}/{groupId}/{name}")
    @PreAuthorize("@access.can('PARISHIONER_VIEW', #parishId)")
    public ResponseEntity<ResponseObject> getByParishIdAndGroupId(
        @PathVariable Integer parishId,
        @PathVariable Integer groupId,
        @PathVariable String name
    ) {
        return respond(parishionerProfileService.findParishioners(parishId, groupId, name));
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("@access.canOnParishioner('PARISHIONER_DELETE', #id)")
    public ResponseEntity<ResponseObject> deleteParishioner(@PathVariable Integer id) {
        return respond(parishionerProfileService.deleteParishioner(id));
    }

    @GetMapping("/orderByViewDate/{parishId}")
    @PreAuthorize("@access.can('PARISHIONER_VIEW', #parishId)")
    public ResponseEntity<ResponseObject> getByParishIdOrderByViewDate(@PathVariable Integer parishId) {
        return respond(parishionerProfileService.getAllParishionersOrderByViewDate(parishId));
    }

    @PutMapping("/setViewDate/{parishionerId}")
    @PreAuthorize("@access.canOnParishioner('PARISHIONER_VIEW', #parishionerId)")
    public ResponseEntity<ResponseObject> setParishionerViewDate(@PathVariable Integer parishionerId) {
        return respond(parishionerProfileService.setParishionerViewDate(parishionerId));
    }
}
