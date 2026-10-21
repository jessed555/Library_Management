package org.example.library_management.Service;


import org.example.library_management.Config.Role;
import org.example.library_management.DTO.LoginRequestDTO;
import org.example.library_management.DTO.LoginResponseDTO;
import org.example.library_management.DTO.RegisterRequestDTO;
import org.example.library_management.Entity.User;
import org.example.library_management.Exception.DuplicateEmailException;
import org.example.library_management.Exception.UserNotFoundException;
import org.example.library_management.Repository.UserRepository;


import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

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
        String token = jwtService.generateToken(user);
        return new LoginResponseDTO(token,"Bearer");
    }
    @Transactional
    public LoginResponseDTO register(RegisterRequestDTO registerRequestDTO) {
        if(userRepository.existsByEmail(registerRequestDTO.getEmail()))throw new DuplicateEmailException(registerRequestDTO.getEmail());
        User user = new User();
        user.setCreatedAt(LocalDateTime.now());
        user.setName(registerRequestDTO.getName());
        user.setEmail(registerRequestDTO.getEmail());
        user.setRole(Role.USER);
        String hashedPassword = passwordEncoder.encode(registerRequestDTO.getPassword());
        user.setPassword(hashedPassword);
        userRepository.save(user);
        return mapUserToLoginResponseDTO(user);
    }
    @Transactional(readOnly = true)
    public LoginResponseDTO login(LoginRequestDTO loginRequestDTO){

        User user = userRepository.findByEmail(loginRequestDTO.getEmail());
        if(user == null)throw new BadCredentialsException("invalid email or password");
        boolean matches = passwordEncoder.matches(
                loginRequestDTO.getPassword(),
                user.getPassword()
        );
        if(!matches) throw new BadCredentialsException("invalid email or password");
        return mapUserToLoginResponseDTO(user);
    }
}
