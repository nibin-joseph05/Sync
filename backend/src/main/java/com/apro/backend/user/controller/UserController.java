package com.apro.backend.user.controller;

import com.apro.backend.security.CustomUserDetails;
import com.apro.backend.user.dto.UserDto;
import com.apro.backend.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public List<UserDto> getAllUsers(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {

        return userService.getAllUsers(
                userDetails.getUser().getId()
        );
    }
}