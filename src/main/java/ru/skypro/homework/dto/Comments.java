package ru.skypro.homework.dto;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO для списка комментариев.
 * Используется при получении всех комментариев к объявлению.
 */
@Data
public class Comments {
    private Integer count = 0;                          // количество комментариев
    private List<Comment> results = new ArrayList<>();  // список комментариев
}
