package com.example.TestProject.controller;

import com.example.TestProject.dto.user.UserProfileResponse;
import com.example.TestProject.dto.user.UserSummaryResponse;
import com.example.TestProject.security.AppUserPrincipal;
import com.example.TestProject.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public UserProfileResponse getCurrentUser(@AuthenticationPrincipal AppUserPrincipal principal) {
        return userService.getCurrentUserProfile(principal);
    }

    @GetMapping("/instructors")
    public List<UserSummaryResponse> getInstructors(@AuthenticationPrincipal AppUserPrincipal principal) {
        return userService.getInstructorsForAdmin(principal);
    }
}
