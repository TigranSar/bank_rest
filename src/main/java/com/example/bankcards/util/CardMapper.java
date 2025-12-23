package com.example.bankcards.util;

import com.example.bankcards.dto.card.CardResponseDto;
import com.example.bankcards.entity.Card;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CardMapper {
    @Mapping(target = "cardNumber", expression = "java(card.getMaskedNumber())")
    CardResponseDto toDto(Card card);
}