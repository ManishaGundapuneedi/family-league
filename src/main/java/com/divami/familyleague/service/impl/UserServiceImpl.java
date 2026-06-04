package com.divami.familyleague.service.impl;

import com.divami.familyleague.common.util.SecurityUtils;
import com.divami.familyleague.dto.request.ProfileUpdateRequest;
import com.divami.familyleague.dto.response.UserProfileResponse;
import com.divami.familyleague.entity.User;
import com.divami.familyleague.repository.UserRepository;
import com.divami.familyleague.service.interfaces.AuditService;
import com.divami.familyleague.service.interfaces.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;
    private final AuditService auditService;

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getMyProfile() {
        User user = securityUtils.currentUser();
        return toResponse(user);
    }

    @Override
    @Transactional
    public UserProfileResponse updateMyProfile(ProfileUpdateRequest request) {
        User user = securityUtils.currentUser();

        Map<String, Object> oldValues = Map.of(
                "avatarName", user.getAvatarName() != null ? user.getAvatarName() : "",
                "profilePicUrl", user.getProfilePicUrl() != null ? user.getProfilePicUrl() : "");

        if (request.getAvatarName() != null) {
            user.setAvatarName(request.getAvatarName());
        }
        if (request.getProfilePicUrl() != null) {
            user.setProfilePicUrl(request.getProfilePicUrl());
        }

        User saved = userRepository.save(user);
        log.info("Profile updated for userId={}", saved.getId());

        auditService.log("User", saved.getId(), "UPDATE", oldValues,
                Map.of("avatarName", saved.getAvatarName() != null ? saved.getAvatarName() : "",
                       "profilePicUrl", saved.getProfilePicUrl() != null ? saved.getProfilePicUrl() : ""));

        return toResponse(saved);
    }

    private UserProfileResponse toResponse(User user) {
        List<String> roles = user.getUserRoles().stream()
                .map(ur -> ur.getRole().getName())
                .toList();
        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .avatarName(user.getAvatarName())
                .profilePicUrl(user.getProfilePicUrl())
                .roles(roles)
                .build();
    }
}
