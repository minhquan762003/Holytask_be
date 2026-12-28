package com.mq76.holyTask_be.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mq76.holyTask_be.constant.MessageConstants;
import com.mq76.holyTask_be.dto.MassIntentionRequest;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.MassIntention;
import com.mq76.holyTask_be.entity.MassSchedule;
import com.mq76.holyTask_be.entity.Parish;
import com.mq76.holyTask_be.enums.IntentionType;
import com.mq76.holyTask_be.repository.MassIntentionRepository;
import com.mq76.holyTask_be.repository.MassScheduleRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MassScheduleServiceImplTest {

    @Mock
    MassScheduleRepository repository;

    @Mock
    MassIntentionRepository intentionRepository;

    @InjectMocks
    MassScheduleServiceImpl service;

    private MassSchedule mass(Integer id) {
        Parish parish = new Parish();
        parish.setId(1);
        MassSchedule m = new MassSchedule();
        m.setId(id);
        m.setTitle(" Lễ Chúa Nhật ");
        m.setDatetime(LocalDateTime.of(2026, 12, 13, 7, 0));
        m.setParish(parish);
        return m;
    }

    @Test
    void createMass_requiresTitleTimeAndParish() {
        MassSchedule m = mass(null);
        m.setDatetime(null);
        assertThat(service.createOrUpdateMass(m).getMessage()).isEqualTo(MessageConstants.MASS_REQUIRED_FIELDS);
    }

    @Test
    void createMass_rejectsSameTimeInSameParish() {
        MassSchedule m = mass(null);
        when(repository.existsByParish_IdAndDatetime(1, m.getDatetime())).thenReturn(true);

        assertThat(service.createOrUpdateMass(m).getMessage()).isEqualTo(MessageConstants.MASS_DUPLICATED);
        verify(repository, never()).save(any());
    }

    @Test
    void createMass_trimsTitleAndSaves() {
        MassSchedule m = mass(null);
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ResponseObject res = service.createOrUpdateMass(m);

        assertThat(res.isSuccess()).isTrue();
        assertThat(((MassSchedule) res.getData()).getTitle()).isEqualTo("Lễ Chúa Nhật");
    }

    @Test
    void deleteMass_removesIntentionsFirst() {
        when(repository.existsById(5)).thenReturn(true);

        assertThat(service.deleteMass(5).isSuccess()).isTrue();

        InOrder order = inOrder(intentionRepository, repository);
        order.verify(intentionRepository).deleteByMassId(5);
        order.verify(repository).deleteById(5);
    }

    @Test
    void getByParishInRange_addsIntentionCount() {
        MassSchedule m = mass(9);
        when(repository.findByParish_IdAndDatetimeBetweenOrderByDatetimeAsc(any(), any(), any())).thenReturn(List.of(m));
        when(intentionRepository.countGroupedByMass(List.of(9))).thenReturn(List.<Object[]>of(new Object[] { 9, 3L }));

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> data = (List<Map<String, Object>>) service
            .getByParishInRange(1, LocalDateTime.now(), LocalDateTime.now())
            .getData();

        assertThat(data).hasSize(1);
        assertThat(data.get(0)).containsEntry("intentionCount", 3L).containsEntry("parishId", 1);
    }

    @Test
    void saveIntention_validatesInput() {
        MassIntentionRequest r = new MassIntentionRequest();
        r.setMassId(9);
        r.setIntentionType(IntentionType.SOULS);
        r.setRequesterName("Anna");
        r.setContent("   ");
        assertThat(service.saveIntention(r, "p").getMessage()).isEqualTo(MessageConstants.INTENTION_REQUIRED_FIELDS);

        r.setContent("Cầu cho linh hồn Phêrô");
        r.setOfferingAmount(new BigDecimal("-1"));
        assertThat(service.saveIntention(r, "p").isSuccess()).isFalse();
    }

    @Test
    void saveIntention_createsPendingIntention() {
        when(repository.findById(9)).thenReturn(Optional.of(mass(9)));
        when(intentionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        MassIntentionRequest r = new MassIntentionRequest();
        r.setMassId(9);
        r.setIntentionType(IntentionType.THANKSGIVING);
        r.setRequesterName(" Gia đình ông Giuse ");
        r.setContent("Tạ ơn");

        ResponseObject res = service.saveIntention(r, "priest");

        MassIntention saved = (MassIntention) res.getData();
        assertThat(saved.getStatus()).isEqualTo(MassIntention.STATUS_PENDING);
        assertThat(saved.getRequesterName()).isEqualTo("Gia đình ông Giuse");
        assertThat(saved.getMassId()).isEqualTo(9);
        assertThat(saved.getCreatedUser()).isEqualTo("priest");
    }

    @Test
    void setIntentionStatus_onlyAcceptsKnownValues() {
        MassIntention i = new MassIntention();
        when(intentionRepository.findById(1)).thenReturn(Optional.of(i));
        when(intentionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.setIntentionStatus(1, 1);
        assertThat(i.getStatus()).isEqualTo(MassIntention.STATUS_ANNOUNCED);
        service.setIntentionStatus(1, 42);
        assertThat(i.getStatus()).isEqualTo(MassIntention.STATUS_PENDING);
    }
}
