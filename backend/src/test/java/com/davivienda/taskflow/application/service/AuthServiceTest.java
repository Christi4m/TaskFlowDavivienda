package com.davivienda.taskflow.application.service;

import com.davivienda.taskflow.application.dto.request.LoginRequest;
import com.davivienda.taskflow.application.dto.request.RefreshTokenRequest;
import com.davivienda.taskflow.application.dto.request.RegisterRequest;
import com.davivienda.taskflow.application.dto.response.AuthResponse;
import com.davivienda.taskflow.domain.enums.GlobalRole;
import com.davivienda.taskflow.domain.exception.DuplicateResourceException;
import com.davivienda.taskflow.domain.exception.UnauthorizedException;
import com.davivienda.taskflow.domain.model.RefreshToken;
import com.davivienda.taskflow.domain.model.User;
import com.davivienda.taskflow.domain.port.out.RefreshTokenRepositoryPort;
import com.davivienda.taskflow.domain.port.out.UserRepositoryPort;
import com.davivienda.taskflow.infrastructure.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Unit Tests")
class AuthServiceTest {

    @Mock
    private UserRepositoryPort userRepository;

    @Mock
    private RefreshTokenRepositoryPort refreshTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private UserDetails userDetails;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private RefreshTokenRequest refreshTokenRequest;
    private User testUser;
    private RefreshToken testRefreshToken;
    private String testAccessToken;
    private String testRefreshTokenString;

    @BeforeEach
    void setUp() {
        // Set refresh token expiration (30 days in milliseconds)
        ReflectionTestUtils.setField(authService, "refreshTokenExpiration", 2592000000L);

        registerRequest = RegisterRequest.builder()
                .email("test@taskflow.com")
                .password("Test1234!")
                .firstName("Test")
                .lastName("User")
                .build();

        loginRequest = LoginRequest.builder()
                .email("test@taskflow.com")
                .password("Test1234!")
                .build();

        testRefreshTokenString = UUID.randomUUID().toString();
        refreshTokenRequest = RefreshTokenRequest.builder()
                .refreshToken(testRefreshTokenString)
                .build();

        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("test@taskflow.com")
                .password("encodedPassword")
                .firstName("Test")
                .lastName("User")
                .role(GlobalRole.MEMBER)
                .active(true)
                .createdAt(LocalDateTime.now())
                .build();

        testRefreshToken = RefreshToken.builder()
                .id(UUID.randomUUID())
                .token(testRefreshTokenString)
                .userId(testUser.getId())
                .expiresAt(LocalDateTime.now().plusDays(30))
                .revoked(false)
                .createdAt(LocalDateTime.now())
                .build();

        testAccessToken = "eyJhbGciOiJIUzUxMiJ9.test.token";
    }

    @Nested
    @DisplayName("Registration Tests")
    class RegistrationTests {

        @Test
        @DisplayName("Should successfully register new user")
        void shouldRegisterNewUserSuccessfully() {
            // Given
            when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
            when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("encodedPassword");
            when(userRepository.save(any(User.class))).thenReturn(testUser);
            when(userDetailsService.loadUserByUsername(testUser.getEmail())).thenReturn(userDetails);
            when(jwtService.generateAccessToken(userDetails)).thenReturn(testAccessToken);
            when(refreshTokenRepository.save(any(RefreshToken.class))).thenReturn(testRefreshToken);

            // When
            AuthResponse response = authService.register(registerRequest);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getAccessToken()).isEqualTo(testAccessToken);
            assertThat(response.getRefreshToken()).isNotNull();
            assertThat(response.getTokenType()).isEqualTo("Bearer");
            assertThat(response.getUser()).isNotNull();
            assertThat(response.getUser().getEmail()).isEqualTo(testUser.getEmail());

            verify(userRepository).existsByEmail(registerRequest.getEmail());
            verify(passwordEncoder).encode(registerRequest.getPassword());
            verify(userRepository).save(any(User.class));
            verify(jwtService).generateAccessToken(userDetails);
            verify(refreshTokenRepository).save(any(RefreshToken.class));
        }

