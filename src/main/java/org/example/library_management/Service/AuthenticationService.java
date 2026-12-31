package org.example.library_management.Service;


import lombok.extern.slf4j.Slf4j;
import org.example.library_management.Config.Role;
import org.example.library_management.DTO.LoginRequestDTO;
import org.example.library_management.DTO.LoginResponseDTO;
import org.example.library_management.DTO.RegisterRequestDTO;
import org.example.library_management.Entity.User;
import org.example.library_management.Exception.DuplicateEmailException;
import org.example.library_management.Repository.UserRepository;


import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
public class AuthenticationService {
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthenticationService(UserRepository userRepository, JwtService jwtService, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    private LoginResponseDTO mapUserToLoginResponseDTO(User user){
        log.debug("Generating login response token for userId={}", user.getId());
        String token = jwtService.generateToken(user);
        return new LoginResponseDTO(token,"Bearer");
    }

    @Transactional
    public LoginResponseDTO register(RegisterRequestDTO registerRequestDTO) {
        if (userRepository.existsByEmail(User.normalizeEmail(registerRequestDTO.getEmail()))) {
            log.warn("Register rejected: email already in use");
            throw new DuplicateEmailException(registerRequestDTO.getEmail());
        }

        User user = new User();
        user.setCreatedAt(LocalDateTime.now());
        user.setName(registerRequestDTO.getName());
        user.setEmail(registerRequestDTO.getEmail());
        user.setRole(Role.USER);

        String hashedPassword = passwordEncoder.encode(registerRequestDTO.getPassword());
        user.setPassword(hashedPassword);

        userRepository.save(user);
        log.debug("User persisted successfully userId={}", user.getId());

        return mapUserToLoginResponseDTO(user);
    }

    @Transactional(readOnly = true)
    public LoginResponseDTO login(LoginRequestDTO loginRequestDTO){
        User user = userRepository.findByEmail(User.normalizeEmail(loginRequestDTO.getEmail()));
        if (user == null) {
            log.warn("Login failed: no account with that email");
            throw new BadCredentialsException("invalid email or password");
        }

        boolean matches = passwordEncoder.matches(
                loginRequestDTO.getPassword(),
                user.getPassword()
        );

        if (!matches) {
            log.warn("Login failed: wrong password for userId={}", user.getId());
            throw new BadCredentialsException("invalid email or password");
        }

        log.debug("Login successful userId={}", user.getId());
        return mapUserToLoginResponseDTO(user);
    }
}