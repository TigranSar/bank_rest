package com.example.bankcards.util;

import com.example.bankcards.dto.transaction.TransactionResponse;
import com.example.bankcards.entity.Transaction;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TransactionMapper {
    TransactionResponse toDto(Transaction paramTransaction);
}

