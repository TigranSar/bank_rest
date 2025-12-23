package com.example.bankcards.service.user;

import com.example.bankcards.dto.user.UserResponseDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.status.CardStatus;
import com.example.bankcards.entity.status.UserStatus;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.exception.UserNotActiveException;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("test@bank.com");
        testUser.setStatus(UserStatus.ACTIVE);
        testUser.setCards(new ArrayList<>());
    }

    @Test
    void getActiveUser_ShouldReturnUser_WhenStatusIsActive() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        User result = userService.getActiveUser(1L);

        assertEquals(UserStatus.ACTIVE, result.getStatus());
        verify(userRepository).findById(1L);
    }

    @Test
    void getActiveUser_ShouldThrowException_WhenUserIsBlocked() {
        testUser.setStatus(UserStatus.BLOCKED);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        assertThrows(UserNotActiveException.class, () -> userService.getActiveUser(1L));
    }

    @Test
    void block_ShouldBlockUserAndAllHisCards() {
        Card card1 = Card.builder().status(CardStatus.ACTIVE).build();
        Card card2 = Card.builder().status(CardStatus.ACTIVE).build();
        testUser.getCards().addAll(List.of(card1, card2));

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(userMapper.toDto(any(User.class))).thenReturn(new UserResponseDto());

        userService.block(1L);

        assertEquals(UserStatus.BLOCKED, testUser.getStatus());
        assertEquals(CardStatus.BLOCKED, card1.getStatus());
        assertEquals(CardStatus.BLOCKED, card2.getStatus());
        verify(userRepository).save(testUser);
    }

    @Test
    void deleteUser_ShouldThrowNotFound_WhenUserDoesNotExist() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> userService.deleteUser(99L));
        verify(userRepository, never()).delete(any());
    }
}