package ru.skypro.homework.dto;

import lombok.Data;

/**
 * DTO для создания или обновления комментария.
 * Содержит только текст комментария.
 */
@Data
public class CreateOrUpdateComment {
    private String text;        // текст комментария
}
