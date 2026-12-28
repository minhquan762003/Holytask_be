package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Parish;
import com.mq76.holyTask_be.security.UserPrincipal;
import com.mq76.holyTask_be.service.ParishService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import com.mq76.holyTask_be.security.AccessControlService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/Parish")
@RequiredArgsConstructor
public class ParishController extends BaseController {

    private final ParishService parishService;
    private final AccessControlService access;

    @PostMapping("/add")
    @PreAuthorize("@access.has('STRUCTURE_MANAGE')")
    public ResponseEntity<ResponseObject> createParish(
        @RequestBody Parish parish,
        @AuthenticationPrincipal UserPrincipal user
    ) {
        return respond(parishService.createParish(parish, user));
    }

    @PutMapping("/update")
    @PreAuthorize("@access.can('PARISH_EDIT', #parish.id)")
    public ResponseEntity<ResponseObject> updateParish(
        @RequestBody Parish parish,
        @AuthenticationPrincipal UserPrincipal user
    ) {
        return respond(parishService.updateParish(parish, user));
    }

    @DeleteMapping("/delete/{parishId}")
    @PreAuthorize("@access.can('STRUCTURE_MANAGE', #parishId)")
    public ResponseEntity<ResponseObject> deleteParish(@PathVariable Integer parishId) {
        return respond(parishService.deleteParish(parishId));
    }

    @GetMapping("/find")
    @PreAuthorize("@access.has('PARISH_VIEW')")
    public ResponseEntity<ResponseObject> findByNameContainingIgnoreCase(@RequestParam String name) {
        return respond(parishService.findByNameContainingIgnoreCase(name));
    }

    @GetMapping("/parishId/{parishId}")
    @PreAuthorize("@access.canViewParish(#parishId)")
    public ResponseEntity<ResponseObject> findByParishId(@PathVariable Integer parishId) {
        return respond(parishService.findByParishId(parishId));
    }

    @GetMapping("/getAllParish")
    @PreAuthorize("@access.has('PARISH_VIEW')")
    public ResponseEntity<ResponseObject> getAllParish() {
        return respond(access.scoped(parishService.getAllParish(), Parish::getId));
    }

    @GetMapping("/getParishIsSelected")
    @PreAuthorize("@access.has('PARISH_VIEW')")
    public ResponseEntity<ResponseObject> getParishIsSelected() {
        return respond(access.scoped(parishService.findUnselectedParishes(), Parish::getId));
    }
}
