package com.mq76.holyTask_be.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mq76.holyTask_be.constant.MessageConstants;
import com.mq76.holyTask_be.dto.AssignmentRequest;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.dto.UserAssignmentDTO;
import com.mq76.holyTask_be.entity.Deanery;
import com.mq76.holyTask_be.entity.Diocese;
import com.mq76.holyTask_be.entity.Parish;
import com.mq76.holyTask_be.entity.PriestProfile;
import com.mq76.holyTask_be.entity.User;
import com.mq76.holyTask_be.enums.Role;
import com.mq76.holyTask_be.repository.DeaneryRepository;
import com.mq76.holyTask_be.repository.DioceseRepository;
import com.mq76.holyTask_be.repository.ParishRepository;
import com.mq76.holyTask_be.repository.PriestProfileRepository;
import com.mq76.holyTask_be.repository.UserRepository;
import com.mq76.holyTask_be.security.AccessScope;
import com.mq76.holyTask_be.security.RolePolicy;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AssignmentServiceImplTest {

    @Mock UserRepository userRepository;
    @Mock PriestProfileRepository priestProfileRepository;
    @Mock ParishRepository parishRepository;
    @Mock DeaneryRepository deaneryRepository;
    @Mock DioceseRepository dioceseRepository;

    @InjectMocks
    AssignmentServiceImpl service;

    Diocese diocese5;
    Parish parish7;
    Parish parish9;

    /** Giám mục giáo phận 5, phạm vi giáo xứ 7 và 8. */
    AccessScope bishop = scope(1, Role.BISHOP, Set.of(7, 8), 5);

    static AccessScope scope(int userId, Role role, Set<Integer> parishIds, Integer dioceseId) {
        return new AccessScope(userId, "u" + userId, role, RolePolicy.level(role), RolePolicy.permissions(role), parishIds, dioceseId, null, null, null);
    }

    @BeforeEach
    void setUp() {
        diocese5 = new Diocese(5, "GP Xuân Lộc", null, null, null);
        parish7 = new Parish();
        parish7.setId(7);
        parish9 = new Parish();
        parish9.setId(9);
        when(dioceseRepository.findById(5)).thenReturn(Optional.of(diocese5));
        when(parishRepository.findById(7)).thenReturn(Optional.of(parish7));
        when(parishRepository.findById(9)).thenReturn(Optional.of(parish9));
        when(userRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(priestProfileRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(priestProfileRepository.findByParish_Id(any())).thenReturn(List.of());
    }

    private User user(int id, Role role) {
        User u = new User();
        u.setId(id);
        u.setUsername("u" + id);
        u.setRole(role);
        u.setIsActive(true);
        when(userRepository.findById(id)).thenReturn(Optional.of(u));
        when(priestProfileRepository.findByUser_Id(id)).thenReturn(Optional.empty());
        return u;
    }

    @Test
    void bishop_appointsNewUserAsPastor() {
        User target = user(20, Role.PRIEST);

        ResponseObject res = service.assign(bishop, 20, new AssignmentRequest(Role.PRIEST, null, null, 7, true));

        assertThat(res.isSuccess()).isTrue();
        ArgumentCaptor<PriestProfile> saved = ArgumentCaptor.forClass(PriestProfile.class);
        verify(priestProfileRepository).save(saved.capture());
        assertThat(saved.getValue().getParish().getId()).isEqualTo(7);
        assertThat(saved.getValue().getUser()).isSameAs(target);
        assertThat(((UserAssignmentDTO) res.getData()).getParishId()).isEqualTo(7);
    }

    @Test
    void bishop_cannotAssignParishOutsideDiocese() {
        user(20, Role.PRIEST);
        ResponseObject res = service.assign(bishop, 20, new AssignmentRequest(Role.ASSISTANT, null, null, 9, null));
        assertThat(res.getMessage()).isEqualTo(MessageConstants.ACCESS_OUT_OF_SCOPE);
        verify(userRepository, never()).save(any());
    }

    @Test
    void bishop_cannotCreateBishopOrAdmin() {
        user(20, Role.PRIEST);
        assertThat(service.assign(bishop, 20, new AssignmentRequest(Role.BISHOP, 5, null, null, null)).getMessage())
            .isEqualTo(MessageConstants.ACCESS_ROLE_TOO_HIGH);
        assertThat(service.assign(bishop, 20, new AssignmentRequest(Role.ADMIN, null, null, null, null)).getMessage())
            .isEqualTo(MessageConstants.ACCESS_ROLE_TOO_HIGH);
    }

    @Test
    void cannotChangeSelf() {
        user(1, Role.BISHOP);
        assertThat(service.assign(bishop, 1, new AssignmentRequest(Role.PRIEST, null, null, 7, null)).getMessage())
            .isEqualTo(MessageConstants.ACCESS_SELF_CHANGE);
    }

    @Test
    void vicarGeneral_cannotTouchBishop() {
        user(30, Role.BISHOP);
        AccessScope vicar = scope(2, Role.VICAR_GENERAL, Set.of(7, 8), 5);
        assertThat(service.assign(vicar, 30, new AssignmentRequest(Role.PRIEST, null, null, 7, null)).getMessage())
            .isEqualTo(MessageConstants.ACCESS_TARGET_SUPERIOR);
    }

    @Test
    void priest_cannotAssignAnyone() {
        user(20, Role.SECRETARY);
        AccessScope priest = scope(3, Role.PRIEST, Set.of(7), null);
        assertThat(service.assign(priest, 20, new AssignmentRequest(Role.SECRETARY, null, null, 7, null)).getMessage())
            .isEqualTo(MessageConstants.ACCESS_TARGET_SUPERIOR);
    }

    @Test
    void onlyOnePastorPerParish() {
        user(20, Role.ASSISTANT);
        User pastor = new User();
        pastor.setId(21);
        pastor.setRole(Role.PRIEST);
        pastor.setIsActive(true);
        PriestProfile pastorProfile = new PriestProfile();
        pastorProfile.setUser(pastor);
        pastorProfile.setParish(parish7);
        when(priestProfileRepository.findByParish_Id(7)).thenReturn(List.of(pastorProfile));

        assertThat(service.assign(bishop, 20, new AssignmentRequest(Role.PRIEST, null, null, 7, null)).getMessage())
            .isEqualTo(MessageConstants.ACCESS_PARISH_HAS_PASTOR);
        // phó xứ thì vẫn được
        assertThat(service.assign(bishop, 20, new AssignmentRequest(Role.ASSISTANT, null, null, 7, null)).isSuccess()).isTrue();
    }

    @Test
    void dean_getsDioceseFromDeanery() {
        User target = user(20, Role.PRIEST);
        Deanery deanery = new Deanery(3, "Hạt Hố Nai", diocese5, null, null);
        when(deaneryRepository.findById(3)).thenReturn(Optional.of(deanery));

        ResponseObject res = service.assign(bishop, 20, new AssignmentRequest(Role.DEAN, null, 3, null, null));

        assertThat(res.isSuccess()).isTrue();
        assertThat(target.getRole()).isEqualTo(Role.DEAN);
        assertThat(target.getDeanery()).isSameAs(deanery);
        assertThat(target.getDiocese()).isSameAs(diocese5);
    }

    @Test
    void scopeRequiredForRoleLevel() {
        user(20, Role.PRIEST);
        assertThat(service.assign(bishop, 20, new AssignmentRequest(Role.DEAN, null, null, null, null)).getMessage())
            .isEqualTo(MessageConstants.ACCESS_SCOPE_REQUIRED);
        assertThat(service.assign(bishop, 20, new AssignmentRequest(Role.PRIEST, null, null, null, null)).getMessage())
            .isEqualTo(MessageConstants.ACCESS_SCOPE_REQUIRED);
    }

    @Test
    void bishop_cannotManageUserOfAnotherDiocese() {
        User target = user(20, Role.PRIEST);
        PriestProfile pp = new PriestProfile();
        pp.setUser(target);
        pp.setParish(parish9);
        when(priestProfileRepository.findByUser_Id(20)).thenReturn(Optional.of(pp));

        assertThat(service.assign(bishop, 20, new AssignmentRequest(Role.ASSISTANT, null, null, 7, null)).getMessage())
            .isEqualTo(MessageConstants.ACCESS_OUT_OF_SCOPE);
    }

    @Test
    void listUsers_bishopSeesOwnDioceseAndUnassigned() {
        User inside = user(20, Role.PRIEST);
        User outside = user(21, Role.PRIEST);
        User fresh = user(22, Role.PRIEST);
        User admin = user(23, Role.ADMIN);
        PriestProfile p1 = new PriestProfile();
        p1.setUser(inside);
        p1.setParish(parish7);
        PriestProfile p2 = new PriestProfile();
        p2.setUser(outside);
        p2.setParish(parish9);
        when(userRepository.findAll()).thenReturn(List.of(inside, outside, fresh, admin));
        when(priestProfileRepository.findAll()).thenReturn(List.of(p1, p2));

        @SuppressWarnings("unchecked")
        List<UserAssignmentDTO> list = (List<UserAssignmentDTO>) service.listUsers(bishop).getData();
        assertThat(list).extracting(UserAssignmentDTO::getUserId).containsExactlyInAnyOrder(20, 22);
        assertThat(list).allMatch(UserAssignmentDTO::isEditable);
    }
}
