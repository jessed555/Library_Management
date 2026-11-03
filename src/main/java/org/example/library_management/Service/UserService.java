package org.example.library_management.Service;

import org.example.library_management.Config.Role;


import org.example.library_management.DTO.UserRequestDTO;
import org.example.library_management.DTO.UserResponseDTO;
import org.example.library_management.Entity.User;
import org.example.library_management.Exception.DuplicateEmailException;
import org.example.library_management.Exception.UserNotFoundException;
import org.example.library_management.Repository.UserRepository;
import org.springframework.data.domain.Page;

import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UserService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    private UserResponseDTO mapUserToUserResponseDTO(User user){
        return new UserResponseDTO(user.getId(),user.getName(),user.getEmail(),user.getRole(),user.getCreatedAt());
    }

//    @Transactional
//    public UserResponseDTO addUser(UserRequestDTO userRequestDTO) {
//        if(userRepository.existsByEmail(userRequestDTO.getEmail()))throw new DuplicateEmailException(userRequestDTO.getEmail());
//        User user = new User();
//        user.setCreatedAt(LocalDateTime.now());
//        user.setName(userRequestDTO.getName());
//        user.setEmail(userRequestDTO.getEmail());
//        user.setRole(Role.USER);
//        String hashedPassword = passwordEncoder.encode(userRequestDTO.getPassword());
//        user.setPassword(hashedPassword);
//        userRepository.save(user);
//        return mapUserToUserResponseDTO(user);
//    }
    @Transactional(readOnly = true)
    public UserResponseDTO getUser(long id) {
        User user =  userRepository.findById(id).orElseThrow(()->new UserNotFoundException(id));
        return mapUserToUserResponseDTO(user);
    }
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
}
