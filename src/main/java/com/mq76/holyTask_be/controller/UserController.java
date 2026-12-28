package com.mq76.holyTask_be.controller;

import com.mq76.holyTask_be.dto.LoginRequest;
import com.mq76.holyTask_be.dto.ResetPassRequest;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.User;
import com.mq76.holyTask_be.security.UserPrincipal;
import com.mq76.holyTask_be.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController extends BaseController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<ResponseObject> registerUser(@RequestBody User user) {
        return respond(userService.registerUser(user));
    }

    @PostMapping("/login")
    public ResponseEntity<ResponseObject> loginUser(@RequestBody LoginRequest loginRequest) {
        return respond(userService.loginUser(loginRequest.getUsername(), loginRequest.getPassword()));
    }

    @GetMapping("/userId/{userId}")
    @PreAuthorize("@access.isSelfUser(#userId)")
        public ResponseEntity<ResponseObject> getUserById(@PathVariable Integer userId) {
        return respond(userService.getUserById(userId));
    }

    @GetMapping("/getAllUsers")
    @PreAuthorize("@access.has('SYSTEM_ADMIN')")
    public ResponseEntity<ResponseObject> getAllUsers() {
        return respond(userService.getAllUsers());
    }

    @PutMapping("/updateUsers")
    @PreAuthorize("@access.has('SYSTEM_ADMIN')")
    public ResponseEntity<ResponseObject> updateUsers(
        @RequestBody User user,
        @AuthenticationPrincipal UserPrincipal userPrincipal
    ) {
        return respond(userService.updateUser(user, userPrincipal));
    }

    @PutMapping("/resetPassword/{userId}")
    @PreAuthorize("@access.isSelfUser(#userId)")
        public ResponseEntity<ResponseObject> resetPassword(
        @PathVariable Integer userId,
        @RequestBody ResetPassRequest resetPassRequest
    ) {
        return respond(userService.resetPassword(userId, resetPassRequest));
    }
}
