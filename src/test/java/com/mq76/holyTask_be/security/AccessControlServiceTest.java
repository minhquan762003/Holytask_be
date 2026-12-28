package com.mq76.holyTask_be.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.mq76.holyTask_be.entity.Diocese;
import com.mq76.holyTask_be.entity.Parish;
import com.mq76.holyTask_be.entity.ParishionerProfile;
import com.mq76.holyTask_be.entity.PriestProfile;
import com.mq76.holyTask_be.entity.SacramentRecord;
import com.mq76.holyTask_be.entity.SubParish;
import com.mq76.holyTask_be.entity.Task;
import com.mq76.holyTask_be.entity.User;
import com.mq76.holyTask_be.enums.Role;
import com.mq76.holyTask_be.enums.ScopeLevel;
import com.mq76.holyTask_be.repository.*;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AccessControlServiceTest {

    @Mock UserRepository userRepository;
    @Mock PriestProfileRepository priestProfileRepository;
    @Mock ParishRepository parishRepository;
    @Mock SubParishRepository subParishRepository;
    @Mock ParishionerProfileRepository parishionerRepository;
    @Mock SacramentRecordRepository sacramentRepository;
    @Mock MassScheduleRepository massRepository;
    @Mock MassIntentionRepository intentionRepository;
    @Mock TaskRepository taskRepository;
    @Mock VisitScheduleRepository visitRepository;
    @Mock DocumentsRepository documentsRepository;

    @InjectMocks
    AccessControlService access;

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    private static Parish parish(int id) {
        Parish p = new Parish();
        p.setId(id);
        p.setName("GX " + id);
        return p;
    }

    private User login(int id, Role role, boolean active) {
        User u = new User();
        u.setId(id);
        u.setUsername("u" + id);
        u.setRole(role);
        u.setIsActive(active);
        when(userRepository.findById(id)).thenReturn(Optional.of(u));
        UserPrincipal principal = new UserPrincipal(id, u.getUsername(), null, List.of(), active);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(principal, null, List.of()));
        return u;
    }

    private void profile(int userId, int priestId, Integer parishId) {
        PriestProfile pp = new PriestProfile();
        pp.setId(priestId);
        pp.setParish(parishId != null ? parish(parishId) : null);
        when(priestProfileRepository.findByUser_Id(userId)).thenReturn(Optional.of(pp));
    }

    private void sacramentInParish(long recordId, int parishId) {
        SubParish sp = new SubParish();
        sp.setParish(parish(parishId));
        ParishionerProfile pp = new ParishionerProfile();
        pp.setSubParish(sp);
        SacramentRecord r = new SacramentRecord();
        r.setId(recordId);
        r.setParishioner(pp);
        when(sacramentRepository.findById(recordId)).thenReturn(Optional.of(r));
    }

    @Test
    void priest_scopedToOwnParish() {
        login(1, Role.PRIEST, true);
        profile(1, 10, 7);
        sacramentInParish(100L, 7);
        sacramentInParish(200L, 8);

        AccessScope scope = access.current();
        assertThat(scope.level()).isEqualTo(ScopeLevel.PARISH);
        assertThat(scope.parishIds()).containsExactly(7);
        assertThat(access.canOnSacrament("SACRAMENT_DELETE", 100L)).isTrue();
        assertThat(access.canOnSacrament("SACRAMENT_VIEW", 200L)).isFalse();
        assertThat(access.isSelfPriest(10)).isTrue();
        assertThat(access.isSelfPriest(11)).isFalse();
    }

    @Test
    void secretary_cannotDeleteSacrament() {
        login(2, Role.SECRETARY, true);
        profile(2, 20, 7);
        sacramentInParish(100L, 7);
        assertThat(access.canOnSacrament("SACRAMENT_EDIT", 100L)).isTrue();
        assertThat(access.canOnSacrament("SACRAMENT_DELETE", 100L)).isFalse();
    }

    @Test
    void bishop_seesWholeDioceseReadOnly() {
        User bishop = login(3, Role.BISHOP, true);
        Diocese d = new Diocese();
        d.setId(5);
        bishop.setDiocese(d);
        when(priestProfileRepository.findByUser_Id(3)).thenReturn(Optional.empty());
        when(parishRepository.findByDeanery_Diocese_IdOrderByNameAsc(5)).thenReturn(List.of(parish(7), parish(8)));
        sacramentInParish(100L, 8);
        sacramentInParish(300L, 9);

        assertThat(access.current().parishIds()).containsExactlyInAnyOrder(7, 8);
        assertThat(access.canOnSacrament("SACRAMENT_VIEW", 100L)).isTrue();
        assertThat(access.canOnSacrament("SACRAMENT_EDIT", 100L)).isFalse();
        assertThat(access.canOnSacrament("SACRAMENT_VIEW", 300L)).isFalse();
    }

    @Test
    void bishopWithoutDiocese_seesNothing() {
        login(3, Role.BISHOP, true);
        when(priestProfileRepository.findByUser_Id(3)).thenReturn(Optional.empty());
        assertThat(access.current().parishIds()).isEmpty();
        assertThat(access.can("PARISH_VIEW", 7)).isFalse();
    }

    @Test
    void inactiveUser_hasNoAccess() {
        login(4, Role.PRIEST, false);
        profile(4, 40, 7);
        assertThat(access.current().permissions()).isEmpty();
        assertThat(access.can("PARISH_VIEW", 7)).isFalse();
    }

    @Test
    void admin_coversEverything() {
        login(9, Role.ADMIN, true);
        when(priestProfileRepository.findByUser_Id(9)).thenReturn(Optional.empty());
        assertThat(access.can("SACRAMENT_DELETE", 12345)).isTrue();
        assertThat(access.isSelfUser(77)).isTrue();
    }

    @Test
    void tasks_onlyOwner() {
        login(1, Role.PRIEST, true);
        profile(1, 10, 7);
        User other = new User();
        other.setId(2);
        Task t = new Task();
        t.setId(50);
        t.setUser(other);
        when(taskRepository.findById(50)).thenReturn(Optional.of(t));

        assertThat(access.ownsTask(50)).isFalse();
        Task mine = new Task();
        User me = new User();
        me.setId(1);
        mine.setUser(me);
        assertThat(access.ownsTaskBody(mine)).isTrue();
        mine.setUser(other);
        assertThat(access.ownsTaskBody(mine)).isFalse();
    }

    @Test
    void scoped_filtersListByParish() {
        login(1, Role.PRIEST, true);
        profile(1, 10, 7);
        var res = access.scoped(
            com.mq76.holyTask_be.dto.ResponseObject.success(List.of(parish(7), parish(8))),
            Parish::getId
        );
        assertThat((List<?>) res.getData()).hasSize(1);
        assertThat(Set.copyOf((List<?>) res.getData())).extracting("id").containsExactly(7);
    }
}
