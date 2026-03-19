package ru.skypro.homework.mapper;

import org.springframework.stereotype.Component;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.entity.CommentEntity;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * Маппер для преобразования между CommentEntity и Comment DTO.
 */
@Component
public class CommentMapper {

    /**
     * Преобразует сущность в DTO.
     * Дата создания конвертируется в миллисекунды.
     */
    public Comment toDto(CommentEntity entity) {
        if (entity == null) {
            return null;
        }
        Comment dto = new Comment();
        dto.setAuthor(entity.getAuthor().getId());
        dto.setAuthorImage(entity.getAuthor().getImage());
        dto.setAuthorFirstName(entity.getAuthor().getFirstName());
        dto.setCreatedAt(toMillis(entity.getCreatedAt()));
        dto.setPk(entity.getPk());
        dto.setText(entity.getText());
        return dto;
    }

    /**
     * Преобразует DTO в сущность для сохранения в БД.
     */
    public CommentEntity toEntity(Comment dto) {
        if (dto == null) {
            return null;
        }
        CommentEntity entity = new CommentEntity();
        entity.setPk(dto.getPk());
        entity.setText(dto.getText());
        return entity;
    }

    /**
     * Конвертирует LocalDateTime в миллисекунды.
     * Используется для передачи даты на фронтенд.
     */
    private Long toMillis(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.toInstant(ZoneOffset.UTC).toEpochMilli();
    }
}
