package org.example.library_management.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.library_management.DTO.LoginRequestDTO;
import org.example.library_management.DTO.LoginResponseDTO;
import org.example.library_management.DTO.RegisterRequestDTO;
import org.example.library_management.Service.AuthenticationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Authentication", description = "Create an account and get a token")
@SecurityRequirements // no token needed here
@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthenticationController {
    private final AuthenticationService authenticationService;

    public AuthenticationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @Operation(summary = "Create an account", description = "Returns a token, so there is no need to log in afterwards. New accounts are always normal users.")
    @ApiResponse(responseCode = "201", description = "Account created")
    @ApiResponse(responseCode = "400", description = "Invalid name, email or password", content = @Content)
    @ApiResponse(responseCode = "409", description = "Email is already in use", content = @Content)
    @PostMapping("/register")
    public ResponseEntity<LoginResponseDTO> register(@Valid @RequestBody RegisterRequestDTO registerRequestDTO){
        log.debug("Auth register request received");

        LoginResponseDTO response = authenticationService.register(registerRequestDTO);

        log.debug("Auth register request completed successfully");
        return ResponseEntity.status(201).body(response);
    }

    @Operation(summary = "Log in")
    @ApiResponse(responseCode = "200", description = "Logged in")
    @ApiResponse(responseCode = "400", description = "Email or password is missing or invalid", content = @Content)
    @ApiResponse(responseCode = "401", description = "Wrong email or password", content = @Content)
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginRequestDTO){
        log.debug("Auth login request received");

        LoginResponseDTO response = authenticationService.login(loginRequestDTO);

        log.debug("Auth login request completed successfully");
        return ResponseEntity.ok().body(response);
    }
}