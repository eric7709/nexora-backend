package com.app.production.auth.services;

import com.app.production.staff.Staff;
import com.app.production.staff.StaffRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
@Service
@RequiredArgsConstructor
public class StaffUserDetailsService implements UserDetailsService {
    private final StaffRepository staffRepository;
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Staff staff = staffRepository.findByEmailIgnoreCase(email)
        .orElseThrow(() -> new UsernameNotFoundException("Staff account not found"));
        return User.withUsername(staff.getEmail())
        .password(staff.getPassword())
        .roles(staff.getRole().name())
        .disabled(!staff.isActive())
        .build();
    }
}
