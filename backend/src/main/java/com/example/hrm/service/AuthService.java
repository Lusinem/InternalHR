package com.example.hrm.service;

import com.example.hrm.domain.AppUser;
import com.example.hrm.dto.AuthDtos;
import com.example.hrm.exception.ResourceNotFoundException;
import com.example.hrm.repository.AppUserRepository;
import com.example.hrm.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final AppUserRepository userRepository;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager, AppUserRepository userRepository, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        AppUser user = userRepository.findByUsernameIgnoreCase(request.username())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return new AuthDtos.AuthResponse(jwtService.generateToken(user), toSummary(user));
    }

    @Transactional(readOnly = true)
    public AuthDtos.UserSummary me(AppUser user) {
        return toSummary(user);
    }

    private AuthDtos.UserSummary toSummary(AppUser user) {
        return new AuthDtos.UserSummary(
            user.getId(),
            user.getUsername(),
            user.getDisplayName(),
            user.getEmail(),
            user.getEmployee() == null ? null : user.getEmployee().getId(),
            user.getRoles()
        );
    }
}
