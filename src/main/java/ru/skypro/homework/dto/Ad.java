package ru.skypro.homework.dto;

import lombok.Data;

/**
 * DTO для краткой информации об объявлении.
 * Используется в списках объявлений.
 */
@Data
public class Ad {
    private Integer author;     // ID автора объявления
    private String image;       // URL картинки
    private Integer pk;         // ID объявления
    private Integer price;      // Цена
    private String title;       // Заголовок
}