        @Test
        @DisplayName("Should throw DuplicateResourceException when email exists")
        void shouldThrowExceptionWhenEmailExists() {
            // Given
            when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(true);

            // When & Then
            assertThatThrownBy(() -> authService.register(registerRequest))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessage("Email already registered");

            verify(userRepository).existsByEmail(registerRequest.getEmail());
            verify(userRepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("Should encode password before saving user")
        void shouldEncodePasswordBeforeSaving() {
            // Given
            when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
            when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("encodedPassword");
            when(userRepository.save(any(User.class))).thenReturn(testUser);
            when(userDetailsService.loadUserByUsername(testUser.getEmail())).thenReturn(userDetails);
            when(jwtService.generateAccessToken(userDetails)).thenReturn(testAccessToken);
            when(refreshTokenRepository.save(any(RefreshToken.class))).thenReturn(testRefreshToken);

            // When
            authService.register(registerRequest);

            // Then
            verify(passwordEncoder).encode(registerRequest.getPassword());
        }

        @Test
        @DisplayName("Should set default role to MEMBER")
        void shouldSetDefaultRoleToMember() {
            // Given
            when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
            when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("encodedPassword");
            when(userRepository.save(argThat(user -> user.getRole() == GlobalRole.MEMBER))).thenReturn(testUser);
            when(userDetailsService.loadUserByUsername(testUser.getEmail())).thenReturn(userDetails);
            when(jwtService.generateAccessToken(userDetails)).thenReturn(testAccessToken);
            when(refreshTokenRepository.save(any(RefreshToken.class))).thenReturn(testRefreshToken);

            // When
            authService.register(registerRequest);

            // Then
            verify(userRepository).save(argThat(user -> user.getRole() == GlobalRole.MEMBER));
        }
    }

    @Nested
    @DisplayName("Login Tests")
    class LoginTests {

        @Test
        @DisplayName("Should successfully login with valid credentials")
        void shouldLoginSuccessfully() {
            // Given
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(null);
            when(userRepository.findByEmail(loginRequest.getEmail())).thenReturn(Optional.of(testUser));
            when(userDetailsService.loadUserByUsername(testUser.getEmail())).thenReturn(userDetails);
            when(jwtService.generateAccessToken(userDetails)).thenReturn(testAccessToken);
            when(refreshTokenRepository.findByUserId(testUser.getId())).thenReturn(Optional.empty());
            when(refreshTokenRepository.save(any(RefreshToken.class))).thenReturn(testRefreshToken);

            // When
            AuthResponse response = authService.login(loginRequest);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getAccessToken()).isEqualTo(testAccessToken);
            assertThat(response.getRefreshToken()).isNotNull();
            assertThat(response.getUser().getEmail()).isEqualTo(testUser.getEmail());

            verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
            verify(userRepository).findByEmail(loginRequest.getEmail());
            verify(jwtService).generateAccessToken(userDetails);
        }

        @Test
        @DisplayName("Should delete old refresh token on login")
        void shouldDeleteOldRefreshTokenOnLogin() {
            // Given
            RefreshToken oldToken = RefreshToken.builder()
                    .id(UUID.randomUUID())
                    .token("old-token")
                    .userId(testUser.getId())
                    .expiresAt(LocalDateTime.now().plusDays(30))
                    .revoked(false)
                    .createdAt(LocalDateTime.now())
                    .build();

            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(null);
            when(userRepository.findByEmail(loginRequest.getEmail())).thenReturn(Optional.of(testUser));
            when(userDetailsService.loadUserByUsername(testUser.getEmail())).thenReturn(userDetails);
            when(jwtService.generateAccessToken(userDetails)).thenReturn(testAccessToken);
            when(refreshTokenRepository.findByUserId(testUser.getId())).thenReturn(Optional.of(oldToken));
            when(refreshTokenRepository.save(any(RefreshToken.class))).thenReturn(testRefreshToken);

            // When
            authService.login(loginRequest);

            // Then
            verify(refreshTokenRepository).findByUserId(testUser.getId());
            verify(refreshTokenRepository).deleteByUserId(testUser.getId());
        }

        @Test
        @DisplayName("Should throw UnauthorizedException when user not found")
        void shouldThrowExceptionWhenUserNotFound() {
            // Given
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(null);
            when(userRepository.findByEmail(loginRequest.getEmail())).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> authService.login(loginRequest))
                    .isInstanceOf(UnauthorizedException.class)
                    .hasMessage("Invalid credentials");

            verify(userRepository).findByEmail(loginRequest.getEmail());
            verify(jwtService, never()).generateAccessToken(any());
        }

