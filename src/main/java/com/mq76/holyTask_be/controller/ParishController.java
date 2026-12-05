package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Parish;
import com.mq76.holyTask_be.security.UserPrincipal;
import com.mq76.holyTask_be.service.ParishService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/Parish")
@RequiredArgsConstructor
public class ParishController extends BaseController {

    private final ParishService parishService;

    @PostMapping("/add")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PRIEST')")
    public ResponseEntity<ResponseObject> createParish(
        @RequestBody Parish parish,
        @AuthenticationPrincipal UserPrincipal user
    ) {
        return respond(parishService.createParish(parish, user));
    }

    @PutMapping("/update")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PRIEST')")
    public ResponseEntity<ResponseObject> updateParish(
        @RequestBody Parish parish,
        @AuthenticationPrincipal UserPrincipal user
    ) {
        return respond(parishService.updateParish(parish, user));
    }

    @DeleteMapping("/delete/{parishId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PRIEST')")
    public ResponseEntity<ResponseObject> deleteParish(@PathVariable Integer parishId) {
        return respond(parishService.deleteParish(parishId));
    }

    @GetMapping("/find")
    public ResponseEntity<ResponseObject> findByNameContainingIgnoreCase(@RequestParam String name) {
        return respond(parishService.findByNameContainingIgnoreCase(name));
    }

    @GetMapping("/parishId/{parishId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PRIEST')")
    public ResponseEntity<ResponseObject> findByParishId(@PathVariable Integer parishId) {
        return respond(parishService.findByParishId(parishId));
    }

    @GetMapping("/getAllParish")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PRIEST')")
    public ResponseEntity<ResponseObject> getAllParish() {
        return respond(parishService.getAllParish());
    }

    @GetMapping("/getParishIsSelected")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PRIEST')")
    public ResponseEntity<ResponseObject> getParishIsSelected() {
        return respond(parishService.findUnselectedParishes());
    }
}
