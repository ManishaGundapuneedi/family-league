package com.divami.familyleague.controller;

import com.divami.familyleague.dto.request.ProfileUpdateRequest;
import com.divami.familyleague.dto.response.UserProfileResponse;
import com.divami.familyleague.service.interfaces.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
@Tag(name = "Profile", description = "View and update your user profile")
public class UserController {

    private final UserService userService;

    @GetMapping
    @Operation(summary = "Get my profile")
    public UserProfileResponse getMyProfile() {
        return userService.getMyProfile();
    }

    @PutMapping
    @Operation(summary = "Update my profile (avatar name and profile picture URL)")
    public UserProfileResponse updateMyProfile(@Valid @RequestBody ProfileUpdateRequest request) {
        return userService.updateMyProfile(request);
    }
}
