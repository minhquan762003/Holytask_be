package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.SubParish;
import com.mq76.holyTask_be.service.SubParishService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subparish")
@RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('ADMIN', 'PRIEST')")
public class SubParishController extends BaseController {

    private final SubParishService subParishService;

    @PostMapping("/add")
    public ResponseEntity<ResponseObject> createOrUpdateSubParish(@RequestBody SubParish subParish) {
        return respond(subParishService.createOrUpdateSubParish(subParish));
    }

    @GetMapping("/{parishId}")
    public ResponseEntity<ResponseObject> findByParishId(@PathVariable Integer parishId) {
        return respond(subParishService.findByParishId(parishId));
    }

    @GetMapping("/allSubParish")
    public ResponseEntity<ResponseObject> findAllSubParishes() {
        return respond(subParishService.findAllSubParishes());
    }

    @GetMapping("/allGroups")
    public ResponseEntity<ResponseObject> findAllGroups() {
        return respond(subParishService.findAllGroups());
    }

    @PutMapping("/update")
    public ResponseEntity<ResponseObject> updateSubParish(@RequestBody SubParish subParish) {
        return respond(subParishService.updateSubParish(subParish));
    }

    @DeleteMapping("/delete/{subParishId}")
    public ResponseEntity<ResponseObject> deleteSubParish(@PathVariable Integer subParishId) {
        return respond(subParishService.deleteSubParish(subParishId));
    }
}
