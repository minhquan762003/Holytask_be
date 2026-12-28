package com.mq76.holyTask_be.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mq76.holyTask_be.constant.MessageConstants;
import com.mq76.holyTask_be.entity.Deanery;
import com.mq76.holyTask_be.entity.Diocese;
import com.mq76.holyTask_be.entity.Parish;
import com.mq76.holyTask_be.enums.Role;
import com.mq76.holyTask_be.repository.*;
import com.mq76.holyTask_be.security.AccessScope;
import com.mq76.holyTask_be.security.RolePolicy;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class StructureServiceImplTest {

    @Mock DioceseRepository dioceseRepository;
    @Mock DeaneryRepository deaneryRepository;
    @Mock ParishRepository parishRepository;
    @Mock PriestProfileRepository priestProfileRepository;
    @Mock UserRepository userRepository;
    @Mock ParishionerProfileRepository parishionerRepository;
    @Mock SacramentRecordRepository sacramentRepository;
    @Mock MassScheduleRepository massRepository;

    @InjectMocks
    StructureServiceImpl service;

    Diocese d5 = new Diocese(5, "GP 5", null, null, null);
    Diocese d6 = new Diocese(6, "GP 6", null, null, null);
    AccessScope bishop5 = new AccessScope(1, "gm", Role.BISHOP, RolePolicy.level(Role.BISHOP), RolePolicy.permissions(Role.BISHOP), Set.of(), 5, null, null, null);

    @BeforeEach
    void setUp() {
        when(dioceseRepository.findById(5)).thenReturn(Optional.of(d5));
        when(dioceseRepository.findById(6)).thenReturn(Optional.of(d6));
        when(deaneryRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(parishRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(priestProfileRepository.findByParish_Id(any())).thenReturn(List.of());
    }

    @Test
    void bishop_createsDeaneryOnlyInOwnDiocese() {
        Deanery mine = new Deanery(null, " Hạt Tân Mai ", d5, null, null);
        var res = service.saveDeanery(bishop5, mine);
        assertThat(res.isSuccess()).isTrue();
        assertThat(((Deanery) res.getData()).getName()).isEqualTo("Hạt Tân Mai");

        Deanery other = new Deanery(null, "Hạt khác", d6, null, null);
        assertThat(service.saveDeanery(bishop5, other).getMessage()).isEqualTo(MessageConstants.ACCESS_OUT_OF_SCOPE);
    }

    @Test
    void dean_cannotManageStructure() {
        AccessScope dean = new AccessScope(2, "qh", Role.DEAN, RolePolicy.level(Role.DEAN), RolePolicy.permissions(Role.DEAN), Set.of(), 5, 3, null, null);
        assertThat(service.saveDeanery(dean, new Deanery(null, "X", d5, null, null)).getMessage())
            .isEqualTo(MessageConstants.ACCESS_OUT_OF_SCOPE);
    }

    @Test
    void deleteDeanery_blockedWhenHasParishes() {
        Deanery dn = new Deanery(3, "Hạt", d5, null, null);
        when(deaneryRepository.findById(3)).thenReturn(Optional.of(dn));
        when(parishRepository.countByDeanery_Id(3)).thenReturn(2L);
        assertThat(service.deleteDeanery(bishop5, 3).getMessage()).isEqualTo(MessageConstants.DEANERY_IN_USE);
        verify(deaneryRepository, never()).delete(any());
    }

    @Test
    void setParishDeanery_cannotTakeParishFromAnotherDiocese() {
        Deanery foreign = new Deanery(4, "Hạt GP6", d6, null, null);
        Deanery mine = new Deanery(3, "Hạt GP5", d5, null, null);
        Parish p = new Parish();
        p.setId(7);
        p.setDeanery(foreign);
        when(parishRepository.findById(7)).thenReturn(Optional.of(p));
        when(deaneryRepository.findById(3)).thenReturn(Optional.of(mine));

        assertThat(service.setParishDeanery(bishop5, 7, 3).getMessage()).isEqualTo(MessageConstants.ACCESS_OUT_OF_SCOPE);

        p.setDeanery(null);
        assertThat(service.setParishDeanery(bishop5, 7, 3).isSuccess()).isTrue();
        assertThat(p.getDeanery()).isSameAs(mine);
    }

    @Test
    void saveDiocese_requiresName() {
        assertThat(service.saveDiocese(new Diocese(null, "  ", null, null, null)).getMessage())
            .isEqualTo(MessageConstants.NAME_REQUIRED);
    }
}
