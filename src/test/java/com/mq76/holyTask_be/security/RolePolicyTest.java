package com.mq76.holyTask_be.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.mq76.holyTask_be.enums.Permission;
import com.mq76.holyTask_be.enums.Role;
import com.mq76.holyTask_be.enums.ScopeLevel;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RolePolicyTest {

    @Test
    void bishop_supervisesButDoesNotEditParishRegisters() {
        assertThat(RolePolicy.level(Role.BISHOP)).isEqualTo(ScopeLevel.DIOCESE);
        assertThat(RolePolicy.has(Role.BISHOP, Permission.SACRAMENT_VIEW)).isTrue();
        assertThat(RolePolicy.has(Role.BISHOP, Permission.STATISTICS_VIEW)).isTrue();
        assertThat(RolePolicy.has(Role.BISHOP, Permission.ASSIGNMENT_MANAGE)).isTrue();
        assertThat(RolePolicy.has(Role.BISHOP, Permission.STRUCTURE_MANAGE)).isTrue();
        assertThat(RolePolicy.has(Role.BISHOP, Permission.SACRAMENT_EDIT)).isFalse();
        assertThat(RolePolicy.has(Role.BISHOP, Permission.SYSTEM_ADMIN)).isFalse();
    }

    @Test
    void parishRoles_haveDecreasingRights() {
        assertThat(RolePolicy.has(Role.PRIEST, Permission.SACRAMENT_DELETE)).isTrue();
        assertThat(RolePolicy.has(Role.ASSISTANT, Permission.SACRAMENT_EDIT)).isTrue();
        assertThat(RolePolicy.has(Role.ASSISTANT, Permission.SACRAMENT_DELETE)).isFalse();
        assertThat(RolePolicy.has(Role.ASSISTANT, Permission.PARISH_EDIT)).isFalse();
        assertThat(RolePolicy.has(Role.SECRETARY, Permission.INTENTION_EDIT)).isTrue();
        assertThat(RolePolicy.has(Role.SECRETARY, Permission.MASS_EDIT)).isFalse();
        assertThat(RolePolicy.has(Role.SECRETARY, Permission.PASTORAL_WORK)).isFalse();
    }

    @Test
    void dean_isReadOnlyForDeanery() {
        assertThat(RolePolicy.level(Role.DEAN)).isEqualTo(ScopeLevel.DEANERY);
        assertThat(RolePolicy.has(Role.DEAN, Permission.PARISHIONER_VIEW)).isTrue();
        assertThat(RolePolicy.has(Role.DEAN, Permission.PARISHIONER_EDIT)).isFalse();
        assertThat(RolePolicy.has(Role.DEAN, Permission.ASSIGNMENT_MANAGE)).isFalse();
    }

    @Test
    void parishioner_andNullRole_haveNothing() {
        assertThat(RolePolicy.permissions(Role.PARISHIONER)).isEmpty();
        assertThat(RolePolicy.level(Role.PARISHIONER)).isEqualTo(ScopeLevel.NONE);
        assertThat(RolePolicy.permissions(null)).isEmpty();
        assertThat(RolePolicy.level(null)).isEqualTo(ScopeLevel.NONE);
    }

    @Test
    void canAssignRole_onlyLowerRanks() {
        assertThat(RolePolicy.canAssignRole(Role.ADMIN, Role.ADMIN)).isTrue();
        assertThat(RolePolicy.canAssignRole(Role.BISHOP, Role.VICAR_GENERAL)).isTrue();
        assertThat(RolePolicy.canAssignRole(Role.BISHOP, Role.PRIEST)).isTrue();
        assertThat(RolePolicy.canAssignRole(Role.BISHOP, Role.BISHOP)).isFalse();
        assertThat(RolePolicy.canAssignRole(Role.BISHOP, Role.ADMIN)).isFalse();
        assertThat(RolePolicy.canAssignRole(Role.VICAR_GENERAL, Role.DEAN)).isTrue();
        assertThat(RolePolicy.canAssignRole(Role.VICAR_GENERAL, Role.BISHOP)).isFalse();
        assertThat(RolePolicy.canAssignRole(Role.PRIEST, Role.ASSISTANT)).isFalse();
        assertThat(RolePolicy.canAssignRole(Role.BISHOP, null)).isFalse();
    }

    @Test
    void canManageUser_onlyLowerRanks() {
        assertThat(RolePolicy.canManageUser(Role.BISHOP, Role.PRIEST)).isTrue();
        assertThat(RolePolicy.canManageUser(Role.VICAR_GENERAL, Role.BISHOP)).isFalse();
        assertThat(RolePolicy.canManageUser(Role.BISHOP, Role.BISHOP)).isFalse();
        assertThat(RolePolicy.canManageUser(Role.ADMIN, Role.BISHOP)).isTrue();
    }

    @Test
    void accessScope_covers() {
        AccessScope parish = new AccessScope(1, "p", Role.PRIEST, ScopeLevel.PARISH, Set.of(Permission.SACRAMENT_EDIT), Set.of(7), null, null, 7, 3);
        assertThat(parish.covers(7)).isTrue();
        assertThat(parish.covers(8)).isFalse();
        assertThat(parish.covers(null)).isFalse();
        assertThat(parish.can(Permission.SACRAMENT_EDIT, 7)).isTrue();
        assertThat(parish.can(Permission.SACRAMENT_DELETE, 7)).isFalse();

        AccessScope admin = new AccessScope(9, "a", Role.ADMIN, ScopeLevel.SYSTEM, Set.of(), null, null, null, null, null);
        assertThat(admin.covers(123)).isTrue();
        assertThat(AccessScope.none(5).covers(7)).isFalse();
    }
}
