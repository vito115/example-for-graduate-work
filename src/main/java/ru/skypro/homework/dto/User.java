package ru.skypro.homework.dto;

import lombok.Data;

/**
 * DTO для информации о пользователе.
 * Используется при получении данных профиля.
 */
@Data
public class User {
    private Integer id;
    private String email;       // логин (email)
    private String firstName;
    private String lastName;
    private String phone;
    private Role role;          // роль (USER или ADMIN)
    private String image;       // URL аватара
}
