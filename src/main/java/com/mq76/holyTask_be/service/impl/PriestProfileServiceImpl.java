package com.mq76.holyTask_be.service.impl;

import com.mq76.holyTask_be.constant.MessageConstants;
import com.mq76.holyTask_be.dto.EditProfile;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Parish;
import com.mq76.holyTask_be.entity.PriestProfile;
import com.mq76.holyTask_be.entity.User;
import com.mq76.holyTask_be.repository.ParishRepository;
import com.mq76.holyTask_be.repository.PriestProfileRepository;
import com.mq76.holyTask_be.repository.UserRepository;
import com.mq76.holyTask_be.service.PriestProfileService;
import java.util.Date;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PriestProfileServiceImpl implements PriestProfileService {

    private final PriestProfileRepository priestProfileRepository;
    private final UserRepository userRepository;
    private final ParishRepository parishRepository;

    @Override
    public ResponseObject createProfile(PriestProfile profile) {
        try {
            if (priestProfileRepository.findByUser_Id(profile.getUser().getId()).isPresent()) {
                profile.setUpdatedAt(new Date());
            } else {
                profile.setCreatedAt(new Date());
            }
            priestProfileRepository.save(profile);
            return ResponseObject.success(profile);
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject getByUserId(Integer userId) {
        try {
            return ResponseObject.success(priestProfileRepository.findByUser_Id(userId));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject getByParishId(Integer parishId) {
        try {
            return ResponseObject.success(priestProfileRepository.findByParish_Id(parishId));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject updateProfile(EditProfile editProfile, Integer userId, boolean allowParishChange) {
        try {
            Optional<User> optionalUser = userRepository.findById(userId);
            if (optionalUser.isEmpty()) {
                return ResponseObject.failure(MessageConstants.NOT_FOUND_USER, null);
            }

            User user = updateUserInfo(optionalUser.get(), editProfile);
            PriestProfile priestProfile = priestProfileRepository
                .findByUser_Id(userId)
                .map(profile -> {
                    profile.setUpdatedAt(new Date());
                    profile.setUpdatedUser(user.getUsername());
                    return profile;
                })
                .orElseGet(() -> newProfileFor(user));

            priestProfile.setFullName(editProfile.getFullName());
            priestProfile.setBio(editProfile.getBio());
            priestProfile.setOrdinationDate(editProfile.getOrdinationDate());
            if (allowParishChange && editProfile.getParishId() != null) {
                updateParish(priestProfile, editProfile.getParishId());
            }

            priestProfileRepository.save(priestProfile);
            return ResponseObject.success(editProfile);
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    private User updateUserInfo(User user, EditProfile editProfile) {
        user.setUpdatedAt(new Date());
        user.setUpdatedUser(user.getUsername().trim());
        user.setProfilePictureUrl(editProfile.getAvatar().trim());
        user.setEmail(editProfile.getEmail().trim());
        user.setPhoneNumber(editProfile.getPhone().trim());
        return userRepository.save(user);
    }

    private PriestProfile newProfileFor(User user) {
        PriestProfile profile = new PriestProfile();
        profile.setCreatedAt(new Date());
        profile.setCreatedUser(user.getUsername());
        profile.setUser(user);
        return profile;
    }

    /** Đổi giáo xứ (nếu có thay đổi) và cập nhật cờ is_selected của giáo xứ cũ / mới. */
    private void updateParish(PriestProfile priestProfile, Integer newParishId) {
        Parish oldParish = priestProfile.getParish();
        Parish newParish = parishRepository.findById(newParishId).orElse(null);

        if (oldParish != null && newParish != null && !oldParish.getId().equals(newParish.getId())) {
            oldParish.setIsSelected(0);
            parishRepository.save(oldParish);

            newParish.setIsSelected(1);
            parishRepository.save(newParish);
        }

        if (newParish != null) {
            priestProfile.setParish(newParish);
        }
    }
}
