package com.example.bankcards.dto.transaction;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Generated;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDto {
    @Pattern(regexp = "\\d{16}", message = "Должно быть 16 цифр")
    @NotNull(message = "Номер карты обязателен")
    private String fromCard;
    @Pattern(regexp = "\\d{16}", message = "Должно быть 16 цифр")
    @NotNull(message = "Номер карты обязателен")
    private String toCard;
    @NotNull
    @DecimalMin(value = "0.01", inclusive = true)
    private BigDecimal amount;

}