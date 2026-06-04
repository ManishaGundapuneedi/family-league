package com.divami.familyleague.common.util;

import com.divami.familyleague.common.exception.BusinessException;
import com.divami.familyleague.entity.User;
import com.divami.familyleague.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SecurityUtils {

    private final UserRepository userRepository;

    /**
     * Returns the authenticated User entity from the current request's security context.
     * Throws 401 if no authenticated user is present.
     */
    public User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new BusinessException("Authentication required", HttpStatus.UNAUTHORIZED);
        }
        String email = auth.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Authenticated user not found: " + email, HttpStatus.UNAUTHORIZED));
    }

    public Long currentUserId() {
        return currentUser().getId();
    }
}
