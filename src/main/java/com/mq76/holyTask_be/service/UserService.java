package com.mq76.holyTask_be.service;

import com.mq76.holyTask_be.dto.ResetPassRequest;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.User;
import com.mq76.holyTask_be.enums.Role;
import com.mq76.holyTask_be.security.UserPrincipal;

public interface UserService {
    ResponseObject registerUser(User user);

    ResponseObject loginUser(String username, String password);

    ResponseObject getUserByUsername(String username);

    ResponseObject getUserById(Integer id);

    ResponseObject getUsersByRole(Role role);

    ResponseObject deactivateUser(Integer id);

    ResponseObject getAllUsers();

    ResponseObject updateUser(User user, UserPrincipal userPrincipal);

    ResponseObject resetPassword(Integer id, ResetPassRequest resetPassRequest);
}
