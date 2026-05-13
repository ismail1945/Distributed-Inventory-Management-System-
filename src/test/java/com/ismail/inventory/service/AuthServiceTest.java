package com.ismail.inventory.service;

import com.ismail.inventory.dto.RegisterRequest;
import com.ismail.inventory.entity.AppUser;
import com.ismail.inventory.entity.Role;
import com.ismail.inventory.exception.BadRequestException;
import com.ismail.inventory.repository.AppUserRepository;
import com.ismail.inventory.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerShouldRejectPrivilegedRoleAssignment() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("adminish");
        request.setEmail("adminish@example.com");
        request.setPassword("password123");
        request.setRole(Role.ADMIN);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("USER role");
    }

    @Test
    void registerShouldCreateUserAndReturnJwt() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("newuser");
        request.setEmail("newuser@example.com");
        request.setPassword("password123");
        request.setRole(Role.USER);

        AppUser saved = new AppUser();
        saved.setUsername("newuser");
        saved.setRole(Role.USER);

        when(appUserRepository.save(any(AppUser.class))).thenReturn(saved);
        when(passwordEncoder.encode("password123")).thenReturn("encoded");
        when(jwtService.generateToken(saved)).thenReturn("jwt-token");

        assertThat(authService.register(request).getToken()).isEqualTo("jwt-token");
    }
}
