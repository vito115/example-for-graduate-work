package ru.skypro.homework.dto;

import lombok.Data;

/**
 * DTO для создания или обновления объявления.
 * Используется в запросах на добавление и редактирование.
 */
@Data
public class CreateOrUpdateAd {
    private String title;           // заголовок объявления
    private Integer price;          // цена
    private String description;     // описание
}
