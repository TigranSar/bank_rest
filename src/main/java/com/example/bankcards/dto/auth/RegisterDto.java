package com.example.bankcards.dto.auth;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegisterDto {
    @NotBlank(message = "ФИО не может быть пустым")
    @Size(min = 2, max = 100, message = "ФИО должно быть от 2 до 100 символов")
    @Pattern(regexp = "^[a-zA-Zа-яА-ЯёЁ\\s\\-]+$", message = "ФИО может содержать только буквы, пробелы и дефисы")
    private String fullName;
    @NotBlank(message = "Нужно вводить почту")
    @Email(message = "Неверная почта")
    private String email;
    @NotBlank(message = "Нужно вводить пароль")
    @Size(min = 5, max = 64, message = "пароль должен состоять из 6-64 символов")
    String password;
}