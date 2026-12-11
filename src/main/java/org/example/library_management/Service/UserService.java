package org.example.library_management.Service;

import lombok.extern.slf4j.Slf4j;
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

@Slf4j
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
    log.debug("getting user with id:{}",currentUser.getId());
    if (!currentUser.getId().equals(id)
            && currentUser.getRole() != Role.ADMIN) {
        log.warn("User is trying to access another users account");
        throw new AccessDeniedException(
                "You cannot access another user's account"
        );
    }

    User user = userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException(id));
    log.info("User found id:{},name:{},email:{}",user.getId(),user.getName(),user.getEmail());
    return mapUserToUserResponseDTO(user);
}
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public  Page<UserResponseDTO> getAllUsers(Pageable pageable) {
        return  userRepository.findAll(pageable).map(this::mapUserToUserResponseDTO);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void deleteUser(long id) {
        log.debug("deleting book with id:{}",id);
        if(!userRepository.existsById(id)){
            log.warn("no book found with id:{}",id);
            throw new UserNotFoundException(id);
        }
        log.debug("book successfully deleted");
        userRepository.deleteById(id);
    }
    @Transactional
    public UserResponseDTO updateMyProfile(UserRequestDTO userRequestDTO) {
        User currentUser = currentUserService.getCurrentUser();
        if(userRequestDTO.getPassword()!=null && !userRequestDTO.getPassword().isBlank()){
            currentUser.setPassword(passwordEncoder.encode(userRequestDTO.getPassword()));
        }
        if(userRequestDTO.getEmail()!=null && !userRequestDTO.getEmail().isBlank()){
            if (userRepository.existsByEmailAndIdNot(
                    userRequestDTO.getEmail(), currentUser.getId())) {
                log.warn("email already exists at:{}",userRequestDTO.getEmail());
                throw new DuplicateEmailException(userRequestDTO.getEmail());
            }
            currentUser.setEmail(userRequestDTO.getEmail());
        }
        if(userRequestDTO.getName()!=null && !userRequestDTO.getName().isBlank()){
            currentUser.setName(userRequestDTO.getName());
        }
        userRepository.save(currentUser);
        log.debug("user successfully updated:name:{},email:{},id:{}",userRequestDTO.getName(),userRequestDTO.getEmail(),currentUser.getId());
        return mapUserToUserResponseDTO(currentUser);
    }
}
