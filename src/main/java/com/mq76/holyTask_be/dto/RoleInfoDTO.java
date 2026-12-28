package com.mq76.holyTask_be.dto;

import com.mq76.holyTask_be.enums.Permission;
import com.mq76.holyTask_be.enums.Role;
import com.mq76.holyTask_be.enums.ScopeLevel;
import java.util.Set;

/** Một dòng của ma trận vai trò – quyền. */
public record RoleInfoDTO(Role role, String label, ScopeLevel level, int rank, Set<Permission> permissions) {}
