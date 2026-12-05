package com.mq76.holyTask_be.service.impl;

import com.mq76.holyTask_be.constant.MessageConstants;
import com.mq76.holyTask_be.dto.ResetPassRequest;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.PriestProfile;
import com.mq76.holyTask_be.entity.User;
import com.mq76.holyTask_be.enums.Role;
import com.mq76.holyTask_be.repository.UserRepository;
import com.mq76.holyTask_be.security.JwtUtils;
import com.mq76.holyTask_be.security.UserPrincipal;
import com.mq76.holyTask_be.service.PriestProfileService;
import com.mq76.holyTask_be.service.UserService;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final PriestProfileService priestProfileService;

    @Override
    public ResponseObject registerUser(User user) {
        boolean existed =
            userRepository.findByUsername(user.getUsername()).isPresent() ||
            userRepository.findByEmail(user.getEmail()).isPresent();
        if (existed) {
            return ResponseObject.failure(null);
        }

        user.setIsActive(true);
        user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));
        user.setRole(Role.PRIEST);
        user.setProfilePictureUrl(MessageConstants.IMG_URL_DEFAULT);
        User savedUser = userRepository.save(user);

        PriestProfile priestProfile = new PriestProfile();
        priestProfile.setUser(savedUser);
        priestProfile.setCreatedAt(new Date());
        priestProfileService.createProfile(priestProfile);

        return ResponseObject.success(savedUser);
    }

    @Override
    public ResponseObject loginUser(String username, String password) {
        return userRepository
            .findByUsername(username)
            .filter(user -> passwordEncoder.matches(password, user.getPasswordHash()) && user.getIsActive())
            .map(user -> ResponseObject.success(jwtUtils.generateToken(user)))
            .orElseGet(() -> ResponseObject.failure(null));
    }

    @Override
    public ResponseObject getUserByUsername(String username) {
        return userRepository
            .findByUsername(username)
            .map(ResponseObject::success)
            .orElseGet(() -> ResponseObject.failure(null));
    }

    @Override
    public ResponseObject getUserById(Integer id) {
        return userRepository
            .findById(id)
            .map(ResponseObject::success)
            .orElseGet(() -> ResponseObject.failure(null));
    }

    @Override
    public ResponseObject getUsersByRole(Role role) {
        List<User> users = userRepository.findByRole(role);
        return users.isEmpty() ? ResponseObject.failure(null) : ResponseObject.success(users);
    }

    @Override
    public ResponseObject deactivateUser(Integer id) {
        try {
            User user = userRepository.findById(id).orElseThrow();
            user.setIsActive(false);
            return ResponseObject.success(userRepository.save(user));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject getAllUsers() {
        try {
            return ResponseObject.success(userRepository.findByRole(Role.PRIEST));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject updateUser(User user, UserPrincipal userPrincipal) {
        try {
            User foundUser = userRepository.findById(user.getId()).orElseThrow();
            foundUser.setIsActive(user.getIsActive());
            foundUser.setRole(user.getRole());
            foundUser.setUpdatedUser(userPrincipal.getUsername());
            foundUser.setUpdatedAt(new Date());
            userRepository.save(foundUser);
            return ResponseObject.success(foundUser);
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject resetPassword(Integer id, ResetPassRequest resetPassRequest) {
        try {
            Optional<User> userOpt = userRepository.findById(id);
            if (userOpt.isEmpty()) {
                return ResponseObject.failure(MessageConstants.NOT_FOUND_USER, null);
            }

            User foundUser = userOpt.get();
            if (!passwordEncoder.matches(resetPassRequest.getOldPassword(), foundUser.getPasswordHash())) {
                return ResponseObject.failure(MessageConstants.OLD_PASSWORD_FAILED, null);
            }

            foundUser.setPasswordHash(passwordEncoder.encode(resetPassRequest.getNewPassword()));
            userRepository.save(foundUser);
            return ResponseObject.success(foundUser);
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }
}
