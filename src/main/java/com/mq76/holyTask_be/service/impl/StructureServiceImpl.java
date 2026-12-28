package com.mq76.holyTask_be.service.impl;

import com.mq76.holyTask_be.constant.MessageConstants;
import com.mq76.holyTask_be.dto.ParishOverviewDTO;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Deanery;
import com.mq76.holyTask_be.entity.Diocese;
import com.mq76.holyTask_be.entity.MassSchedule;
import com.mq76.holyTask_be.entity.Parish;
import com.mq76.holyTask_be.entity.PriestProfile;
import com.mq76.holyTask_be.entity.SacramentRecord;
import com.mq76.holyTask_be.entity.User;
import com.mq76.holyTask_be.enums.Permission;
import com.mq76.holyTask_be.enums.Role;
import com.mq76.holyTask_be.repository.DeaneryRepository;
import com.mq76.holyTask_be.repository.DioceseRepository;
import com.mq76.holyTask_be.repository.MassScheduleRepository;
import com.mq76.holyTask_be.repository.ParishRepository;
import com.mq76.holyTask_be.repository.ParishionerProfileRepository;
import com.mq76.holyTask_be.repository.PriestProfileRepository;
import com.mq76.holyTask_be.repository.SacramentRecordRepository;
import com.mq76.holyTask_be.repository.UserRepository;
import com.mq76.holyTask_be.security.AccessScope;
import com.mq76.holyTask_be.service.StructureService;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StructureServiceImpl implements StructureService {

    private final DioceseRepository dioceseRepository;
    private final DeaneryRepository deaneryRepository;
    private final ParishRepository parishRepository;
    private final PriestProfileRepository priestProfileRepository;
    private final UserRepository userRepository;
    private final ParishionerProfileRepository parishionerRepository;
    private final SacramentRecordRepository sacramentRepository;
    private final MassScheduleRepository massRepository;

    // ------------------------------------------------------------------ giáo phận

    @Override
    @Transactional(readOnly = true)
    public ResponseObject listDioceses(AccessScope actor) {
        if (actor.isSystem()) {
            return ResponseObject.success(dioceseRepository.findAllByOrderByNameAsc());
        }
        Set<Integer> ids = visibleParishes(actor)
            .stream()
            .map(StructureServiceImpl::dioceseIdOf)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        if (actor.dioceseId() != null) {
            ids.add(actor.dioceseId());
        }
        return ResponseObject.success(
            dioceseRepository.findAllByOrderByNameAsc().stream().filter(d -> ids.contains(d.getId())).toList()
        );
    }

    @Override
    @Transactional
    public ResponseObject saveDiocese(Diocese diocese) {
        if (diocese == null || isBlank(diocese.getName())) {
            return ResponseObject.failure(MessageConstants.NAME_REQUIRED, null);
        }
        Diocese entity = diocese.getId() == null
            ? new Diocese()
            : dioceseRepository.findById(diocese.getId()).orElse(null);
        if (entity == null) {
            return ResponseObject.failure(MessageConstants.DIOCESE_NOT_FOUND, null);
        }
        entity.setName(diocese.getName().trim());
        entity.setLocation(diocese.getLocation() != null ? diocese.getLocation().trim() : null);
        return ResponseObject.success(dioceseRepository.save(entity));
    }

    @Override
    @Transactional
    public ResponseObject deleteDiocese(Integer id) {
        if (id == null || !dioceseRepository.existsById(id)) {
            return ResponseObject.failure(MessageConstants.DIOCESE_NOT_FOUND, null);
        }
        boolean inUse =
            !deaneryRepository.findByDiocese_IdOrderByNameAsc(id).isEmpty() ||
            userRepository.findAll().stream().anyMatch(u -> u.getDiocese() != null && id.equals(u.getDiocese().getId()));
        if (inUse) {
            return ResponseObject.failure(MessageConstants.DIOCESE_IN_USE, null);
        }
        dioceseRepository.deleteById(id);
        return ResponseObject.success(id);
    }

    // ------------------------------------------------------------------ giáo hạt

    @Override
    @Transactional(readOnly = true)
    public ResponseObject listDeaneries(AccessScope actor, Integer dioceseId) {
        List<Deanery> all = dioceseId != null
            ? deaneryRepository.findByDiocese_IdOrderByNameAsc(dioceseId)
            : deaneryRepository.findAllByOrderByNameAsc();
        if (actor.isSystem()) {
            return ResponseObject.success(all);
        }
        Set<Integer> visibleDeaneries = visibleParishes(actor)
            .stream()
            .map(p -> p.getDeanery() != null ? p.getDeanery().getId() : null)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        return ResponseObject.success(
            all
                .stream()
                .filter(d ->
                    visibleDeaneries.contains(d.getId()) ||
                    Objects.equals(d.getId(), actor.deaneryId()) ||
                    (actor.dioceseId() != null && actor.dioceseId().equals(d.getDiocese().getId()))
                )
                .toList()
        );
    }

    @Override
    @Transactional
    public ResponseObject saveDeanery(AccessScope actor, Deanery deanery) {
        if (deanery == null || isBlank(deanery.getName())) {
            return ResponseObject.failure(MessageConstants.NAME_REQUIRED, null);
        }
        Integer dioceseId = deanery.getDiocese() != null ? deanery.getDiocese().getId() : null;
        Diocese diocese = dioceseId == null ? null : dioceseRepository.findById(dioceseId).orElse(null);
        if (diocese == null) {
            return ResponseObject.failure(MessageConstants.DIOCESE_NOT_FOUND, null);
        }
        if (!managesDiocese(actor, diocese.getId())) {
            return ResponseObject.failure(MessageConstants.ACCESS_OUT_OF_SCOPE, null);
        }
        Deanery entity;
        if (deanery.getId() == null) {
            entity = new Deanery();
        } else {
            entity = deaneryRepository.findById(deanery.getId()).orElse(null);
            if (entity == null) {
                return ResponseObject.failure(MessageConstants.DEANERY_NOT_FOUND, null);
            }
            if (!managesDiocese(actor, entity.getDiocese().getId())) {
                return ResponseObject.failure(MessageConstants.ACCESS_OUT_OF_SCOPE, null);
            }
        }
        entity.setName(deanery.getName().trim());
        entity.setDiocese(diocese);
        return ResponseObject.success(deaneryRepository.save(entity));
    }

    @Override
    @Transactional
    public ResponseObject deleteDeanery(AccessScope actor, Integer id) {
        Deanery deanery = id == null ? null : deaneryRepository.findById(id).orElse(null);
        if (deanery == null) {
            return ResponseObject.failure(MessageConstants.DEANERY_NOT_FOUND, null);
        }
        if (!managesDiocese(actor, deanery.getDiocese().getId())) {
            return ResponseObject.failure(MessageConstants.ACCESS_OUT_OF_SCOPE, null);
        }
        boolean inUse =
            parishRepository.countByDeanery_Id(id) > 0 ||
            userRepository.findAll().stream().anyMatch(u -> u.getDeanery() != null && id.equals(u.getDeanery().getId()));
        if (inUse) {
            return ResponseObject.failure(MessageConstants.DEANERY_IN_USE, null);
        }
        deaneryRepository.delete(deanery);
        return ResponseObject.success(id);
    }

    // ------------------------------------------------------------------ giáo xứ

    /**
     * Giáo xứ trong phạm vi; người có quyền quản lý cơ cấu thấy thêm các giáo xứ chưa thuộc giáo hạt nào
     * để xếp vào giáo hạt.
     */
    @Override
    @Transactional(readOnly = true)
    public ResponseObject listParishes(AccessScope actor) {
        List<Parish> parishes = parishRepository
            .findAllByOrderByNameAsc()
            .stream()
            .filter(p ->
                actor.covers(p.getId()) || (actor.has(Permission.STRUCTURE_MANAGE) && p.getDeanery() == null)
            )
            .toList();
        return ResponseObject.success(parishes.stream().map(p -> toOverview(p, null)).toList());
    }

    @Override
    @Transactional
    public ResponseObject setParishDeanery(AccessScope actor, Integer parishId, Integer deaneryId) {
        Parish parish = parishId == null ? null : parishRepository.findById(parishId).orElse(null);
        if (parish == null) {
            return ResponseObject.failure(MessageConstants.NOT_FOUND_PARISH, null);
        }
        Integer currentDiocese = dioceseIdOf(parish);
        if (currentDiocese != null && !managesDiocese(actor, currentDiocese)) {
            return ResponseObject.failure(MessageConstants.ACCESS_OUT_OF_SCOPE, null);
        }
        Deanery deanery = null;
        if (deaneryId != null) {
            deanery = deaneryRepository.findById(deaneryId).orElse(null);
            if (deanery == null) {
                return ResponseObject.failure(MessageConstants.DEANERY_NOT_FOUND, null);
            }
            if (!managesDiocese(actor, deanery.getDiocese().getId())) {
                return ResponseObject.failure(MessageConstants.ACCESS_OUT_OF_SCOPE, null);
            }
        }
        parish.setDeanery(deanery);
        parishRepository.save(parish);
        return ResponseObject.success(toOverview(parish, null));
    }

    // ------------------------------------------------------------------ tổng quan

    @Override
    @Transactional(readOnly = true)
    public ResponseObject overview(AccessScope actor, Integer year) {
        try {
            int y = year != null ? year : LocalDate.now(ParishStatisticsCalculator.VN_ZONE).getYear();
            return ResponseObject.success(visibleParishes(actor).stream().map(p -> toOverview(p, y)).toList());
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    private ParishOverviewDTO toOverview(Parish p, Integer year) {
        Optional<PriestProfile> pastor = priestProfileRepository
            .findByParish_Id(p.getId())
            .stream()
            .filter(pp -> pp.getUser() != null && pp.getUser().getRole() == Role.PRIEST)
            .findFirst();
        ParishOverviewDTO.ParishOverviewDTOBuilder b = ParishOverviewDTO
            .builder()
            .parishId(p.getId())
            .parishName(p.getName())
            .location(p.getLocation())
            .deaneryId(p.getDeanery() != null ? p.getDeanery().getId() : null)
            .deaneryName(p.getDeanery() != null ? p.getDeanery().getName() : null)
            .dioceseId(dioceseIdOf(p))
            .dioceseName(p.getDeanery() != null ? p.getDeanery().getDiocese().getName() : null)
            .pastorName(pastor.map(pp -> pp.getFullName() != null ? pp.getFullName() : usernameOf(pp.getUser())).orElse(null))
            .pastorPriestId(pastor.map(PriestProfile::getId).orElse(null));
        if (year != null) {
            b
                .parishioners(parishionerRepository.findByParishId(p.getId()).size())
                .sacramentsInYear(
                    sacramentRepository
                        .findActiveByParishId(p.getId())
                        .stream()
                        .map(SacramentRecord::getReceivedDate)
                        .filter(d -> d != null && d.getYear() == year)
                        .count()
                )
                .massesInYear(
                    massRepository
                        .findByParish_Id(p.getId())
                        .stream()
                        .map(MassSchedule::getDatetime)
                        .filter(d -> d != null && d.getYear() == year)
                        .count()
                );
        }
        return b.build();
    }

    // ------------------------------------------------------------------ tiện ích

    private List<Parish> visibleParishes(AccessScope actor) {
        if (actor.parishIds() == null) {
            return parishRepository.findAllByOrderByNameAsc();
        }
        if (actor.parishIds().isEmpty()) {
            return List.of();
        }
        return parishRepository.findAllByOrderByNameAsc().stream().filter(p -> actor.covers(p.getId())).toList();
    }

    /** Quản trị: mọi giáo phận; Giám mục: chỉ giáo phận của mình. */
    static boolean managesDiocese(AccessScope actor, Integer dioceseId) {
        if (!actor.has(Permission.STRUCTURE_MANAGE)) {
            return false;
        }
        return actor.isSystem() || (dioceseId != null && dioceseId.equals(actor.dioceseId()));
    }

    private static Integer dioceseIdOf(Parish p) {
        return p.getDeanery() != null && p.getDeanery().getDiocese() != null ? p.getDeanery().getDiocese().getId() : null;
    }

    private static String usernameOf(User u) {
        return u != null ? u.getUsername() : null;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
