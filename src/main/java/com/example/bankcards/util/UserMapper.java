package com.example.bankcards.util;

import com.example.bankcards.dto.user.UserResponseDto;
import com.example.bankcards.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponseDto toDto(User paramUser);
}
