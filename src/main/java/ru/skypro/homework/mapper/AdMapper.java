package ru.skypro.homework.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.ExtendedAd;
import ru.skypro.homework.entity.AdEntity;

@Component
@RequiredArgsConstructor
public class AdMapper {

    private final UserMapper userMapper;

    public Ad toDto(AdEntity entity) {
        if (entity == null) {
            return null;
        }
        Ad dto = new Ad();
        dto.setAuthor(entity.getAuthor().getId());
        dto.setImage("/ads/" + entity.getPk() + "/image");
        dto.setPk(entity.getPk());
        dto.setPrice(entity.getPrice());
        dto.setTitle(entity.getTitle());
        return dto;
    }

    public ExtendedAd toExtendedDto(AdEntity entity) {
        if (entity == null) {
            return null;
        }
        ExtendedAd dto = new ExtendedAd();
        dto.setPk(entity.getPk());
        dto.setAuthorFirstName(entity.getAuthor().getFirstName());
        dto.setAuthorLastName(entity.getAuthor().getLastName());
        dto.setDescription(entity.getDescription());
        dto.setEmail(entity.getAuthor().getEmail());
        dto.setImage("/ads/" + entity.getPk() + "/image");
        dto.setPhone(entity.getAuthor().getPhone());
        dto.setPrice(entity.getPrice());
        dto.setTitle(entity.getTitle());
        return dto;
    }

    public AdEntity toEntity(Ad dto) {
        if (dto == null) {
            return null;
        }
        AdEntity entity = new AdEntity();
        entity.setPk(dto.getPk());
        entity.setTitle(dto.getTitle());
        entity.setPrice(dto.getPrice());
        entity.setImage(dto.getImage());
        return entity;
    }
}
