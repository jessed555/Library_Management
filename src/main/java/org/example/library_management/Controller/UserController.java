package org.example.library_management.Controller;

import jakarta.validation.Valid;


import lombok.extern.slf4j.Slf4j;
import org.example.library_management.DTO.UserRequestDTO;
import org.example.library_management.DTO.UserResponseDTO;
import org.example.library_management.Service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.lang.model.element.NestingKind;

@Slf4j
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUser(@PathVariable long id) {
        log.debug("Request for get User with id:{}", id);
        UserResponseDTO response = userService.getUser(id);
        log.info("Request for get user with id:{} successful", id);
        return ResponseEntity.ok().body(response);
    }

    @GetMapping
    public ResponseEntity<Page<UserResponseDTO>> getAllUsers(Pageable pageable) {
        log.debug("get all users request with pageable={}", pageable);
        Page<UserResponseDTO> response = userService.getAllUsers(pageable);
        log.info("get all users request successful");
        return ResponseEntity.ok().body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable long id) {
        log.debug("delete user request for user with id:{}", id);
        userService.deleteUser(id);
        log.info("deleted user successfully");
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PutMapping("/updateMyProfile")
    public ResponseEntity<UserResponseDTO> updateMyProfile(@RequestParam(required = false) String password, @RequestParam(required = false) String email, @RequestParam(required = false) String name) {
        log.debug("Request for update personal profile:email={},name={}",email,name);
        UserResponseDTO response = userService.updateMyProfile(password, email, name);
        log.info("personal profile updated");
        return ResponseEntity.ok().body(response);

    }

}
