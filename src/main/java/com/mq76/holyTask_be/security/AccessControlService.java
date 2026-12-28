package com.mq76.holyTask_be.security;

import com.mq76.holyTask_be.dto.MassIntentionRequest;
import com.mq76.holyTask_be.dto.ParishionerRequest;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.dto.SacramentRecordRequest;
import com.mq76.holyTask_be.entity.Deanery;
import com.mq76.holyTask_be.entity.Diocese;
import com.mq76.holyTask_be.entity.MassSchedule;
import com.mq76.holyTask_be.entity.Parish;
import com.mq76.holyTask_be.entity.ParishionerProfile;
import com.mq76.holyTask_be.entity.PriestProfile;
import com.mq76.holyTask_be.entity.SubParish;
import com.mq76.holyTask_be.entity.Task;
import com.mq76.holyTask_be.entity.User;
import com.mq76.holyTask_be.enums.Permission;
import com.mq76.holyTask_be.enums.Role;
import com.mq76.holyTask_be.enums.ScopeLevel;
import com.mq76.holyTask_be.repository.DocumentsRepository;
import com.mq76.holyTask_be.repository.MassIntentionRepository;
import com.mq76.holyTask_be.repository.MassScheduleRepository;
import com.mq76.holyTask_be.repository.ParishRepository;
import com.mq76.holyTask_be.repository.ParishionerProfileRepository;
import com.mq76.holyTask_be.repository.PriestProfileRepository;
import com.mq76.holyTask_be.repository.SacramentRecordRepository;
import com.mq76.holyTask_be.repository.SubParishRepository;
import com.mq76.holyTask_be.repository.TaskRepository;
import com.mq76.holyTask_be.repository.UserRepository;
import com.mq76.holyTask_be.repository.VisitScheduleRepository;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

/**
 * Kiểm tra quyền + phạm vi dữ liệu. Dùng trong {@code @PreAuthorize("@access....")}.
 *
 * <p>Vai trò được đọc từ DB (không tin claim trong JWT) nên đổi vai trò / khoá tài khoản có hiệu lực ngay.
 * Kết quả được nhớ trong phạm vi một request.
 */
@Service("access")
@RequiredArgsConstructor
public class AccessControlService {

    private static final String REQUEST_ATTR = AccessControlService.class.getName() + ".scope";

    private final UserRepository userRepository;
    private final PriestProfileRepository priestProfileRepository;
    private final ParishRepository parishRepository;
    private final SubParishRepository subParishRepository;
    private final ParishionerProfileRepository parishionerRepository;
    private final SacramentRecordRepository sacramentRepository;
    private final MassScheduleRepository massRepository;
    private final MassIntentionRepository intentionRepository;
    private final TaskRepository taskRepository;
    private final VisitScheduleRepository visitRepository;
    private final DocumentsRepository documentsRepository;

    // ------------------------------------------------------------------ phạm vi

