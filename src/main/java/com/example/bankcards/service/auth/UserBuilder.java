package com.example.bankcards.service.auth;

import com.example.bankcards.dto.auth.RegisterDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.status.UserRole;
import com.example.bankcards.entity.status.UserStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserBuilder {
    private final PasswordEncoder passwordEncoder;

    public User build(RegisterDto dto) {
        User user = new User();
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setFullName(dto.getFullName());
        user.setStatus(UserStatus.ACTIVE);
        user.getRoles().add(UserRole.ROLE_USER);
        return user;
    }
}
