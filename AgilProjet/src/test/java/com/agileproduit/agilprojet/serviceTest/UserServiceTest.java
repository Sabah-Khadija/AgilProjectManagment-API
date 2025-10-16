package com.agileproduit.agilprojet.serviceTest;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import com.agileproduit.agilprojet.dto.UserDTO;
import com.agileproduit.agilprojet.dto.request.UserRequest;
import com.agileproduit.agilprojet.exception.UserExceptions;
import com.agileproduit.agilprojet.model.Role;
import com.agileproduit.agilprojet.model.User;
import com.agileproduit.agilprojet.repository.UserRepository;
import com.agileproduit.agilprojet.service.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User user1;
    private User user2;
    private UserDTO userDTO1;
    private UserDTO userDTO2;
    private UserRequest userRequest;

    @BeforeEach
    void setUp() {
        user1 = User.builder()
                .id(1L)
                .username("user1")
                .password("password1")
                .email("user1@example.com")
                .active(true)
                .role(Role.DEVELOPER)
                .build();

        user2 = User.builder()
                .id(2L)
                .username("user2")
                .password("password2")
                .email("user2@example.com")
                .active(true)
                .role(Role.ADMIN)
                .build();

        userDTO1 = UserDTO.builder()
                .username("user1")
                .password("password1")
                .email("user1@example.com")
                .active(true)
                .role(Role.PRODUCT_OWNER)
                .build();

        userDTO2 = UserDTO.builder()
                .username("user2")
                .password("password2")
                .email("user2@example.com")
                .active(true)
                .role(Role.SCRUM_MASTER)
                .build();

        userRequest = new UserRequest();
        userRequest.setUsername("newUser");
        userRequest.setPassword("newPassword");
        userRequest.setEmail("new@example.com");
        userRequest.setActive(true);
        userRequest.setRole(Role.ADMIN);
    }

    @Test
    void getAllUsers_ShouldReturnListOfUserDTOs() {
        // Arrange
        when(userRepository.findAll()).thenReturn(Arrays.asList(user1, user2));

        // Act
        List<UserDTO> result = userService.getAllUsers();

        // Assert
        assertEquals(2, result.size());
        assertEquals(user1.getUsername(), result.get(0).getUsername());
        assertEquals(user2.getUsername(), result.get(1).getUsername());
        verify(userRepository, times(1)).findAll();
    }

    @Test
    void getUserById_WhenUserExists_ShouldReturnUserDTO() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(user1));

        // Act
        UserDTO result = userService.getUserById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(user1.getUsername(), result.getUsername());
        assertEquals(user1.getEmail(), result.getEmail());
        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    void getUserById_WhenUserNotExists_ShouldThrowException() {
        // Arrange
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UserExceptions.UserNotFoundException.class, () -> {
            userService.getUserById(99L);
        });
        verify(userRepository, times(1)).findById(99L);
    }

    @Test
    void createUser_ShouldEncodePasswordAndSaveUser() {
        // Arrange
        when(passwordEncoder.encode(userRequest.getPassword())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(3L);
            return user;
        });

        // Act
        UserDTO result = userService.createUser(userRequest);

        // Assert
        assertNotNull(result);
        assertEquals(userRequest.getUsername(), result.getUsername());
        assertEquals("encodedPassword", result.getPassword());
        assertEquals(userRequest.getEmail(), result.getEmail());

        verify(passwordEncoder, times(1)).encode(userRequest.getPassword());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void updateUser_WhenUserExists_ShouldUpdateAndReturnUserDTO() {
        // Arrange
        UserDTO updatedDTO = UserDTO.builder()
                .username("updatedUser")
                .password("newPassword")
                .email("updated@example.com")
                .active(false)
                .role(Role.ADMIN)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user1));
        when(passwordEncoder.encode("newPassword")).thenReturn("encodedNewPassword");
        when(userRepository.save(any(User.class))).thenReturn(user1);

        // Act
        UserDTO result = userService.updateUser(1L, updatedDTO);

        // Assert
        assertNotNull(result);
        assertEquals(updatedDTO.getUsername(), result.getUsername());
        assertEquals("encodedNewPassword", result.getPassword());
        assertEquals(updatedDTO.getEmail(), result.getEmail());

        verify(userRepository, times(1)).findById(1L);
        verify(passwordEncoder, times(1)).encode("newPassword");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void updateUser_WhenUserNotExists_ShouldThrowException() {
        // Arrange
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UserExceptions.UserNotFoundException.class, () -> {
            userService.updateUser(99L, userDTO1);
        });
        verify(userRepository, times(1)).findById(99L);
        verify(userRepository, never()).save(any());
    }

    @Test
    void deleteUser_WhenUserExists_ShouldDeleteUser() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(user1));
        doNothing().when(userRepository).delete(user1);

        // Act
        userService.deleteUser(1L);

        // Assert
        verify(userRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).delete(user1);
    }

    @Test
    void deleteUser_WhenUserNotExists_ShouldThrowException() {
        // Arrange
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UserExceptions.UserNotFoundException.class, () -> {
            userService.deleteUser(99L);
        });
        verify(userRepository, times(1)).findById(99L);
        verify(userRepository, never()).delete(any());
    }

}