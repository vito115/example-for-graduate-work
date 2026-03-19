package ru.skypro.homework.dto;

import lombok.Data;

/**
 * DTO для обновления данных пользователя.
 * Используется при редактировании профиля.
 */
@Data
public class UpdateUser {
    private String firstName;       // новое имя
    private String lastName;        // новая фамилия
    private String phone;           // новый телефон
}
