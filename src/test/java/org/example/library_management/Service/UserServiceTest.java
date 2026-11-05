
package org.example.library_management.Service;

import org.example.library_management.Config.Role;
import org.example.library_management.DTO.UserResponseDTO;
import org.example.library_management.Entity.User;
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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private Pageable pageable;

    @InjectMocks
    private UserService userService;

    private User newUser() {
        User user = new User();
        user.setId(1L);
        user.setName("TestUser");
        user.setEmail("TestEmail123@gmail.com");
        user.setPassword("asd123!");
        user.setRole(Role.USER);
        user.setCreatedAt(LocalDateTime.now());
        return user;
    }

    @Test
    void getUser_success() {
        User user = newUser();

        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserResponseDTO response = userService.getUser(1L);

        assertEquals(user.getEmail(), response.getEmail());
        assertEquals(user.getName(), response.getName());
    }

    @Test
    void getUser_userNotFound_throwUserNotFoundException() {
        User currentUser = newUser();

        when(currentUserService.getCurrentUser()).thenReturn(currentUser);
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> userService.getUser(1L)
        );
    }

    @Test
    void getUser_otherUsersAccount_throwAccessDeniedException() {
        User currentUser = newUser();

        when(currentUserService.getCurrentUser()).thenReturn(currentUser);

        assertThrows(
                AccessDeniedException.class,
                () -> userService.getUser(2L)
        );

        verify(userRepository, never()).findById(anyLong());
    }

    @Test
    void getAllUsers_success() {
        User user = newUser();

        User user2 = new User();
        user2.setId(2L);
        user2.setName("TestUser2");
        user2.setEmail("test2@gmail.com");
        user2.setPassword("testasd123!");
        user2.setRole(Role.USER);

        List<User> users = new ArrayList<>();
        users.add(user);
        users.add(user2);

        Page<User> page = new PageImpl<>(users);

        when(userRepository.findAll(any(Pageable.class))).thenReturn(page);

        Page<UserResponseDTO> response = userService.getAllUsers(pageable);

        assertEquals(2, response.getContent().size());
        assertEquals("TestUser", response.getContent().getFirst().getName());
        assertEquals("TestUser2", response.getContent().get(1).getName());
    }

    @Test
    void deleteUser_success() {
        when(userRepository.existsById(1L)).thenReturn(true);

        assertDoesNotThrow(() -> userService.deleteUser(1L));

        verify(userRepository).deleteById(1L);
    }

    @Test
    void deleteUser_userNotFound_throwUserNotFoundException() {
        when(userRepository.existsById(1L)).thenReturn(false);

        assertThrows(
                UserNotFoundException.class,
                () -> userService.deleteUser(1L)
        );

        verify(userRepository, never()).deleteById(anyLong());
    }
}
