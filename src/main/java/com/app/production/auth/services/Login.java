package com.app.production.auth.services;

import com.app.production.auth.dto.AuthResponse;
import com.app.production.auth.dto.LoginRequest;
import com.app.production.staff.Staff;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class Login {

    private final AuthenticationManager authenticationManager;
    private final FindActiveStaff findActiveStaff;
    private final CreateAuthResponse createAuthResponse;

    public AuthResponse execute(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password())
        );

        Staff staff = findActiveStaff.execute(email);
        return createAuthResponse.execute(staff);
    }
}
