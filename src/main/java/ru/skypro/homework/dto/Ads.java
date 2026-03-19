package ru.skypro.homework.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO для списка объявлений.
 * Используется при получении всех объявлений или объявлений пользователя.
 */
@Data
public class Ads {
    private Integer count = 0;                      // количество объявлений
    private List<Ad> results = new ArrayList<>();   // список объявлений
}
