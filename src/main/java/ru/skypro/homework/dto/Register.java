package ru.skypro.homework.dto;

import lombok.Data;

/**
 * DTO для регистрации нового пользователя.
 * Содержит все необходимые данные для создания учетной записи.
 */
@Data
public class Register {

    private String username;    // логин (email)
    private String password;
    private String firstName;
    private String lastName;
    private String phone;
    private Role role;         // роль (USER или ADMIN)
}