    /** Phạm vi của người dùng đang đăng nhập. */
    @Transactional(readOnly = true)
    public AccessScope current() {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            Object cached = attrs.getAttribute(REQUEST_ATTR, RequestAttributes.SCOPE_REQUEST);
            if (cached instanceof AccessScope scope) {
                return scope;
            }
        }
        AccessScope scope = resolve(currentUserId());
        if (attrs != null) {
            attrs.setAttribute(REQUEST_ATTR, scope, RequestAttributes.SCOPE_REQUEST);
        }
        return scope;
    }

    @Transactional(readOnly = true)
    public AccessScope resolve(Integer userId) {
        if (userId == null) {
            return AccessScope.none(null);
        }
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty() || !Boolean.TRUE.equals(userOpt.get().getIsActive())) {
            return AccessScope.none(userId);
        }
        User user = userOpt.get();
        Role role = user.getRole();
        ScopeLevel level = RolePolicy.level(role);
        Optional<PriestProfile> profile = priestProfileRepository.findByUser_Id(userId);
        Integer priestId = profile.map(PriestProfile::getId).orElse(null);
        Integer ownParishId = profile.map(PriestProfile::getParish).map(Parish::getId).orElse(null);
        Integer dioceseId = Optional.ofNullable(user.getDiocese()).map(Diocese::getId).orElse(null);
        Integer deaneryId = Optional.ofNullable(user.getDeanery()).map(Deanery::getId).orElse(null);

        Set<Integer> parishIds =
            switch (level) {
                case SYSTEM -> null;
                case DIOCESE -> dioceseId == null ? Set.of() : ids(parishRepository.findByDeanery_Diocese_IdOrderByNameAsc(dioceseId));
                case DEANERY -> deaneryId == null ? Set.of() : ids(parishRepository.findByDeanery_IdOrderByNameAsc(deaneryId));
                case PARISH -> ownParishId == null ? Set.of() : Set.of(ownParishId);
                case NONE -> Set.of();
            };

        return new AccessScope(
            userId,
            user.getUsername(),
            role,
            level,
            RolePolicy.permissions(role),
            parishIds,
            dioceseId,
            deaneryId,
            level == ScopeLevel.PARISH ? ownParishId : null,
            priestId
        );
    }

    private static Set<Integer> ids(List<Parish> parishes) {
        return parishes.stream().map(Parish::getId).collect(Collectors.toUnmodifiableSet());
    }

    private static Integer currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
            return principal.getId();
        }
        return null;
    }

    // ------------------------------------------------------------------ kiểm tra theo quyền / giáo xứ

    public boolean has(String permission) {
        return current().has(Permission.valueOf(permission));
    }

    public boolean can(String permission, Integer parishId) {
        return current().can(Permission.valueOf(permission), parishId);
    }

    // ------------------------------------------------------------------ kiểm tra theo đối tượng

    @Transactional(readOnly = true)
    public boolean canOnSubParish(String permission, Integer subParishId) {
        return can(permission, parishOfSubParish(subParishId));
    }

    /** Thêm / sửa giáo họ: giáo xứ mới và (nếu sửa) giáo xứ cũ đều phải trong phạm vi. */
    @Transactional(readOnly = true)
    public boolean canOnSubParishBody(String permission, SubParish body) {
        if (body == null) {
            return false;
        }
        Integer target = body.getParish() != null ? body.getParish().getId() : null;
        return can(permission, target) && (body.getId() == null || canOnSubParish(permission, body.getId()));
    }

    @Transactional(readOnly = true)
    public boolean canOnParishioner(String permission, Integer parishionerId) {
        return can(permission, parishOfParishioner(parishionerId));
    }

    @Transactional(readOnly = true)
    public boolean canOnParishionerRequest(String permission, ParishionerRequest request) {
        if (request == null) {
            return false;
        }
        boolean existingOk = request.getId() == null || canOnParishioner(permission, request.getId());
        boolean targetOk = request.getSubParishId() == null
            ? request.getId() != null
            : canOnSubParish(permission, request.getSubParishId());
        return existingOk && targetOk;
    }

    @Transactional(readOnly = true)
    public boolean canOnSacrament(String permission, Long recordId) {
        Integer parishId = recordId == null
            ? null
            : sacramentRepository
                .findById(recordId)
                .map(r -> parishOf(r.getParishioner()))
                .orElse(null);
        return can(permission, parishId);
    }

    @Transactional(readOnly = true)
    public boolean canOnSacramentRequest(String permission, SacramentRecordRequest request) {
        if (request == null) {
            return false;
        }
        return (
            canOnParishioner(permission, request.getParishionerId()) &&
            (request.getId() == null || canOnSacrament(permission, request.getId()))
        );
    }

    @Transactional(readOnly = true)
    public boolean canOnMass(String permission, Integer massId) {
        Integer parishId = massId == null
            ? null
            : massRepository.findById(massId).map(MassSchedule::getParish).map(Parish::getId).orElse(null);
        return can(permission, parishId);
    }

    @Transactional(readOnly = true)
    public boolean canOnMassBody(String permission, MassSchedule body) {
        if (body == null) {
            return false;
        }
        Integer target = body.getParish() != null ? body.getParish().getId() : null;
        return can(permission, target) && (body.getId() == null || canOnMass(permission, body.getId()));
    }

    @Transactional(readOnly = true)
    public boolean canOnIntention(String permission, Integer intentionId) {
        Integer massId = intentionId == null
            ? null
            : intentionRepository.findById(intentionId).map(i -> i.getMassId()).orElse(null);
        return canOnMass(permission, massId);
    }

    @Transactional(readOnly = true)
    public boolean canOnIntentionRequest(String permission, MassIntentionRequest request) {
        if (request == null) {
            return false;
        }
        return (
            canOnMass(permission, request.getMassId()) &&
            (request.getId() == null || canOnIntention(permission, request.getId()))
        );
    }

    // ------------------------------------------------------------------ dữ liệu cá nhân

    /** Đúng là chính người dùng (hoặc quản trị hệ thống). */
    public boolean isSelfUser(Integer userId) {
        AccessScope scope = current();
        return scope.isSystem() || (userId != null && userId.equals(scope.userId()));
    }

    /** Đúng là hồ sơ linh mục của chính người dùng (hoặc quản trị hệ thống). */
    public boolean isSelfPriest(Integer priestId) {
        AccessScope scope = current();
        return scope.isSystem() || (priestId != null && priestId.equals(scope.priestId()));
    }

    @Transactional(readOnly = true)
    public boolean ownsTask(Integer taskId) {
        Integer ownerId = taskId == null
            ? null
            : taskRepository.findById(taskId).map(Task::getUser).map(User::getId).orElse(null);
        return isSelfUser(ownerId);
    }

    /** Thêm / sửa công việc: chỉ cho chính mình. */
    @Transactional(readOnly = true)
    public boolean ownsTaskBody(Task body) {
        if (body == null) {
            return false;
        }
        Integer ownerId = body.getUser() != null ? body.getUser().getId() : null;
        return isSelfUser(ownerId) && (body.getId() == null || ownsTask(body.getId()));
    }

    @Transactional(readOnly = true)
    public boolean ownsVisit(Integer visitId) {
        Integer priestId = visitId == null
            ? null
            : visitRepository.findById(visitId).map(v -> v.getPriest() != null ? v.getPriest().getId() : null).orElse(null);
        return isSelfPriest(priestId);
    }

    @Transactional(readOnly = true)
    public boolean ownsDocument(Long documentId) {
        Integer priestId = documentId == null
            ? null
            : documentsRepository.findById(documentId).map(d -> d.getPriest() != null ? d.getPriest().getId() : null).orElse(null);
        return isSelfPriest(priestId);
    }

    /** Xem danh sách linh mục của một giáo xứ: cần xem được giáo xứ đó. */
    public boolean canViewParish(Integer parishId) {
        return can(Permission.PARISH_VIEW.name(), parishId);
    }

    // ------------------------------------------------------------------ tra giáo xứ

    private Integer parishOfSubParish(Integer subParishId) {
        if (subParishId == null) {
            return null;
        }
        return subParishRepository.findById(subParishId).map(SubParish::getParish).map(Parish::getId).orElse(null);
    }

    private Integer parishOfParishioner(Integer parishionerId) {
        if (parishionerId == null) {
            return null;
        }
        return parishionerRepository.findById(parishionerId).map(AccessControlService::parishOf).orElse(null);
    }

    private static Integer parishOf(ParishionerProfile p) {
        if (p == null || p.getSubParish() == null || p.getSubParish().getParish() == null) {
            return null;
        }
        return p.getSubParish().getParish().getId();
    }

    /** Hồ sơ linh mục có thuộc giáo xứ không. */
    @Transactional(readOnly = true)
    public boolean priestInParish(Integer priestId, Integer parishId) {
        if (priestId == null || parishId == null) {
            return false;
        }
        return priestProfileRepository
            .findById(priestId)
            .map(PriestProfile::getParish)
            .map(p -> Objects.equals(p.getId(), parishId))
            .orElse(false);
    }

    /**
     * Lọc dữ liệu danh sách trong ResponseObject theo phạm vi giáo xứ.
     *
     * @param parishOf hàm lấy id giáo xứ của một phần tử
     */
    @SuppressWarnings("unchecked")
    public <T> ResponseObject scoped(ResponseObject response, Function<T, Integer> parishOf) {
        if (response == null || !(response.getData() instanceof List<?> list)) {
            return response;
        }
        AccessScope scope = current();
        if (scope.parishIds() == null) {
            return response;
        }
        List<T> filtered = ((List<T>) list).stream().filter(item -> scope.covers(parishOf.apply(item))).toList();
        return new ResponseObject(response.getStatus(), response.getMessage(), filtered);
    }
}
