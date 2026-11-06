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
        log.debug("Generating login response token for userId={}, email={}", user.getId(), user.getEmail());
        String token = jwtService.generateToken(user);
        return new LoginResponseDTO(token,"Bearer");
    }

    @Transactional
    public LoginResponseDTO register(RegisterRequestDTO registerRequestDTO) {
        log.debug("Register attempt email={}", registerRequestDTO.getEmail());

        if (userRepository.existsByEmail(registerRequestDTO.getEmail())) {
            log.warn("Register rejected: duplicate email={}", registerRequestDTO.getEmail());
            throw new DuplicateEmailException(registerRequestDTO.getEmail());
        }

        User user = new User();
        user.setCreatedAt(LocalDateTime.now());
        user.setName(registerRequestDTO.getName());
        user.setEmail(registerRequestDTO.getEmail());
        user.setRole(Role.USER);

        log.debug("Encoding password for new user email={}", registerRequestDTO.getEmail());
        String hashedPassword = passwordEncoder.encode(registerRequestDTO.getPassword());
        user.setPassword(hashedPassword);

        userRepository.save(user);
        log.debug("User persisted successfully userId={}, email={}", user.getId(), user.getEmail());

        return mapUserToLoginResponseDTO(user);
    }

    @Transactional(readOnly = true)
    public LoginResponseDTO login(LoginRequestDTO loginRequestDTO){
        log.debug("Login attempt email={}", loginRequestDTO.getEmail());

        User user = userRepository.findByEmail(loginRequestDTO.getEmail());
        if (user == null) {
            log.warn("Login failed: user not found email={}", loginRequestDTO.getEmail());
            throw new BadCredentialsException("invalid email or password");
        }

        log.debug("Verifying password for userId={}, email={}", user.getId(), user.getEmail());
        boolean matches = passwordEncoder.matches(
                loginRequestDTO.getPassword(),
                user.getPassword()
        );

        if (!matches) {
            log.warn("Login failed: bad credentials userId={}, email={}", user.getId(), user.getEmail());
            throw new BadCredentialsException("invalid email or password");
        }

        log.debug("Login successful userId={}, email={}", user.getId(), user.getEmail());
        return mapUserToLoginResponseDTO(user);
    }
}