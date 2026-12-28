package com.mq76.holyTask_be.service.impl;

import com.mq76.holyTask_be.constant.MessageConstants;
import com.mq76.holyTask_be.dto.AccessInfoDTO;
import com.mq76.holyTask_be.dto.AssignmentRequest;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.dto.RoleInfoDTO;
import com.mq76.holyTask_be.dto.UserAssignmentDTO;
import com.mq76.holyTask_be.entity.Deanery;
import com.mq76.holyTask_be.entity.Diocese;
import com.mq76.holyTask_be.entity.Parish;
import com.mq76.holyTask_be.entity.PriestProfile;
import com.mq76.holyTask_be.entity.User;
import com.mq76.holyTask_be.enums.Role;
import com.mq76.holyTask_be.enums.ScopeLevel;
import com.mq76.holyTask_be.repository.DeaneryRepository;
import com.mq76.holyTask_be.repository.DioceseRepository;
import com.mq76.holyTask_be.repository.ParishRepository;
import com.mq76.holyTask_be.repository.PriestProfileRepository;
import com.mq76.holyTask_be.repository.UserRepository;
import com.mq76.holyTask_be.security.AccessScope;
import com.mq76.holyTask_be.security.RolePolicy;
import com.mq76.holyTask_be.service.AssignmentService;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AssignmentServiceImpl implements AssignmentService {

    private final UserRepository userRepository;
    private final PriestProfileRepository priestProfileRepository;
    private final ParishRepository parishRepository;
    private final DeaneryRepository deaneryRepository;
    private final DioceseRepository dioceseRepository;

    // ------------------------------------------------------------------ thông tin quyền

    @Override
    @Transactional(readOnly = true)
    public AccessInfoDTO describe(AccessScope scope) {
        List<Parish> parishes = scope.parishIds() == null
            ? parishRepository.findAllByOrderByNameAsc()
            : parishRepository
                .findAllById(scope.parishIds())
                .stream()
                .sorted(Comparator.comparing(Parish::getName, Comparator.nullsLast(String::compareToIgnoreCase)))
                .toList();

        Diocese diocese = scope.dioceseId() != null ? dioceseRepository.findById(scope.dioceseId()).orElse(null) : null;
        Deanery deanery = scope.deaneryId() != null ? deaneryRepository.findById(scope.deaneryId()).orElse(null) : null;
        Parish parish = scope.parishId() != null ? parishRepository.findById(scope.parishId()).orElse(null) : null;

        return AccessInfoDTO
            .builder()
            .userId(scope.userId())
            .role(scope.role())
            .roleLabel(RolePolicy.label(scope.role()))
            .level(scope.level())
            .permissions(scope.permissions())
            .assignableRoles(Arrays.stream(Role.values()).filter(r -> RolePolicy.canAssignRole(scope.role(), r)).toList())
            .dioceseId(scope.dioceseId())
            .dioceseName(diocese != null ? diocese.getName() : null)
            .deaneryId(scope.deaneryId())
            .deaneryName(deanery != null ? deanery.getName() : null)
            .parishId(scope.parishId())
            .parishName(parish != null ? parish.getName() : null)
            .priestId(scope.priestId())
            .parishes(
                parishes
                    .stream()
                    .map(p ->
                        new AccessInfoDTO.ParishRef(
                            p.getId(),
                            p.getName(),
                            p.getDeanery() != null ? p.getDeanery().getName() : null
                        )
                    )
                    .toList()
            )
            .build();
    }

    @Override
    public List<RoleInfoDTO> roleMatrix() {
        return Arrays
            .stream(Role.values())
            .sorted(Comparator.comparingInt(RolePolicy::rank).reversed())
            .map(r -> new RoleInfoDTO(r, RolePolicy.label(r), RolePolicy.level(r), RolePolicy.rank(r), RolePolicy.permissions(r)))
            .toList();
    }

    // ------------------------------------------------------------------ danh sách người dùng

    @Override
    @Transactional(readOnly = true)
    public ResponseObject listUsers(AccessScope actor) {
        try {
            Map<Integer, PriestProfile> profiles = profilesByUserId();
            List<UserAssignmentDTO> result = userRepository
                .findAll()
                .stream()
                .filter(u -> coversUser(actor, u, profiles.get(u.getId())))
                .sorted(
                    Comparator
                        .comparingInt((User u) -> RolePolicy.rank(u.getRole()))
                        .reversed()
                        .thenComparing(User::getUsername, String.CASE_INSENSITIVE_ORDER)
                )
                .map(u -> toDto(actor, u, profiles.get(u.getId())))
                .toList();
            return ResponseObject.success(result);
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    private Map<Integer, PriestProfile> profilesByUserId() {
        return priestProfileRepository
            .findAll()
            .stream()
            .filter(p -> p.getUser() != null)
            .collect(Collectors.toMap(p -> p.getUser().getId(), Function.identity(), (a, b) -> a));
    }

    /**
     * Người dùng có nằm trong phạm vi quản lý không. Người chưa được gán phạm vi nào
     * (mới đăng ký) hiển thị cho mọi cấp có quyền bổ nhiệm để được xếp chỗ.
     */
    static boolean coversUser(AccessScope actor, User user, PriestProfile profile) {
        if (actor.isSystem()) {
            return true;
        }
        if (actor.level() != ScopeLevel.DIOCESE) {
            return false;
        }
        Integer parishId = profile != null && profile.getParish() != null ? profile.getParish().getId() : null;
        Integer dioceseId = user.getDiocese() != null ? user.getDiocese().getId() : null;
        Integer deaneryDiocese = user.getDeanery() != null && user.getDeanery().getDiocese() != null
            ? user.getDeanery().getDiocese().getId()
            : null;
        if (user.getRole() == Role.ADMIN) {
            return false;
        }
        if (parishId == null && dioceseId == null && deaneryDiocese == null) {
            return true;
        }
        return (
            (parishId == null || actor.covers(parishId)) &&
            (dioceseId == null || dioceseId.equals(actor.dioceseId())) &&
            (deaneryDiocese == null || deaneryDiocese.equals(actor.dioceseId()))
        );
    }

    private UserAssignmentDTO toDto(AccessScope actor, User u, PriestProfile profile) {
        Parish parish = profile != null ? profile.getParish() : null;
        boolean editable =
            !Objects.equals(u.getId(), actor.userId()) && RolePolicy.canManageUser(actor.role(), u.getRole());
        return UserAssignmentDTO
            .builder()
            .userId(u.getId())
            .username(u.getUsername())
            .email(u.getEmail())
            .fullName(profile != null ? profile.getFullName() : null)
            .profilePictureUrl(u.getProfilePictureUrl())
            .role(u.getRole())
            .roleLabel(RolePolicy.label(u.getRole()))
            .level(RolePolicy.level(u.getRole()))
            .isActive(u.getIsActive())
            .dioceseId(u.getDiocese() != null ? u.getDiocese().getId() : null)
            .dioceseName(u.getDiocese() != null ? u.getDiocese().getName() : null)
            .deaneryId(u.getDeanery() != null ? u.getDeanery().getId() : null)
            .deaneryName(u.getDeanery() != null ? u.getDeanery().getName() : null)
            .parishId(parish != null ? parish.getId() : null)
            .parishName(parish != null ? parish.getName() : null)
            .editable(editable)
            .build();
    }

    // ------------------------------------------------------------------ bổ nhiệm

    @Override
    @Transactional
    public ResponseObject assign(AccessScope actor, Integer targetUserId, AssignmentRequest request) {
        if (request == null || request.getRole() == null) {
            return ResponseObject.failure(MessageConstants.ACCESS_SCOPE_REQUIRED, null);
        }
        Optional<User> targetOpt = targetUserId == null ? Optional.empty() : userRepository.findById(targetUserId);
        if (targetOpt.isEmpty()) {
            return ResponseObject.failure(MessageConstants.NOT_FOUND_USER, null);
        }
        User target = targetOpt.get();
        if (Objects.equals(target.getId(), actor.userId())) {
            return ResponseObject.failure(MessageConstants.ACCESS_SELF_CHANGE, null);
        }
        if (!RolePolicy.canManageUser(actor.role(), target.getRole())) {
            return ResponseObject.failure(MessageConstants.ACCESS_TARGET_SUPERIOR, null);
        }
        if (!RolePolicy.canAssignRole(actor.role(), request.getRole())) {
            return ResponseObject.failure(MessageConstants.ACCESS_ROLE_TOO_HIGH, null);
        }
        PriestProfile profile = priestProfileRepository.findByUser_Id(target.getId()).orElse(null);
        if (!coversUser(actor, target, profile)) {
            return ResponseObject.failure(MessageConstants.ACCESS_OUT_OF_SCOPE, null);
        }

        Role newRole = request.getRole();
        Set<Integer> touchedParishes = new HashSet<>();
        if (profile != null && profile.getParish() != null) {
            touchedParishes.add(profile.getParish().getId());
        }

        switch (RolePolicy.level(newRole)) {
            case DIOCESE -> {
                Diocese diocese = request.getDioceseId() == null
                    ? null
                    : dioceseRepository.findById(request.getDioceseId()).orElse(null);
                if (diocese == null) {
                    return ResponseObject.failure(MessageConstants.ACCESS_SCOPE_REQUIRED, null);
                }
                if (!actor.isSystem() && !diocese.getId().equals(actor.dioceseId())) {
                    return ResponseObject.failure(MessageConstants.ACCESS_OUT_OF_SCOPE, null);
                }
                target.setDiocese(diocese);
                target.setDeanery(null);
                profile = clearParish(profile);
            }
            case DEANERY -> {
                Deanery deanery = request.getDeaneryId() == null
                    ? null
                    : deaneryRepository.findById(request.getDeaneryId()).orElse(null);
                if (deanery == null) {
                    return ResponseObject.failure(MessageConstants.ACCESS_SCOPE_REQUIRED, null);
                }
                if (!actor.isSystem() && !deanery.getDiocese().getId().equals(actor.dioceseId())) {
                    return ResponseObject.failure(MessageConstants.ACCESS_OUT_OF_SCOPE, null);
                }
                target.setDeanery(deanery);
                target.setDiocese(deanery.getDiocese());
                profile = clearParish(profile);
            }
            case PARISH -> {
                Parish parish = request.getParishId() == null
                    ? null
                    : parishRepository.findById(request.getParishId()).orElse(null);
                if (parish == null) {
                    return ResponseObject.failure(MessageConstants.ACCESS_SCOPE_REQUIRED, null);
                }
                if (!actor.covers(parish.getId())) {
                    return ResponseObject.failure(MessageConstants.ACCESS_OUT_OF_SCOPE, null);
                }
                if (newRole == Role.PRIEST && hasOtherPastor(parish.getId(), target.getId())) {
                    return ResponseObject.failure(MessageConstants.ACCESS_PARISH_HAS_PASTOR, null);
                }
                target.setDiocese(null);
                target.setDeanery(null);
                if (profile == null) {
                    profile = new PriestProfile();
                    profile.setUser(target);
                    profile.setCreatedAt(new Date());
                    profile.setCreatedUser(actor.username());
                }
                profile.setParish(parish);
                touchedParishes.add(parish.getId());
            }
            case SYSTEM, NONE -> {
                target.setDiocese(null);
                target.setDeanery(null);
                profile = clearParish(profile);
            }
        }

        target.setRole(newRole);
        if (request.getIsActive() != null) {
            target.setIsActive(request.getIsActive());
        }
        target.setUpdatedUser(actor.username());
        target.setUpdatedAt(new Date());
        userRepository.save(target);
        if (profile != null) {
            profile.setUpdatedAt(new Date());
            profile.setUpdatedUser(actor.username());
            priestProfileRepository.save(profile);
        }
        touchedParishes.forEach(this::refreshPastorFlag);

        return ResponseObject.success(toDto(actor, target, profile));
    }

    private static PriestProfile clearParish(PriestProfile profile) {
        if (profile != null) {
            profile.setParish(null);
        }
        return profile;
    }

    private boolean hasOtherPastor(Integer parishId, Integer exceptUserId) {
        return priestProfileRepository
            .findByParish_Id(parishId)
            .stream()
            .map(PriestProfile::getUser)
            .anyMatch(u ->
                u != null &&
                !u.getId().equals(exceptUserId) &&
                u.getRole() == Role.PRIEST &&
                Boolean.TRUE.equals(u.getIsActive())
            );
    }

    /** Cờ is_selected của giáo xứ = đã có linh mục chánh xứ (giữ đúng nghĩa cũ). */
    private void refreshPastorFlag(Integer parishId) {
        parishRepository
            .findById(parishId)
            .ifPresent(parish -> {
                boolean hasPastor = priestProfileRepository
                    .findByParish_Id(parishId)
                    .stream()
                    .map(PriestProfile::getUser)
                    .anyMatch(u -> u != null && u.getRole() == Role.PRIEST);
                parish.setIsSelected(hasPastor ? 1 : 0);
                parishRepository.save(parish);
            });
    }
}
