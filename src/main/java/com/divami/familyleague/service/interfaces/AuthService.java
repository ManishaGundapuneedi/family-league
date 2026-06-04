package com.divami.familyleague.service.interfaces;

import com.divami.familyleague.dto.request.LoginRequest;
import com.divami.familyleague.dto.request.RegisterRequest;
import com.divami.familyleague.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
