package org.example.library_management.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.library_management.DTO.UpdateProfilePatchDTO;
import org.example.library_management.DTO.UserResponseDTO;
import org.example.library_management.Service.UserService;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Users", description = "View and manage accounts")
@Slf4j
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Get one user", description = "You can see your own account. Admins can see any account.")
    @ApiResponse(responseCode = "200", description = "The user")
    @ApiResponse(responseCode = "400", description = "The id is not a number", content = @Content)
    @ApiResponse(responseCode = "403", description = "This is not your account", content = @Content)
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUser(@PathVariable long id) {
        log.debug("Request for get User with id:{}", id);
        UserResponseDTO response = userService.getUser(id);
        log.info("Request for get user with id:{} successful", id);
        return ResponseEntity.ok().body(response);
    }

    @Operation(summary = "List all users (admin)")
    @ApiResponse(responseCode = "200", description = "One page of users")
    @ApiResponse(responseCode = "400", description = "Unknown sort field", content = @Content)
    @ApiResponse(responseCode = "403", description = "Only admins can do this", content = @Content)
    @GetMapping
    public ResponseEntity<Page<UserResponseDTO>> getAllUsers(@ParameterObject Pageable pageable) {
        log.debug("get all users request with pageable={}", pageable);
        Page<UserResponseDTO> response = userService.getAllUsers(pageable);
        log.info("get all users request successful");
        return ResponseEntity.ok().body(response);
    }

    @Operation(summary = "Delete a user (admin)")
    @ApiResponse(responseCode = "204", description = "User deleted")
    @ApiResponse(responseCode = "400", description = "The id is not a number", content = @Content)
    @ApiResponse(responseCode = "403", description = "Only admins can do this", content = @Content)
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "The user has loans, including returned ones", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable long id) {
        log.debug("delete user request for user with id:{}", id);
        userService.deleteUser(id);
        log.info("deleted user successfully");
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @Operation(summary = "Update my profile", description = "Only the fields you send are changed. Changing the password also needs currentPassword.")
    @ApiResponse(responseCode = "200", description = "Profile updated")
    @ApiResponse(responseCode = "400", description = "Invalid field, or the current password is missing or wrong", content = @Content)
    @ApiResponse(responseCode = "409", description = "Email is already in use", content = @Content)
    @PatchMapping("/me")
    public ResponseEntity<UserResponseDTO> updateMyProfile(@Valid @RequestBody UpdateProfilePatchDTO updateProfilePatchDTO) {
        log.debug("Request for update personal profile");
        UserResponseDTO response = userService.updateMyProfile(updateProfilePatchDTO);
        log.info("personal profile updated");
        return ResponseEntity.ok().body(response);

    }

}
