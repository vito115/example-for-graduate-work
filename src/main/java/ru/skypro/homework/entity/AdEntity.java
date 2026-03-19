package ru.skypro.homework.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

/**
 * Сущность объявления.
 * Хранит информацию об объявлении и ссылку на автора.
 */
@Entity
@Table(name = "ads")
@Data
@NoArgsConstructor
public class AdEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer pk;                 // ID объявления

    @ManyToOne
    @JoinColumn(name = "author_id")
    private UserEntity author;          // автор объявления

    private String title;               // заголовок
    private String description;         // описание
    private Integer price;              // цена
    private String image;               // путь к картинке
}
