package com.app.production.auth.services;

import com.app.production.auth.dto.AuthResponse;
import com.app.production.auth.dto.RefreshTokenRequest;
import com.app.production.common.BadRequestException;
import com.app.production.staff.Staff;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class Refresh {

    private final JwtService jwtService;
    private final FindActiveStaff findActiveStaff;
    private final CreateAuthResponse createAuthResponse;

    public AuthResponse execute(RefreshTokenRequest request) {
        String refreshToken = request.refreshToken();

        if (!jwtService.isValidRefreshToken(refreshToken)) {
            throw new BadRequestException("Refresh token is invalid or expired");
        }

        String email = jwtService.extractEmail(refreshToken);
        Staff staff = findActiveStaff.execute(email);

        return createAuthResponse.execute(staff);
    }
}
