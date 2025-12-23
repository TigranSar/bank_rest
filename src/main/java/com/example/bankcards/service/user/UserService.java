package com.example.bankcards.service.user;

import com.example.bankcards.dto.user.UserResponseDto;
import com.example.bankcards.dto.user.UserUpdateDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.status.CardStatus;
import com.example.bankcards.entity.status.UserStatus;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.exception.UserNotActiveException;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public User getActiveUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new UserNotActiveException("Данный пользователь неактивен");
        }
        return user;
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.id")
    public UserResponseDto updateUser(Long id, UserUpdateDto dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));

        if (dto.getFullName() != null && !dto.getFullName().isBlank()) {
            user.setFullName(dto.getFullName());
        }

        return userMapper.toDto(userRepository.save(user));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponseDto block(Long id) {
        User user = getActiveUser(id);
        user.setStatus(UserStatus.BLOCKED);

        if (user.getCards() != null) {
            user.getCards().forEach(card -> card.setStatus(CardStatus.BLOCKED));
        }

        return userMapper.toDto(userRepository.save(user));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponseDto activate(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));

        if (user.getStatus() == UserStatus.ACTIVE) {
            throw new IllegalStateException("Пользователь уже активен");
        }

        user.setStatus(UserStatus.ACTIVE);
        return userMapper.toDto(userRepository.save(user));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));

        if (user.getCards() != null) {
            user.getCards().forEach(card -> card.setStatus(CardStatus.BLOCKED));
        }

        userRepository.delete(user);
    }

    @Transactional(readOnly = true)
    public Page<UserResponseDto> getUsers(String query, Pageable pageable) {
        Page<User> users;

        if (query != null && !query.isBlank()) {
            users = userRepository.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(query, query, pageable);
        } else {
            users = userRepository.findAll(pageable);
        }

        return users.map(userMapper::toDto);
    }
}