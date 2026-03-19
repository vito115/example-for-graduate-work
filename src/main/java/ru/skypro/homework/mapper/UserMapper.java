package ru.skypro.homework.mapper;

import org.springframework.stereotype.Component;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.entity.UserEntity;

/**
 * Маппер для преобразования между UserEntity и User DTO.
 */
@Component
public class UserMapper {

    /**
     * Преобразует сущность в DTO.
     * Формирует URL для получения аватара.
     */
    public User toDto(UserEntity entity) {
        if (entity == null) {
            return null;
        }
        User dto = new User();
        dto.setId(entity.getId());
        dto.setEmail(entity.getEmail());
        dto.setFirstName(entity.getFirstName());
        dto.setLastName(entity.getLastName());
        dto.setPhone(entity.getPhone());
        dto.setRole(entity.getRole());
        dto.setImage("/users/" + entity.getId() + "/image");
        return dto;
    }

    /**
     * Преобразует DTO в сущность для сохранения в БД.
     */
    public UserEntity toEntity(User dto) {
        if (dto == null) {
            return null;
        }
        UserEntity entity = new UserEntity();
        entity.setId(dto.getId());
        entity.setEmail(dto.getEmail());
        entity.setFirstName(dto.getFirstName());
        entity.setLastName(dto.getLastName());
        entity.setPhone(dto.getPhone());
        entity.setRole(dto.getRole());
        entity.setImage(dto.getImage());
        return entity;
    }
}
