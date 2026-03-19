package ru.skypro.homework.dto;

import lombok.Data;

/**
 * DTO для смены пароля пользователя.
 * Содержит текущий и новый пароль.
 */
@Data
public class NewPassword {
    private String currentPassword;     // текущий пароль (для проверки)
    private String newPassword;         // новый пароль
}
