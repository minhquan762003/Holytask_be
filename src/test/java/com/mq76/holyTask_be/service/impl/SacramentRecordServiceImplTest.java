package com.mq76.holyTask_be.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mq76.holyTask_be.constant.MessageConstants;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.dto.SacramentRecordDTO;
import com.mq76.holyTask_be.dto.SacramentRecordRequest;
import com.mq76.holyTask_be.entity.ParishionerProfile;
import com.mq76.holyTask_be.entity.SacramentRecord;
import com.mq76.holyTask_be.enums.SacramentType;
import com.mq76.holyTask_be.repository.ParishionerProfileRepository;
import com.mq76.holyTask_be.repository.SacramentRecordRepository;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SacramentRecordServiceImplTest {

    @Mock
    SacramentRecordRepository repository;

    @Mock
    ParishionerProfileRepository parishionerRepository;

    @InjectMocks
    SacramentRecordServiceImpl service;

    ParishionerProfile parishioner;

    @BeforeEach
    void setUp() {
        parishioner = new ParishionerProfile();
        parishioner.setId(7);
        parishioner.setFullName("Giuse Nguyễn Văn An");
        parishioner.setDateOfBirth(Date.valueOf(LocalDate.of(2000, 5, 10)));
    }

    private SacramentRecordRequest request(SacramentType type, LocalDate date) {
        SacramentRecordRequest r = new SacramentRecordRequest();
        r.setParishionerId(7);
        r.setType(type.getCode());
        r.setReceivedDate(date);
        r.setMinisterName("  Lm. Phêrô  ");
        r.setSpouseName("Maria");
        return r;
    }

    @Test
    void save_rejectsMissingParishionerOrType() {
        SacramentRecordRequest r = new SacramentRecordRequest();
        ResponseObject res = service.save(r, "priest");
        assertThat(res.isSuccess()).isFalse();
        assertThat(res.getMessage()).isEqualTo(MessageConstants.SACRAMENT_REQUIRED_FIELDS);
    }

    @Test
    void save_rejectsUnknownTypeCode() {
        SacramentRecordRequest r = request(SacramentType.BAPTISM, null);
        r.setType(99);
        assertThat(service.save(r, "priest").isSuccess()).isFalse();
    }

    @Test
    void save_rejectsSecondBaptism() {
        when(parishionerRepository.findById(7)).thenReturn(Optional.of(parishioner));
        when(repository.countActiveDuplicates(eq(7), eq(SacramentType.BAPTISM), isNull())).thenReturn(1L);

        ResponseObject res = service.save(request(SacramentType.BAPTISM, LocalDate.of(2000, 6, 1)), "priest");

        assertThat(res.getMessage()).isEqualTo(MessageConstants.SACRAMENT_DUPLICATED);
        verify(repository, never()).save(any());
    }

    @Test
    void save_allowsRepeatedAnointingWithoutDuplicateCheck() {
        when(parishionerRepository.findById(7)).thenReturn(Optional.of(parishioner));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ResponseObject res = service.save(request(SacramentType.ANOINTING_OF_THE_SICK, LocalDate.of(2020, 1, 1)), "priest");

        assertThat(res.isSuccess()).isTrue();
        verify(repository, never()).countActiveDuplicates(any(), any(), any());
    }

    @Test
    void save_rejectsFutureDateAndDateBeforeBirth() {
        when(parishionerRepository.findById(7)).thenReturn(Optional.of(parishioner));

        assertThat(service.save(request(SacramentType.BAPTISM, LocalDate.now().plusDays(2)), "p").getMessage()).isEqualTo(
            MessageConstants.SACRAMENT_DATE_INVALID
        );
        assertThat(service.save(request(SacramentType.BAPTISM, LocalDate.of(1999, 1, 1)), "p").getMessage()).isEqualTo(
            MessageConstants.SACRAMENT_DATE_INVALID
        );
    }

    @Test
    void save_trimsFieldsAndKeepsSpouseOnlyForMarriage() {
        when(parishionerRepository.findById(7)).thenReturn(Optional.of(parishioner));
        when(repository.countActiveDuplicates(any(), any(), any())).thenReturn(0L);
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ResponseObject res = service.save(request(SacramentType.CONFIRMATION, LocalDate.of(2014, 5, 1)), "priest");

        SacramentRecordDTO dto = (SacramentRecordDTO) res.getData();
        assertThat(res.isSuccess()).isTrue();
        assertThat(dto.getMinisterName()).isEqualTo("Lm. Phêrô");
        assertThat(dto.getSpouseName()).isNull();
        assertThat(dto.getTypeName()).isEqualTo("Bí tích Thêm sức");
        assertThat(dto.getParishionerName()).isEqualTo("Giuse Nguyễn Văn An");
    }

    @Test
    void delete_isSoftDelete() {
        SacramentRecord record = new SacramentRecord();
        record.setId(3L);
        record.setStatus(1);
        when(repository.findById(3L)).thenReturn(Optional.of(record));

        assertThat(service.delete(3L, "priest").isSuccess()).isTrue();
        assertThat(record.getStatus()).isZero();
        verify(repository).save(record);
    }

    @Test
    void getByParish_filtersByTypeAndKeyword() {
        SacramentRecord baptism = new SacramentRecord();
        baptism.setParishioner(parishioner);
        baptism.setType(SacramentType.BAPTISM);
        SacramentRecord marriage = new SacramentRecord();
        marriage.setParishioner(parishioner);
        marriage.setType(SacramentType.MARRIAGE);
        marriage.setCertificateNumber("HP-2024-01");
        when(repository.findActiveByParishId(1)).thenReturn(List.of(baptism, marriage));

        @SuppressWarnings("unchecked")
        List<SacramentRecordDTO> byType = (List<SacramentRecordDTO>) service.getByParish(1, 4, null).getData();
        @SuppressWarnings("unchecked")
        List<SacramentRecordDTO> byKeyword = (List<SacramentRecordDTO>) service.getByParish(1, null, "hp-2024").getData();

        assertThat(byType).hasSize(1).first().extracting(SacramentRecordDTO::getType).isEqualTo(4);
        assertThat(byKeyword).hasSize(1);
    }
}
