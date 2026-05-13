package com.ismail.inventory.service;

import com.ismail.inventory.dto.AuthRequest;
import com.ismail.inventory.dto.AuthResponse;
import com.ismail.inventory.dto.RegisterRequest;
import com.ismail.inventory.entity.AppUser;
import com.ismail.inventory.entity.Role;
import com.ismail.inventory.exception.BadRequestException;
import com.ismail.inventory.repository.AppUserRepository;
import com.ismail.inventory.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest request) {
        if (appUserRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username already exists");
        }
        if (appUserRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already exists");
        }

        AppUser user = new AppUser();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        Role requestedRole = request.getRole();
        if (requestedRole != null && requestedRole != Role.USER) {
            throw new BadRequestException("Self-registration only supports USER role");
        }
        user.setRole(Role.USER);

        AppUser saved = appUserRepository.save(user);
        String token = jwtService.generateToken(saved);
        return new AuthResponse(token);
    }

    public AuthResponse authenticate(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        AppUser user = appUserRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadRequestException("User does not exist"));
        return new AuthResponse(jwtService.generateToken(user));
    }
}
