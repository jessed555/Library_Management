package org.example.library_management.Service;

import org.example.library_management.Config.Role;


import org.example.library_management.DTO.UserRequestDTO;
import org.example.library_management.DTO.UserResponseDTO;
import org.example.library_management.Entity.User;
import org.example.library_management.Exception.DuplicateEmailException;
import org.example.library_management.Exception.UserNotFoundException;
import org.example.library_management.Repository.UserRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;

import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final PasswordEncoder passwordEncoder;
    public UserService(UserRepository userRepository, CurrentUserService currentUserService, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
        this.passwordEncoder = passwordEncoder;
    }
    private UserResponseDTO mapUserToUserResponseDTO(User user){
        return new UserResponseDTO(user.getId(),user.getName(),user.getEmail(),user.getRole(),user.getCreatedAt());
    }

@Transactional(readOnly = true)
public UserResponseDTO getUser(long id) {

    User currentUser = currentUserService.getCurrentUser();

    if (!currentUser.getId().equals(id)
            && currentUser.getRole() != Role.ADMIN) {

        throw new AccessDeniedException(
                "You cannot access another user's account"
        );
    }

    User user = userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException(id));

    return mapUserToUserResponseDTO(user);
}
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public  Page<UserResponseDTO> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::mapUserToUserResponseDTO);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void deleteUser(long id) {
        if(!userRepository.existsById(id))throw new UserNotFoundException(id);
        userRepository.deleteById(id);
    }
    @Transactional
    public UserResponseDTO updateMyProfile(String password, String email, String name) {
        User currentUser = currentUserService.getCurrentUser();
        if(password!=null && !password.isBlank()){
            currentUser.setPassword(passwordEncoder.encode(password));
        }
        if(email!=null && !email.isBlank()){
            if (userRepository.existsByEmailAndIdNot(
                    email, currentUser.getId())) {
                throw new DuplicateEmailException(email);
            }
            currentUser.setEmail(email);
        }
        if(name!=null && !name.isBlank()){
            currentUser.setName(name);
        }
        userRepository.save(currentUser);
        return mapUserToUserResponseDTO(currentUser);
    }
}
