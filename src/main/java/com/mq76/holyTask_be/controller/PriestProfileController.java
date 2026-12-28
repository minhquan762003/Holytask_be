package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.dto.EditProfile;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.PriestProfile;
import com.mq76.holyTask_be.service.PriestProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import com.mq76.holyTask_be.security.AccessControlService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/priestProfile")
@RequiredArgsConstructor
public class PriestProfileController extends BaseController {

    private final PriestProfileService priestProfileService;
    private final AccessControlService access;

    @PostMapping("/addOrUpdate")
    @PreAuthorize("@access.has('SYSTEM_ADMIN')")
    public ResponseEntity<ResponseObject> createOrUpdateProfile(@RequestBody PriestProfile priestProfile) {
        return respond(priestProfileService.createProfile(priestProfile));
    }

    @GetMapping("/userId/{userId}")
    @PreAuthorize("@access.isSelfUser(#userId)")
    public ResponseEntity<ResponseObject> getByUserId(@PathVariable Integer userId) {
        return respond(priestProfileService.getByUserId(userId));
    }

    @GetMapping("/parishId/{parishId}")
    @PreAuthorize("@access.canViewParish(#parishId)")
    public ResponseEntity<ResponseObject> getByParishId(@PathVariable Integer parishId) {
        return respond(priestProfileService.getByParishId(parishId));
    }

    @PostMapping("/update/{userId}")
    @PreAuthorize("@access.isSelfUser(#userId)")
    public ResponseEntity<ResponseObject> updateProfile(
        @RequestBody EditProfile editProfile,
        @PathVariable Integer userId
    ) {
        return respond(priestProfileService.updateProfile(editProfile, userId, access.current().isSystem()));
    }
}
