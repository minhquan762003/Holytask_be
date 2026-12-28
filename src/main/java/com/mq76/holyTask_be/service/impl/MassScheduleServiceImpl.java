package com.mq76.holyTask_be.service.impl;

import com.mq76.holyTask_be.constant.MessageConstants;
import com.mq76.holyTask_be.dto.MassIntentionRequest;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.MassIntention;
import com.mq76.holyTask_be.entity.MassSchedule;
import com.mq76.holyTask_be.repository.MassIntentionRepository;
import com.mq76.holyTask_be.repository.MassScheduleRepository;
import com.mq76.holyTask_be.service.MassScheduleService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MassScheduleServiceImpl implements MassScheduleService {

    private final MassScheduleRepository repository;
    private final MassIntentionRepository intentionRepository;

    @Override
    @Transactional
    public ResponseObject createOrUpdateMass(MassSchedule mass) {
        if (
            mass == null ||
            mass.getTitle() == null ||
            mass.getTitle().isBlank() ||
            mass.getDatetime() == null ||
            mass.getParish() == null ||
            mass.getParish().getId() == null
        ) {
            return ResponseObject.failure(MessageConstants.MASS_REQUIRED_FIELDS, null);
        }
        Integer parishId = mass.getParish().getId();
        boolean duplicated = mass.getId() == null
            ? repository.existsByParish_IdAndDatetime(parishId, mass.getDatetime())
            : repository.existsByParish_IdAndDatetimeAndIdNot(parishId, mass.getDatetime(), mass.getId());
        if (duplicated) {
            return ResponseObject.failure(MessageConstants.MASS_DUPLICATED, null);
        }
        if (mass.getId() != null && !repository.existsById(mass.getId())) {
            return ResponseObject.failure(MessageConstants.MASS_NOT_FOUND, null);
        }
        try {
            mass.setTitle(mass.getTitle().trim());
            return ResponseObject.success(repository.save(mass));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject getByPriestId(Integer priestId) {
        try {
            return ResponseObject.success(repository.findByPriest_Id(priestId));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject findByDatetimeBetween(LocalDateTime from, LocalDateTime to) {
        try {
            return ResponseObject.success(repository.findByDatetimeBetween(from, to));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseObject getByParishInRange(Integer parishId, LocalDateTime from, LocalDateTime to) {
        try {
            List<MassSchedule> masses = repository.findByParish_IdAndDatetimeBetweenOrderByDatetimeAsc(parishId, from, to);
            Map<Integer, Long> counts = new HashMap<>();
            if (!masses.isEmpty()) {
                for (Object[] row : intentionRepository.countGroupedByMass(
                    masses.stream().map(MassSchedule::getId).toList()
                )) {
                    counts.put((Integer) row[0], ((Number) row[1]).longValue());
                }
            }
            List<Map<String, Object>> result = masses
                .stream()
                .map(m -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", m.getId());
                    item.put("title", m.getTitle());
                    item.put("datetime", m.getDatetime());
                    item.put("location", m.getLocation());
                    item.put("description", m.getDescription());
                    item.put("parishId", m.getParish() != null ? m.getParish().getId() : null);
                    item.put("priestId", m.getPriest() != null ? m.getPriest().getId() : null);
                    item.put("priestName", m.getPriest() != null ? m.getPriest().getFullName() : null);
                    item.put("intentionCount", counts.getOrDefault(m.getId(), 0L));
                    return item;
                })
                .toList();
            return ResponseObject.success(result);
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    @Transactional
    public ResponseObject deleteMass(Integer massId) {
        if (!repository.existsById(massId)) {
            return ResponseObject.failure(MessageConstants.MASS_NOT_FOUND, null);
        }
        intentionRepository.deleteByMassId(massId);
        repository.deleteById(massId);
        return ResponseObject.success(null);
    }

    @Override
    public ResponseObject getIntentions(Integer massId) {
        try {
            return ResponseObject.success(intentionRepository.findByMass_IdOrderByIntentionTypeAscIdAsc(massId));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    @Transactional
    public ResponseObject saveIntention(MassIntentionRequest req, String username) {
        if (
            req == null ||
            req.getMassId() == null ||
            req.getIntentionType() == null ||
            isBlank(req.getRequesterName()) ||
            isBlank(req.getContent())
        ) {
            return ResponseObject.failure(MessageConstants.INTENTION_REQUIRED_FIELDS, null);
        }
        if (req.getOfferingAmount() != null && req.getOfferingAmount().compareTo(BigDecimal.ZERO) < 0) {
            return ResponseObject.failure(MessageConstants.INTENTION_REQUIRED_FIELDS, null);
        }
        Optional<MassSchedule> mass = repository.findById(req.getMassId());
        if (mass.isEmpty()) {
            return ResponseObject.failure(MessageConstants.MASS_NOT_FOUND, null);
        }
        MassIntention intention;
        if (req.getId() != null) {
            Optional<MassIntention> found = intentionRepository.findById(req.getId());
            if (found.isEmpty()) {
                return ResponseObject.failure(MessageConstants.INTENTION_NOT_FOUND, null);
            }
            intention = found.get();
        } else {
            intention = new MassIntention();
            intention.setStatus(MassIntention.STATUS_PENDING);
            intention.setCreatedUser(username);
        }
        intention.setMass(mass.get());
        intention.setRequesterName(req.getRequesterName().trim());
        intention.setRequesterPhone(isBlank(req.getRequesterPhone()) ? null : req.getRequesterPhone().trim());
        intention.setIntentionType(req.getIntentionType());
        intention.setContent(req.getContent().trim());
        intention.setOfferingAmount(req.getOfferingAmount());
        return ResponseObject.success(intentionRepository.save(intention));
    }

    @Override
    @Transactional
    public ResponseObject deleteIntention(Integer intentionId) {
        if (!intentionRepository.existsById(intentionId)) {
            return ResponseObject.failure(MessageConstants.INTENTION_NOT_FOUND, null);
        }
        intentionRepository.deleteById(intentionId);
        return ResponseObject.success(null);
    }

    @Override
    @Transactional
    public ResponseObject setIntentionStatus(Integer intentionId, Integer status) {
        Optional<MassIntention> found = intentionRepository.findById(intentionId);
        if (found.isEmpty()) {
            return ResponseObject.failure(MessageConstants.INTENTION_NOT_FOUND, null);
        }
        MassIntention intention = found.get();
        intention.setStatus(
            Integer.valueOf(MassIntention.STATUS_ANNOUNCED).equals(status)
                ? MassIntention.STATUS_ANNOUNCED
                : MassIntention.STATUS_PENDING
        );
        return ResponseObject.success(intentionRepository.save(intention));
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
