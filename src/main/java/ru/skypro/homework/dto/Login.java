package ru.skypro.homework.dto;

import lombok.Data;

/**
 * DTO для аутентификации пользователя.
 * Содержит учетные данные для входа в систему.
 */
@Data
public class Login {

    private String username;    // логин пользователя (email)
    private String password;    // пароль
}
