package com.app.production.auth.services;

import com.app.production.auth.dto.AuthResponse;
import com.app.production.staff.Staff;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateAuthResponse {

    private final JwtService jwtService;

    public AuthResponse execute(Staff staff) {
        return new AuthResponse(
                jwtService.generateAccessToken(staff),
                jwtService.generateRefreshToken(staff),
                "Bearer",
                jwtService.getAccessTokenExpirationSeconds(),
                staff.getId(),
                staff.getFullName(),
                staff.getEmail(),
                staff.getRole()
        );
    }
}