        @Test
        @DisplayName("Should throw UnauthorizedException when account is inactive")
        void shouldThrowExceptionWhenAccountInactive() {
            // Given
            User inactiveUser = User.builder()
                    .id(UUID.randomUUID())
                    .email("test@taskflow.com")
                    .password("encodedPassword")
                    .firstName("Test")
                    .lastName("User")
                    .role(GlobalRole.MEMBER)
                    .active(false)
                    .createdAt(LocalDateTime.now())
                    .build();

            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(null);
            when(userRepository.findByEmail(loginRequest.getEmail())).thenReturn(Optional.of(inactiveUser));

            // When & Then
            assertThatThrownBy(() -> authService.login(loginRequest))
                    .isInstanceOf(UnauthorizedException.class)
                    .hasMessage("Account is inactive");

            verify(jwtService, never()).generateAccessToken(any());
        }
    }

    @Nested
    @DisplayName("Refresh Token Tests")
    class RefreshTokenTests {

        @Test
        @DisplayName("Should successfully refresh tokens")
        void shouldRefreshTokensSuccessfully() {
            // Given
            when(refreshTokenRepository.findByToken(testRefreshTokenString))
                    .thenReturn(Optional.of(testRefreshToken));
            when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
            when(userDetailsService.loadUserByUsername(testUser.getEmail())).thenReturn(userDetails);
            when(jwtService.generateAccessToken(userDetails)).thenReturn(testAccessToken);
            when(refreshTokenRepository.save(any(RefreshToken.class))).thenReturn(testRefreshToken);

            // When
            AuthResponse response = authService.refreshToken(refreshTokenRequest);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getAccessToken()).isEqualTo(testAccessToken);
            assertThat(response.getRefreshToken()).isNotNull();

            verify(refreshTokenRepository).findByToken(testRefreshTokenString);
            verify(userRepository).findById(testUser.getId());
            verify(jwtService).generateAccessToken(userDetails);
        }

        @Test
        @DisplayName("Should rotate refresh token")
        void shouldRotateRefreshToken() {
            // Given
            when(refreshTokenRepository.findByToken(testRefreshTokenString))
                    .thenReturn(Optional.of(testRefreshToken));
            when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
            when(userDetailsService.loadUserByUsername(testUser.getEmail())).thenReturn(userDetails);
            when(jwtService.generateAccessToken(userDetails)).thenReturn(testAccessToken);
            when(refreshTokenRepository.save(any(RefreshToken.class))).thenReturn(testRefreshToken);

            // When
            authService.refreshToken(refreshTokenRequest);

            // Then
            verify(refreshTokenRepository).deleteByUserId(testUser.getId());
            verify(refreshTokenRepository).save(any(RefreshToken.class));
        }

        @Test
        @DisplayName("Should throw UnauthorizedException when refresh token not found")
        void shouldThrowExceptionWhenTokenNotFound() {
            // Given
            when(refreshTokenRepository.findByToken(testRefreshTokenString)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> authService.refreshToken(refreshTokenRequest))
                    .isInstanceOf(UnauthorizedException.class)
                    .hasMessage("Invalid refresh token");

            verify(refreshTokenRepository).findByToken(testRefreshTokenString);
            verify(userRepository, never()).findById(any());
        }

        @Test
        @DisplayName("Should throw UnauthorizedException when token is revoked")
        void shouldThrowExceptionWhenTokenRevoked() {
            // Given
            RefreshToken revokedToken = RefreshToken.builder()
                    .id(UUID.randomUUID())
                    .token(testRefreshTokenString)
                    .userId(testUser.getId())
                    .expiresAt(LocalDateTime.now().plusDays(30))
                    .revoked(true)
                    .createdAt(LocalDateTime.now())
                    .build();

            when(refreshTokenRepository.findByToken(testRefreshTokenString))
                    .thenReturn(Optional.of(revokedToken));

            // When & Then
            assertThatThrownBy(() -> authService.refreshToken(refreshTokenRequest))
                    .isInstanceOf(UnauthorizedException.class)
                    .hasMessage("Refresh token has been revoked");

            verify(refreshTokenRepository).findByToken(testRefreshTokenString);
            verify(userRepository, never()).findById(any());
        }

        @Test
        @DisplayName("Should throw UnauthorizedException when token is expired")
        void shouldThrowExceptionWhenTokenExpired() {
            // Given
            RefreshToken expiredToken = RefreshToken.builder()
                    .id(UUID.randomUUID())
                    .token(testRefreshTokenString)
                    .userId(testUser.getId())
                    .expiresAt(LocalDateTime.now().minusDays(1))
                    .revoked(false)
                    .createdAt(LocalDateTime.now())
                    .build();

            when(refreshTokenRepository.findByToken(testRefreshTokenString))
                    .thenReturn(Optional.of(expiredToken));

            // When & Then
            assertThatThrownBy(() -> authService.refreshToken(refreshTokenRequest))
                    .isInstanceOf(UnauthorizedException.class)
                    .hasMessage("Refresh token has expired");

            verify(refreshTokenRepository).findByToken(testRefreshTokenString);
            verify(userRepository, never()).findById(any());
        }

        @Test
        @DisplayName("Should throw UnauthorizedException when user not found")
        void shouldThrowExceptionWhenUserNotFoundForRefresh() {
            // Given
            when(refreshTokenRepository.findByToken(testRefreshTokenString))
                    .thenReturn(Optional.of(testRefreshToken));
            when(userRepository.findById(testUser.getId())).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> authService.refreshToken(refreshTokenRequest))
                    .isInstanceOf(UnauthorizedException.class)
                    .hasMessage("User not found");

            verify(refreshTokenRepository).findByToken(testRefreshTokenString);
            verify(userRepository).findById(testUser.getId());
            verify(jwtService, never()).generateAccessToken(any());
        }
    }

    @Nested
    @DisplayName("Logout Tests")
    class LogoutTests {

        @Test
        @DisplayName("Should successfully logout")
        void shouldLogoutSuccessfully() {
            // Given
            when(refreshTokenRepository.findByToken(testRefreshTokenString))
                    .thenReturn(Optional.of(testRefreshToken));

            // When
            authService.logout(testRefreshTokenString);

            // Then
            verify(refreshTokenRepository).findByToken(testRefreshTokenString);
            verify(refreshTokenRepository).deleteByUserId(testRefreshToken.getUserId());
        }

        @Test
        @DisplayName("Should throw UnauthorizedException when token not found on logout")
        void shouldThrowExceptionWhenTokenNotFoundOnLogout() {
            // Given
            when(refreshTokenRepository.findByToken(testRefreshTokenString)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> authService.logout(testRefreshTokenString))
                    .isInstanceOf(UnauthorizedException.class)
                    .hasMessage("Invalid refresh token");

            verify(refreshTokenRepository).findByToken(testRefreshTokenString);
            verify(refreshTokenRepository, never()).deleteByUserId(any());
        }
    }

    @Nested
    @DisplayName("Integration Scenarios")
    class IntegrationScenarios {

        @Test
        @DisplayName("Should handle complete registration and login flow")
        void shouldHandleCompleteRegistrationAndLoginFlow() {
            // Register
            when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
            when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("encodedPassword");
            when(userRepository.save(any(User.class))).thenReturn(testUser);
            when(userDetailsService.loadUserByUsername(testUser.getEmail())).thenReturn(userDetails);
            when(jwtService.generateAccessToken(userDetails)).thenReturn(testAccessToken);
            when(refreshTokenRepository.save(any(RefreshToken.class))).thenReturn(testRefreshToken);

            AuthResponse registerResponse = authService.register(registerRequest);
            assertThat(registerResponse).isNotNull();

            // Login with same credentials
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(null);
            when(userRepository.findByEmail(loginRequest.getEmail())).thenReturn(Optional.of(testUser));
            when(refreshTokenRepository.findByUserId(testUser.getId())).thenReturn(Optional.empty());

            AuthResponse loginResponse = authService.login(loginRequest);
            assertThat(loginResponse).isNotNull();
            assertThat(loginResponse.getAccessToken()).isEqualTo(testAccessToken);
        }

        @Test
        @DisplayName("Should handle refresh token rotation correctly")
        void shouldHandleRefreshTokenRotation() {
            // First refresh
            when(refreshTokenRepository.findByToken(testRefreshTokenString))
                    .thenReturn(Optional.of(testRefreshToken));
            when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
            when(userDetailsService.loadUserByUsername(testUser.getEmail())).thenReturn(userDetails);
            when(jwtService.generateAccessToken(userDetails)).thenReturn(testAccessToken);
            when(refreshTokenRepository.save(any(RefreshToken.class))).thenReturn(testRefreshToken);

            AuthResponse response = authService.refreshToken(refreshTokenRequest);

            // Verify old token was deleted and new one created
            verify(refreshTokenRepository).deleteByUserId(testUser.getId());
            verify(refreshTokenRepository).save(any(RefreshToken.class));
            assertThat(response.getRefreshToken()).isNotNull();
        }
    }
}
