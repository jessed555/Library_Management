package org.example.library_management.Controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.library_management.DTO.LoginRequestDTO;
import org.example.library_management.DTO.LoginResponseDTO;
import org.example.library_management.DTO.RegisterRequestDTO;
import org.example.library_management.Service.AuthenticationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthenticationController {
    private final AuthenticationService authenticationService;

    public AuthenticationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/register")
    public ResponseEntity<LoginResponseDTO> register(@Valid @RequestBody RegisterRequestDTO registerRequestDTO){
        log.debug("Auth register request received email={}", registerRequestDTO.getEmail());

        LoginResponseDTO response = authenticationService.register(registerRequestDTO);

        log.debug("Auth register request completed successfully email={}", registerRequestDTO.getEmail());
        return ResponseEntity.status(201).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginRequestDTO){
        log.debug("Auth login request received email={}", loginRequestDTO.getEmail());

        LoginResponseDTO response = authenticationService.login(loginRequestDTO);

        log.debug("Auth login request completed successfully email={}", loginRequestDTO.getEmail());
        return ResponseEntity.ok().body(response);
    }
}