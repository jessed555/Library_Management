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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    private UserResponseDTO mapUserToUserResponseDTO(User user){
        return new UserResponseDTO(user.getId(),user.getName(),user.getEmail(),user.getRole(),user.getCreatedAt());
    }

    @Transactional
    public UserResponseDTO addUser(UserRequestDTO userRequestDTO) {
        if(userRepository.existsByEmail(userRequestDTO.getEmail()))throw new DuplicateEmailException(userRequestDTO.getEmail());
        User user = new User();
        user.setCreatedAt(LocalDateTime.now());
        user.setName(userRequestDTO.getName());
        user.setEmail(userRequestDTO.getEmail());
        user.setRole(Role.USER);
        user.setPassword(userRequestDTO.getPassword());
        userRepository.save(user);
        return mapUserToUserResponseDTO(user);
    }
    @Transactional(readOnly = true)
    public UserResponseDTO getUser(long id) {
        User user =  userRepository.findById(id).orElseThrow(()->new UserNotFoundException(id));
        return mapUserToUserResponseDTO(user);
    }
    @Transactional(readOnly = true)
    public  Page<UserResponseDTO> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::mapUserToUserResponseDTO);
    }
    @Transactional
    public void deleteUser(long id) {
        if(!userRepository.existsById(id))throw new UserNotFoundException(id);
        userRepository.deleteById(id);
    }
}
