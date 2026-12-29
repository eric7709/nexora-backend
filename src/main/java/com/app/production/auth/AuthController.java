package com.app.production.auth;

import com.app.production.auth.dto.AuthResponse;
import com.app.production.auth.dto.LoginRequest;
import com.app.production.auth.dto.RefreshTokenRequest;
import com.app.production.auth.dto.StaffProfileResponse;
import com.app.production.auth.dto.StaffRegistrationRequest;
import com.app.production.auth.services.GetCurrentStaff;
import com.app.production.auth.services.Login;
import com.app.production.auth.services.Refresh;
import com.app.production.auth.services.RegisterStaff;
import jakarta.validation.Valid;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final Login login;
    private final Refresh refresh;
    private final GetCurrentStaff getCurrentStaff;
    private final RegisterStaff registerStaff;

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return login.execute(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return refresh.execute(request);
    }

    @GetMapping("/me")
    public StaffProfileResponse getCurrentStaff(Principal principal) {
        return getCurrentStaff.execute(principal.getName());
    }

    private final com.app.production.auth.services.ChangePassword changePassword;

    @PostMapping("/change-password")
    public void changePassword(@Valid @RequestBody com.app.production.auth.dto.ChangePasswordRequest request,
                               Principal principal) {
        changePassword.execute(principal.getName(), request);
    }

    @PostMapping("/staff")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registerStaff(@Valid @RequestBody StaffRegistrationRequest request) {
        return registerStaff.execute(request);
    }
}
