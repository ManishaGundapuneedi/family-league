package com.divami.familyleague.service.impl;

import com.divami.familyleague.common.exception.BusinessException;
import com.divami.familyleague.dto.request.LoginRequest;
import com.divami.familyleague.dto.request.RegisterRequest;
import com.divami.familyleague.dto.response.AuthResponse;
import com.divami.familyleague.entity.Role;
import com.divami.familyleague.entity.User;
import com.divami.familyleague.entity.UserRole;
import com.divami.familyleague.repository.RoleRepository;
import com.divami.familyleague.repository.UserRepository;
import com.divami.familyleague.security.JwtUtil;
import com.divami.familyleague.service.interfaces.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already registered: " + request.getEmail());
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("Username already taken: " + request.getUsername());
        }

        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new BusinessException("Role USER not found. Seed data missing."));

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setAvatarName(request.getAvatarName());

        UserRole ur = new UserRole();
        ur.setUser(user);
        ur.setRole(userRole);
        user.getUserRoles().add(ur);

        userRepository.save(user);
        log.info("New user registered: {}", request.getEmail());

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        return new AuthResponse(token, user.getEmail(), user.getUsername(), List.of("ROLE_USER"));
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        User user = userRepository.findByEmail(request.getEmail()).orElseThrow();
        List<String> roles = user.getUserRoles().stream()
                .map(ur -> "ROLE_" + ur.getRole().getName())
                .toList();

        log.info("User logged in: {}", request.getEmail());
        return new AuthResponse(token, user.getEmail(), user.getUsername(), roles);
    }
}
