package org.example.library_management.Service;

import org.example.library_management.DTO.UserRequestDTO;
import org.example.library_management.DTO.UserResponseDTO;
import org.example.library_management.Entity.User;
import org.example.library_management.Exception.DuplicateEmailException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class AuthenticationServiceTest {
    /*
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

    }*/
}
