package com.example.bankcards.service.auth;

import com.example.bankcards.dto.auth.RegisterDto;
import com.example.bankcards.exception.NonUniqueDataException;
import com.example.bankcards.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CheckUniqueness {

    private final UserRepository userRepository;

    public void check(RegisterDto dto) {
        if (this.userRepository.existsAccountByEmail(dto.getEmail()))
            throw new NonUniqueDataException("Пользователь с такой почтой уже существует");
    }
}