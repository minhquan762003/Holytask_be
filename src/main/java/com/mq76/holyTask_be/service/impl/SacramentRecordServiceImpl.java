package com.mq76.holyTask_be.service.impl;

import com.mq76.holyTask_be.constant.MessageConstants;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.dto.SacramentRecordDTO;
import com.mq76.holyTask_be.dto.SacramentRecordRequest;
import com.mq76.holyTask_be.entity.ParishionerProfile;
import com.mq76.holyTask_be.entity.SacramentRecord;
import com.mq76.holyTask_be.enums.SacramentType;
import com.mq76.holyTask_be.repository.ParishionerProfileRepository;
import com.mq76.holyTask_be.repository.SacramentRecordRepository;
import com.mq76.holyTask_be.service.SacramentRecordService;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SacramentRecordServiceImpl implements SacramentRecordService {

    /** Các bí tích chỉ lãnh nhận một lần trong đời. */
    static final Set<SacramentType> ONCE_ONLY = EnumSet.of(
        SacramentType.BAPTISM,
        SacramentType.FIRST_COMMUNION,
        SacramentType.CONFIRMATION,
        SacramentType.HOLY_ORDERS
    );

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final SacramentRecordRepository repository;
    private final ParishionerProfileRepository parishionerRepository;

    @Override
    @Transactional(readOnly = true)
    public ResponseObject getByParish(Integer parishId, Integer type, String keyword) {
        try {
            String kw = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
            List<SacramentRecordDTO> result = repository
                .findActiveByParishId(parishId)
                .stream()
                .filter(r -> type == null || (r.getType() != null && r.getType().getCode() == type))
                .filter(r -> kw.isEmpty() || matches(r, kw))
                .map(SacramentRecordDTO::from)
                .toList();
            return ResponseObject.success(result);
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseObject getByParishioner(Integer parishionerId) {
        try {
            return ResponseObject.success(
                repository.findActiveByParishionerId(parishionerId).stream().map(SacramentRecordDTO::from).toList()
            );
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseObject getById(Long id) {
        return repository
            .findById(id)
            .filter(r -> Integer.valueOf(1).equals(r.getStatus()))
            .map(r -> ResponseObject.success(SacramentRecordDTO.from(r)))
            .orElseGet(() -> ResponseObject.failure(MessageConstants.SACRAMENT_NOT_FOUND, null));
    }

    @Override
    @Transactional
    public ResponseObject save(SacramentRecordRequest req, String username) {
        if (req == null || req.getParishionerId() == null || req.getType() == null) {
            return ResponseObject.failure(MessageConstants.SACRAMENT_REQUIRED_FIELDS, null);
        }
        SacramentType type;
        try {
            type = SacramentType.fromCode(req.getType());
        } catch (IllegalArgumentException e) {
            return ResponseObject.failure(MessageConstants.SACRAMENT_REQUIRED_FIELDS, null);
        }

        Optional<ParishionerProfile> parishioner = parishionerRepository.findById(req.getParishionerId());
        if (parishioner.isEmpty()) {
            return ResponseObject.failure(MessageConstants.PARISHIONER_NOT_FOUND, null);
        }
        if (!isValidReceivedDate(req.getReceivedDate(), parishioner.get(), LocalDate.now(VN_ZONE))) {
            return ResponseObject.failure(MessageConstants.SACRAMENT_DATE_INVALID, null);
        }
        if (
            ONCE_ONLY.contains(type) && repository.countActiveDuplicates(req.getParishionerId(), type, req.getId()) > 0
        ) {
            return ResponseObject.failure(MessageConstants.SACRAMENT_DUPLICATED, null);
        }

        SacramentRecord record;
        if (req.getId() != null) {
            Optional<SacramentRecord> found = repository.findById(req.getId());
            if (found.isEmpty()) {
                return ResponseObject.failure(MessageConstants.SACRAMENT_NOT_FOUND, null);
            }
            record = found.get();
            record.setUpdatedBy(username);
        } else {
            record = new SacramentRecord();
            record.setStatus(1);
            record.setCreatedBy(username);
            record.setUpdatedBy(username);
        }
        record.setParishioner(parishioner.get());
        record.setType(type);
        record.setReceivedDate(req.getReceivedDate());
        record.setReceivedPlace(trim(req.getReceivedPlace()));
        record.setMinisterName(trim(req.getMinisterName()));
        record.setCertificateNumber(trim(req.getCertificateNumber()));
        record.setBookNumber(trim(req.getBookNumber()));
        record.setPageNumber(trim(req.getPageNumber()));
        record.setSponsorName(trim(req.getSponsorName()));
        record.setSpouseName(type == SacramentType.MARRIAGE ? trim(req.getSpouseName()) : null);
        record.setNotes(trim(req.getNotes()));

        return ResponseObject.success(SacramentRecordDTO.from(repository.save(record)));
    }

    @Override
    @Transactional
    public ResponseObject delete(Long id, String username) {
        Optional<SacramentRecord> found = repository.findById(id);
        if (found.isEmpty()) {
            return ResponseObject.failure(MessageConstants.SACRAMENT_NOT_FOUND, null);
        }
        SacramentRecord record = found.get();
        record.setStatus(0);
        record.setUpdatedBy(username);
        repository.save(record);
        return ResponseObject.success(null);
    }

    /** Ngày lãnh nhận không được ở tương lai và không trước ngày sinh. Bỏ trống là hợp lệ. */
    static boolean isValidReceivedDate(LocalDate received, ParishionerProfile p, LocalDate today) {
        if (received == null) {
            return true;
        }
        if (received.isAfter(today)) {
            return false;
        }
        if (p.getDateOfBirth() != null) {
            LocalDate birth = Instant.ofEpochMilli(p.getDateOfBirth().getTime()).atZone(VN_ZONE).toLocalDate();
            return !received.isBefore(birth);
        }
        return true;
    }

    private static boolean matches(SacramentRecord r, String kw) {
        return (
            contains(r.getParishioner() != null ? r.getParishioner().getFullName() : null, kw) ||
            contains(r.getCertificateNumber(), kw) ||
            contains(r.getMinisterName(), kw) ||
            contains(r.getSponsorName(), kw)
        );
    }

    private static boolean contains(String value, String kw) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(kw);
    }

    private static String trim(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
