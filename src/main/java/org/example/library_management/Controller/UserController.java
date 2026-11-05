package org.example.library_management.Controller;

import jakarta.validation.Valid;


import org.example.library_management.DTO.UserRequestDTO;
import org.example.library_management.DTO.UserResponseDTO;
import org.example.library_management.Service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.lang.model.element.NestingKind;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }
//moved to auth
//    @PostMapping
//    public ResponseEntity<UserResponseDTO> addUser(@RequestBody @Valid UserRequestDTO userRequestDTO){
//        return ResponseEntity.ok().body(userService.addUser(userRequestDTO));
//    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUser(@PathVariable long id){
        return ResponseEntity.ok().body(userService.getUser(id));
    }

    @GetMapping
    public ResponseEntity<Page<UserResponseDTO>> getAllUsers(Pageable pageable){
        return ResponseEntity.ok().body(userService.getAllUsers(pageable));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable long id){
        userService.deleteUser(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
    @PutMapping("/updateMyProfile")
    public ResponseEntity<UserResponseDTO> updateMyProfile(@RequestParam(required = false) String password,
                                                           @RequestParam(required = false) String email,
                                                           @RequestParam(required = false)String name){
        return ResponseEntity.ok().body(userService.updateMyProfile(password,email,name));
    }

}
