package org.example.library_management.Service;

import org.example.library_management.Config.Role;
import org.example.library_management.DTO.UpdateProfilePatchDTO;
import org.example.library_management.DTO.UserResponseDTO;
import org.example.library_management.Entity.User;
import org.example.library_management.Exception.DuplicateEmailException;
import org.example.library_management.Exception.HasLoansException;
import org.example.library_management.Exception.InvalidCurrentPasswordException;
import org.example.library_management.Exception.UserNotFoundException;
import org.example.library_management.Repository.LoanRepository;
import org.example.library_management.Repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private LoanRepository loanRepository;
    @Mock
    private CurrentUserService currentUserService;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private UserService userService;

    private User newUser(Long id, Role role) {
        User user = new User();
        user.setId(id);
        user.setName("User " + id);
        user.setEmail("user" + id + "@test.com");
        user.setPassword("old-hash");
        user.setRole(role);
        return user;
    }

    private User loggedInUser() {
        User user = newUser(1L, Role.USER);
        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        return user;
    }

    // ---------- getUser / getAllUsers ----------

    @Test
    void getUser_ownAccount_returnsUser() {
        loggedInUser();

        UserResponseDTO response = userService.getUser(1L);

        assertEquals(1L, response.getId());
        assertEquals("User 1", response.getName());
        assertEquals("user1@test.com", response.getEmail());
        assertEquals(Role.USER, response.getRole());
    }

    @Test
    void getUser_adminCanSeeOthers() {
        when(currentUserService.getCurrentUser()).thenReturn(newUser(9L, Role.ADMIN));
        when(userRepository.findById(1L)).thenReturn(Optional.of(newUser(1L, Role.USER)));

        assertEquals(1L, userService.getUser(1L).getId());
    }

    @Test
    void getUser_otherUsersAccount_throwsWithoutLookingItUp() {
        when(currentUserService.getCurrentUser()).thenReturn(newUser(1L, Role.USER));

        assertThrows(AccessDeniedException.class, () -> userService.getUser(2L));
        verify(userRepository, never()).findById(anyLong());
    }

    @Test
    void getUser_notFound_throws() {
        when(currentUserService.getCurrentUser()).thenReturn(newUser(9L, Role.ADMIN));
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUser(1L));
    }

    @Test
    void getAllUsers_mapsEveryUser() {
        Pageable pageable = PageRequest.of(0, 10);
        when(userRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(newUser(1L, Role.USER), newUser(2L, Role.ADMIN))));

        Page<UserResponseDTO> response = userService.getAllUsers(pageable);

        assertEquals(List.of("User 1", "User 2"), response.map(UserResponseDTO::getName).getContent());
    }

    // ---------- deleteUser ----------

    @Test
    void deleteUser_withoutLoans_deletes() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(loanRepository.existsByUserId(1L)).thenReturn(false);

        userService.deleteUser(1L);

        verify(userRepository).deleteById(1L);
    }

    @Test
    void deleteUser_withLoans_throwsAndDeletesNothing() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(loanRepository.existsByUserId(1L)).thenReturn(true);

        assertThrows(HasLoansException.class, () -> userService.deleteUser(1L));
        verify(userRepository, never()).deleteById(anyLong());
    }

    @Test
    void deleteUser_notFound_throws() {
        when(userRepository.existsById(1L)).thenReturn(false);

        assertThrows(UserNotFoundException.class, () -> userService.deleteUser(1L));
        verify(userRepository, never()).deleteById(anyLong());
    }

    // ---------- updateMyProfile ----------

    @Test
    void updateMyProfile_onlyName_leavesEverythingElse() {
        User user = loggedInUser();

        UserResponseDTO response = userService.updateMyProfile(new UpdateProfilePatchDTO("New Name", null, null, null));

        assertEquals("New Name", response.getName());
        assertEquals("user1@test.com", user.getEmail());
        assertEquals("old-hash", user.getPassword());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void updateMyProfile_newEmail_isStoredInLowercase() {
        User user = loggedInUser();

        userService.updateMyProfile(new UpdateProfilePatchDTO(null, "New@Test.com", null, null));

        assertEquals("new@test.com", user.getEmail());
        assertEquals("User 1", user.getName());
    }

    @Test
    void updateMyProfile_emailUsedBySomeoneElse_throws() {
        User user = loggedInUser();
        when(userRepository.existsByEmailAndIdNot("taken@test.com", 1L)).thenReturn(true);

        assertThrows(DuplicateEmailException.class,
                () -> userService.updateMyProfile(new UpdateProfilePatchDTO(null, "Taken@test.com", null, null)));

        assertEquals("user1@test.com", user.getEmail());
        verify(userRepository, never()).save(any());
    }

    @Test
    void updateMyProfile_correctCurrentPassword_changesPassword() {
        User user = loggedInUser();
        when(passwordEncoder.matches("old-password", "old-hash")).thenReturn(true);
        when(passwordEncoder.encode("new-password")).thenReturn("new-hash");

        userService.updateMyProfile(new UpdateProfilePatchDTO(null, null, "new-password", "old-password"));

        assertEquals("new-hash", user.getPassword());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "wrong"})
    void updateMyProfile_missingOrWrongCurrentPassword_throws(String currentPassword) {
        User user = loggedInUser();

        assertThrows(InvalidCurrentPasswordException.class, () -> userService.updateMyProfile(
                new UpdateProfilePatchDTO("New Name", null, "new-password", currentPassword)));

        assertEquals("old-hash", user.getPassword());
        assertEquals("User 1", user.getName());
        verify(userRepository, never()).save(any());
    }
}
