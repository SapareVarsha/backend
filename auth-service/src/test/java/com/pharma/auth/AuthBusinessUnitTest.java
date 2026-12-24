package com.pharma.auth;

import com.pharma.auth.dto.LoginRequest;
import com.pharma.auth.dto.LoginResponse;
import com.pharma.auth.dto.RegisterRequest;
import com.pharma.auth.model.User;
import com.pharma.auth.repository.UserRepository;
import com.pharma.auth.security.JwtUtil;
import com.pharma.auth.service.AuthService;
import com.pharma.auth.controller.AuthController;
import com.pharma.auth.config.GlobalExceptionHandler;
import com.pharma.auth.config.SecurityConfig;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthBusinessUnitTest {

    private UserRepository repository;
    private PasswordEncoder encoder;
    private JwtUtil jwt;
    private AuthService service;
    private User user;
    private LoginRequest login;
    private RegisterRequest registration;

    @BeforeEach
    void setUp() {
        repository = mock(UserRepository.class);
        encoder = mock(PasswordEncoder.class);
        jwt = mock(JwtUtil.class);

        service = new AuthService(repository, encoder, jwt);

        user = new User();
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPassword("encoded-password");
        user.setRole(User.Role.VIEWER);

        login = new LoginRequest();
        login.setUsername("testuser");
        login.setPassword("test-password");

        registration = new RegisterRequest();
        registration.setUsername("testuser");
        registration.setEmail("test@example.com");
        registration.setPassword("test-password");
    }

    @Test
    void successfulLogin() {
        when(repository.findByUsername("testuser"))
            .thenReturn(Optional.of(user));

        when(encoder.matches("test-password", "encoded-password"))
            .thenReturn(true);

        when(jwt.generateToken("testuser", "VIEWER"))
            .thenReturn("test-token");

        when(jwt.getExpirationMs()).thenReturn(86400000L);

        LoginResponse response = service.login(login);

        assertThat(response.getToken()).isEqualTo("test-token");
        assertThat(response.getUsername()).isEqualTo("testuser");
        assertThat(response.getRole()).isEqualTo("VIEWER");
        assertThat(response.getTokenType()).isEqualTo("Bearer");
        assertThat(response.getExpiresIn()).isEqualTo(86400000L);
    }

    @Test
    void rejectsUnknownUsername() {
        when(repository.findByUsername("testuser"))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(login))
            .isInstanceOf(BadCredentialsException.class);

        verifyNoInteractions(jwt);
    }

    @Test
    void rejectsIncorrectPassword() {
        when(repository.findByUsername("testuser"))
            .thenReturn(Optional.of(user));

        when(encoder.matches("test-password", "encoded-password"))
            .thenReturn(false);

        assertThatThrownBy(() -> service.login(login))
            .isInstanceOf(BadCredentialsException.class);

        verifyNoInteractions(jwt);
    }

    @Test
    void successfullyRegistersUser() {
        when(encoder.encode("test-password"))
            .thenReturn("encoded-password");

        when(repository.save(any(User.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        User result = service.register(registration);

        assertThat(result.getUsername()).isEqualTo("testuser");
        assertThat(result.getEmail()).isEqualTo("test@example.com");
        assertThat(result.getPassword()).isEqualTo("encoded-password");
        assertThat(result.getRole()).isEqualTo(User.Role.VIEWER);

        verify(repository).save(any(User.class));
    }

    @Test
    void rejectsDuplicateUsername() {
        when(repository.existsByUsername("testuser"))
            .thenReturn(true);

        assertThatThrownBy(() -> service.register(registration))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Username already taken");

        verify(repository, never()).save(any());
    }

    @Test
    void rejectsDuplicateEmail() {
        when(repository.existsByEmail("test@example.com"))
            .thenReturn(true);

        assertThatThrownBy(() -> service.register(registration))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Email already registered");

        verify(repository, never()).save(any());
    }

    @Test
    void validatesToken() {
        when(jwt.validateToken("valid-token")).thenReturn(true);

        assertThat(service.validateToken("valid-token")).isTrue();
    }

    @Test
    void rejectsInvalidToken() {
        when(jwt.validateToken("invalid-token")).thenReturn(false);

        assertThat(service.validateToken("invalid-token")).isFalse();
    }

    @Test
    void controllerReturnsLoginResponse() {
        AuthService mockedService = mock(AuthService.class);

        LoginResponse expected =
            new LoginResponse("token", "testuser", "VIEWER", 1000L);

        when(mockedService.login(login)).thenReturn(expected);

        AuthController controller = new AuthController(mockedService);

        assertThat(controller.login(login).getBody())
            .isSameAs(expected);
    }

    @Test
    void controllerRegistersUser() {
        AuthService mockedService = mock(AuthService.class);

        when(mockedService.register(registration)).thenReturn(user);

        AuthController controller = new AuthController(mockedService);

        assertThat(controller.register(registration).getBody())
            .isSameAs(user);
    }

    @Test
    void controllerValidatesToken() {
        AuthService mockedService = mock(AuthService.class);

        when(mockedService.validateToken("token")).thenReturn(true);

        AuthController controller = new AuthController(mockedService);

        assertThat(controller.validate("token").getBody())
            .containsEntry("valid", true);
    }

    @Test
    void controllerHealthReturnsUp() {
        AuthController controller = new AuthController(service);

        assertThat(controller.health().getBody())
            .containsEntry("status", "UP")
            .containsEntry("service", "auth-service");
    }

    @Test
    void handlesBadCredentialsException() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        assertThat(handler.handleBadCredentials(
            new BadCredentialsException("Invalid credentials")))
            .containsEntry("message", "Invalid username or password");
    }

    @Test
    void handlesIllegalArgumentException() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        assertThat(handler.handleIllegalArgument(
            new IllegalArgumentException("Duplicate user")))
            .containsEntry("message", "Duplicate user");
    }

    @Test
    void passwordEncoderHashesPasswords() {
        PasswordEncoder passwordEncoder =
            new SecurityConfig().passwordEncoder();

        String encoded = passwordEncoder.encode("test-password");

        assertThat(encoded).isNotEqualTo("test-password");

        assertThat(passwordEncoder.matches(
            "test-password", encoded)).isTrue();

        assertThat(passwordEncoder.matches(
            "wrong-password", encoded)).isFalse();
    }

    @Test
    void corsConfigurationIsRegistered() {
        MockHttpServletRequest request =
            new MockHttpServletRequest("GET", "/api/auth/health");

        assertThat(new SecurityConfig()
            .corsConfigurationSource()
            .getCorsConfiguration(request))
            .isNotNull();
    }

    @Test
    void rejectsMalformedJwt() {
        JwtUtil util = new JwtUtil();

        ReflectionTestUtils.setField(util, "jwtSecret",
            "test-secret-key-must-be-32-characters-long");

        ReflectionTestUtils.setField(util, "jwtExpirationMs", 86400000L);

        assertThat(util.validateToken("invalid-jwt")).isFalse();
        assertThat(util.validateToken("")).isFalse();
    }

    @Test
    void rejectsExpiredJwt() {
        JwtUtil util = new JwtUtil();

        ReflectionTestUtils.setField(util, "jwtSecret",
            "test-secret-key-must-be-32-characters-long");

        ReflectionTestUtils.setField(util, "jwtExpirationMs", 86400000L);

        javax.crypto.SecretKey key = new javax.crypto.spec.SecretKeySpec(
            "test-secret-key-must-be-32-characters-long".getBytes(),
            "HmacSHA256");

        java.time.Instant now = java.time.Instant.now();

        org.springframework.security.oauth2.jwt.JwtClaimsSet claims =
            org.springframework.security.oauth2.jwt.JwtClaimsSet.builder()
                .subject("testuser")
                .claim("role", "VIEWER")
                .issuedAt(now.minusSeconds(120))
                .expiresAt(now.minusSeconds(60))
                .build();

        org.springframework.security.oauth2.jwt.NimbusJwtEncoder encoder =
            new org.springframework.security.oauth2.jwt.NimbusJwtEncoder(
                new com.nimbusds.jose.jwk.source.ImmutableSecret<>(key));

        org.springframework.security.oauth2.jwt.JwsHeader header =
            org.springframework.security.oauth2.jwt.JwsHeader.with(
                org.springframework.security.oauth2.jose.jws.MacAlgorithm.HS256)
                .build();

        String token = encoder.encode(
            org.springframework.security.oauth2.jwt.JwtEncoderParameters
                .from(header, claims)).getTokenValue();

        assertThat(util.validateToken(token)).isFalse();
    }
}
