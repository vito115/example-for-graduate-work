package ru.skypro.homework.dto;

import lombok.Data;

/**
 * DTO для комментария к объявлению.
 * Содержит информацию о комментарии и его авторе.
 */
@Data
public class Comment {
    private Integer author;             // ID автора комментария
    private String authorImage;         // URL аватара автора
    private String authorFirstName;     // Имя автора
    private Long createdAt;             // дата в миллисекундах
    private Integer pk;                 // id комментария
    private String text;                // Текст комментария
}
