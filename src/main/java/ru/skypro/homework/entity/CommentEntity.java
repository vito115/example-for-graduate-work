package ru.skypro.homework.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * Сущность комментария.
 * Хранит текст комментария, автора и ссылку на объявление.
 */
@Entity
@Table(name = "comments")
@Data
@NoArgsConstructor
public class CommentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer pk;

    @ManyToOne
    @JoinColumn(name = "author_id")
    private UserEntity author;

    @ManyToOne
    @JoinColumn(name = "ad_id")
    private AdEntity ad;        // объявление, к которому относится комментарий

    private String text;

    @CreationTimestamp
    private LocalDateTime createdAt;    // дата и время создания (заполняется автоматически)
}
