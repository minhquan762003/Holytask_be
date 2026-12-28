package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Deanery;
import com.mq76.holyTask_be.entity.Diocese;
import com.mq76.holyTask_be.security.AccessControlService;
import com.mq76.holyTask_be.service.StructureService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** Cơ cấu giáo phận → giáo hạt → giáo xứ, và tổng quan cho cấp giám sát. */
@RestController
@RequestMapping("/api/structure")
@RequiredArgsConstructor
public class StructureController extends BaseController {

    private final AccessControlService access;
    private final StructureService structureService;

    @GetMapping("/dioceses")
    @PreAuthorize("@access.has('PARISH_VIEW')")
    public ResponseEntity<ResponseObject> dioceses() {
        return respond(structureService.listDioceses(access.current()));
    }

    @PostMapping("/dioceses")
    @PreAuthorize("@access.has('SYSTEM_ADMIN')")
    public ResponseEntity<ResponseObject> saveDiocese(@RequestBody Diocese diocese) {
        return respond(structureService.saveDiocese(diocese));
    }

    @DeleteMapping("/dioceses/{id}")
    @PreAuthorize("@access.has('SYSTEM_ADMIN')")
    public ResponseEntity<ResponseObject> deleteDiocese(@PathVariable Integer id) {
        return respond(structureService.deleteDiocese(id));
    }

    @GetMapping("/deaneries")
    @PreAuthorize("@access.has('PARISH_VIEW')")
    public ResponseEntity<ResponseObject> deaneries(@RequestParam(required = false) Integer dioceseId) {
        return respond(structureService.listDeaneries(access.current(), dioceseId));
    }

    @PostMapping("/deaneries")
    @PreAuthorize("@access.has('STRUCTURE_MANAGE')")
    public ResponseEntity<ResponseObject> saveDeanery(@RequestBody Deanery deanery) {
        return respond(structureService.saveDeanery(access.current(), deanery));
    }

    @DeleteMapping("/deaneries/{id}")
    @PreAuthorize("@access.has('STRUCTURE_MANAGE')")
    public ResponseEntity<ResponseObject> deleteDeanery(@PathVariable Integer id) {
        return respond(structureService.deleteDeanery(access.current(), id));
    }

    @GetMapping("/parishes")
    @PreAuthorize("@access.has('PARISH_VIEW')")
    public ResponseEntity<ResponseObject> parishes() {
        return respond(structureService.listParishes(access.current()));
    }

    /** Body: {"deaneryId": 3} hoặc {"deaneryId": null} để bỏ khỏi giáo hạt. */
    @PutMapping("/parishes/{parishId}/deanery")
    @PreAuthorize("@access.has('STRUCTURE_MANAGE')")
    public ResponseEntity<ResponseObject> setParishDeanery(
        @PathVariable Integer parishId,
        @RequestBody Map<String, Integer> body
    ) {
        return respond(structureService.setParishDeanery(access.current(), parishId, body.get("deaneryId")));
    }

    /** Số liệu từng giáo xứ trong phạm vi (Giám mục, Tổng đại diện, Quản hạt). */
    @GetMapping("/overview")
    @PreAuthorize("@access.has('STATISTICS_VIEW')")
    public ResponseEntity<ResponseObject> overview(@RequestParam(required = false) Integer year) {
        return respond(structureService.overview(access.current(), year));
    }
}
