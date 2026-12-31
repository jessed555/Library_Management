package org.example.library_management.Service;

import org.example.library_management.Config.Role;
import org.example.library_management.DTO.LoginRequestDTO;
import org.example.library_management.DTO.LoginResponseDTO;
import org.example.library_management.DTO.RegisterRequestDTO;
import org.example.library_management.Entity.User;
import org.example.library_management.Exception.DuplicateEmailException;
import org.example.library_management.Repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private JwtService jwtService;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private AuthenticationService authenticationService;

    private User savedUser() {
        User user = new User();
        user.setId(1L);
        user.setEmail("user@test.com");
        user.setPassword("stored-hash");
        user.setRole(Role.USER);
        return user;
    }

    @Test
    void register_savesUserWithHashedPasswordAndLowercaseEmail() {
        when(passwordEncoder.encode("password1")).thenReturn("hashed");
        when(jwtService.generateToken(any(User.class))).thenReturn("token");

        LoginResponseDTO response = authenticationService.register(
                new RegisterRequestDTO("Test User", "User@Test.COM", "password1"));

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(saved.capture());
        assertEquals("Test User", saved.getValue().getName());
        assertEquals("user@test.com", saved.getValue().getEmail());
        assertEquals("hashed", saved.getValue().getPassword());
        assertNotNull(saved.getValue().getCreatedAt());
        assertEquals("token", response.getToken());
        assertEquals("Bearer", response.getTokenType());
    }

    @Test
    void register_alwaysCreatesNormalUserNeverAdmin() {
        authenticationService.register(new RegisterRequestDTO("Test User", "user@test.com", "password1"));

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(saved.capture());
        assertEquals(Role.USER, saved.getValue().getRole());
    }

    @Test
    void register_emailTakenInDifferentCase_throwsAndSavesNothing() {
        when(userRepository.existsByEmail("user@test.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> authenticationService.register(
                new RegisterRequestDTO("Test User", "USER@test.com", "password1")));

        verify(userRepository, never()).save(any());
        verifyNoInteractions(jwtService);
    }

    @Test
    void login_correctPassword_returnsToken() {
        User user = savedUser();
        when(userRepository.findByEmail("user@test.com")).thenReturn(user);
        when(passwordEncoder.matches("password1", "stored-hash")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("token");

        LoginResponseDTO response = authenticationService.login(new LoginRequestDTO("USER@test.com", "password1"));

        assertEquals("token", response.getToken());
        assertEquals("Bearer", response.getTokenType());
    }

    @Test
    void login_wrongPasswordAndUnknownEmail_giveTheSameMessage() {
        when(userRepository.findByEmail("user@test.com")).thenReturn(savedUser());
        when(userRepository.findByEmail("nobody@test.com")).thenReturn(null);
        when(passwordEncoder.matches("wrong", "stored-hash")).thenReturn(false);

        var wrongPassword = assertThrows(BadCredentialsException.class,
                () -> authenticationService.login(new LoginRequestDTO("user@test.com", "wrong")));
        var unknownEmail = assertThrows(BadCredentialsException.class,
                () -> authenticationService.login(new LoginRequestDTO("nobody@test.com", "wrong")));

        // A different message would tell an attacker which emails have accounts
        assertEquals(wrongPassword.getMessage(), unknownEmail.getMessage());
        verifyNoInteractions(jwtService);
    }
}
