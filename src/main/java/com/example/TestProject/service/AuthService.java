package com.example.TestProject.service;

import com.example.TestProject.dto.auth.AuthResponse;
import com.example.TestProject.dto.auth.LoginRequest;
import com.example.TestProject.dto.auth.RegisterRequest;
import com.example.TestProject.exception.DuplicateResourceException;
import com.example.TestProject.mapper.PlatformMapper;
import com.example.TestProject.model.AppUser;
import com.example.TestProject.model.enums.UserRole;
import com.example.TestProject.repository.AppUserRepository;
import com.example.TestProject.security.AppUserPrincipal;
import com.example.TestProject.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final PlatformMapper platformMapper;

    public AuthService(AuthenticationManager authenticationManager,
                       AppUserRepository appUserRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       PlatformMapper platformMapper) {
        this.authenticationManager = authenticationManager;
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.platformMapper = platformMapper;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().toLowerCase();
        if (appUserRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Пользователь с таким email уже существует");
        }

        UserRole requestedRole = UserRole.valueOf(request.role());

        AppUser user = new AppUser();
        user.setFullName(request.fullName());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(requestedRole);
        user.setEnabled(true);

        AppUser savedUser = appUserRepository.save(user);
        AppUserPrincipal principal = AppUserPrincipal.from(savedUser);

        return new AuthResponse(
                jwtService.generateToken(principal),
                jwtService.getExpirationMillis(),
                platformMapper.toUserSummary(savedUser)
        );
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email().toLowerCase(), request.password())
            );
        } catch (BadCredentialsException exception) {
            throw new BadCredentialsException("Неверный email или пароль");
        }

        AppUserPrincipal principal = (AppUserPrincipal) authentication.getPrincipal();
        return new AuthResponse(
                jwtService.generateToken(principal),
                jwtService.getExpirationMillis(),
                platformMapper.toUserSummary(appUserRepository.findById(principal.getId()).orElseThrow())
        );
    }
}
