package com.example.bankcards.service.auth;

import com.example.bankcards.dto.auth.AuthResponse;
import com.example.bankcards.dto.auth.RegisterDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.JwtUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegisterUserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private CheckUniqueness checkUniqueness;
    @Mock
    private UserBuilder userBuilder;
    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private RegisterUserService registerUserService;

    @Test
    void createUser_ShouldReturnAuthResponse_WhenDataIsValid() {
        RegisterDto dto = new RegisterDto("test@mail.com", "password", "Ivanov Ivan");
        User mockUser = new User();
        mockUser.setEmail(dto.getEmail());

        when(userBuilder.build(dto)).thenReturn(mockUser);
        when(jwtUtils.generateToken(any())).thenReturn("mock-jwt-token");

        AuthResponse response = registerUserService.createUser(dto);

        assertNotNull(response);
        assertEquals("mock-jwt-token", response.getJwt());

        verify(checkUniqueness).check(dto);
        verify(userRepository).save(mockUser);
    }
}