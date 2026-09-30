package org.example.library_management.Service;


import org.example.library_management.DTO.UserRequestDTO;
import org.example.library_management.DTO.UserResponseDTO;

import org.example.library_management.Entity.User;
import org.example.library_management.Exception.DuplicateEmailException;
import org.example.library_management.Exception.UserNotFoundException;
import org.example.library_management.Repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Mock
    Pageable pageable;

    private User newUser(){
        User user = new User();
        user.setPassword("asd123!");
        user.setCreatedAt(LocalDateTime.now());
        user.setName("TestUser");
        user.setEmail("TestEmail123@gmail.com");
        user.setId(1L);
        return user;
    }
    private UserRequestDTO newUserRequestDTO(){
        return new UserRequestDTO("TestUser","TestEmail123@gmail.com","asd123!");
    }
    @Test
    void createUser_Success(){
        UserRequestDTO user=newUserRequestDTO();
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponseDTO serviceResponse = userService.addUser(user);

        assertEquals("TestEmail123@gmail.com", serviceResponse.getEmail());
        assertEquals("TestUser", serviceResponse.getName());


        verify(userRepository).save(any(User.class));

    }
    @Test
    void createUser_DuplicateEmail(){
        UserRequestDTO userRequestDTO = newUserRequestDTO();
        when(userRepository.existsByEmail(userRequestDTO.getEmail())).thenReturn(true);
        assertThrows(DuplicateEmailException.class,()->userService.addUser(userRequestDTO));

    }
    @Test
    void getUser_Success(){
        User user = newUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        UserResponseDTO userResponseDTO = userService.getUser(1L);
        assertEquals(user.getEmail(),userResponseDTO.getEmail());
        assertEquals(user.getName(),userResponseDTO.getName());
    }
    @Test
    void getUser_UserNotFoundException(){
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, ()->userService.getUser(1L));
    }
    @Test
    void getAllUsers_Success(){
        User user = newUser();
        User user2 = new User();
        user2.setId(2L);
        user2.setName("TestUser2");
        user2.setPassword("testasd123!");
        List<User> users = new ArrayList<>();
        users.add(user);
        users.add(user2);
        Page<User> page = new PageImpl<>(users);
        when(userRepository.findAll(any(Pageable.class))).thenReturn(page);
        Page<UserResponseDTO> page1 = userService.getAllUsers(pageable);
        assertEquals("TestUser",page1.getContent().getFirst().getName());
        assertEquals(2,page1.getContent().size());
        assertEquals("TestUser2",page1.getContent().get(1).getName());

    }
    @Test
    void deleteUser_Success() {

        when(userRepository.existsById(1L)).thenReturn(true);

        assertDoesNotThrow(() -> userService.deleteUser(1L));

        verify(userRepository).deleteById(1L);
    }
    @Test
    void deleteUser_UserNotFound(){
        when(userRepository.existsById(1L)).thenReturn(false);
        assertThrows(UserNotFoundException.class,()->userService.deleteUser(1L));
    }
//    @Test
//    void updateUser_Success(){
//
//    }
//    @Test
//    void updateUser_Error(){
//
//    }
}
