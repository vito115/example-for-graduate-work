package ru.skypro.homework.dto;

import lombok.Data;

/**
 * DTO для расширенной информации об объявлении.
 * Используется при детальном просмотре объявления.
 */
@Data
public class ExtendedAd {
    private Integer pk;                 // ID объявления
    private String authorFirstName;     // имя автора
    private String authorLastName;      // фамилия автора
    private String description;         // описание объявления
    private String email;               // email автора
    private String image;               // URL картинки
    private String phone;               // телефон автора
    private Integer price;              // цена
    private String title;               // заголовок
}
