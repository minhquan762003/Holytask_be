package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.SubParish;
import com.mq76.holyTask_be.service.SubParishService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import com.mq76.holyTask_be.security.AccessControlService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subparish")
@RequiredArgsConstructor
public class SubParishController extends BaseController {

    private final SubParishService subParishService;
    private final AccessControlService access;

    @PostMapping("/add")
    @PreAuthorize("@access.canOnSubParishBody('PARISH_EDIT', #subParish)")
    public ResponseEntity<ResponseObject> createOrUpdateSubParish(@RequestBody SubParish subParish) {
        return respond(subParishService.createOrUpdateSubParish(subParish));
    }

    @GetMapping("/{parishId}")
    @PreAuthorize("@access.can('PARISH_VIEW', #parishId)")
    public ResponseEntity<ResponseObject> findByParishId(@PathVariable Integer parishId) {
        return respond(subParishService.findByParishId(parishId));
    }

    @GetMapping("/allSubParish")
    @PreAuthorize("@access.has('PARISH_VIEW')")
    public ResponseEntity<ResponseObject> findAllSubParishes() {
        return respond(access.scoped(subParishService.findAllSubParishes(), (SubParish sp) -> sp.getParish() != null ? sp.getParish().getId() : null));
    }

    @GetMapping("/allGroups")
    @PreAuthorize("@access.has('PARISH_VIEW')")
    public ResponseEntity<ResponseObject> findAllGroups() {
        return respond(subParishService.findAllGroups());
    }

    @PutMapping("/update")
    @PreAuthorize("@access.canOnSubParishBody('PARISH_EDIT', #subParish)")
    public ResponseEntity<ResponseObject> updateSubParish(@RequestBody SubParish subParish) {
        return respond(subParishService.updateSubParish(subParish));
    }

    @DeleteMapping("/delete/{subParishId}")
    @PreAuthorize("@access.canOnSubParish('PARISH_EDIT', #subParishId)")
    public ResponseEntity<ResponseObject> deleteSubParish(@PathVariable Integer subParishId) {
        return respond(subParishService.deleteSubParish(subParishId));
    }
}
