package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.mapper.AdMapper;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.AdService;
import ru.skypro.homework.service.FileService;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdServiceImpl implements AdService {

    private final AdRepository adRepository;
    private final UserRepository userRepository;
    private final AdMapper adMapper;
    private final FileService fileService;

    @Override
    public Ads getAllAds() {
        log.info("Получение всех объявлений");

        List<AdEntity> entities = adRepository.findAll();

        Ads ads = new Ads();
        ads.setCount(entities.size());

        List<Ad> adDtos = entities.stream()
                .map(adMapper::toDto)
                .collect(Collectors.toList());

        ads.setResults(adDtos);
        return ads;
    }

    @Override
    public Ads getAdsByUser(String email) {
        log.info("Получение объявлений пользователя: {}", email);

        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        List<AdEntity> entities = adRepository.findByAuthor(user);

        Ads ads = new Ads();
        ads.setCount(entities.size());

        List<Ad> adDtos = entities.stream()
                .map(adMapper::toDto)
                .collect(Collectors.toList());
        ads.setResults(adDtos);
        return ads;
    }

    @Override
    @Transactional
    public Ad addAd(String email, CreateOrUpdateAd adDto, MultipartFile image) {
        log.info("Создание объявления пользователем: {}", email);

        UserEntity author = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        AdEntity entity = new AdEntity();
        entity.setAuthor(author);
        entity.setTitle(adDto.getTitle());
        entity.setDescription(adDto.getDescription());
        entity.setPrice(adDto.getPrice());

        try {

            String imagePath = fileService.saveImage(image, "ads");
            entity.setImage(imagePath);
        } catch (IOException e) {
            log.error("Ошибка при сохранении картинки", e);
            throw new RuntimeException("Не удалось сохранить изображение");
        }

        AdEntity savedEntity = adRepository.save(entity);
        return adMapper.toDto(savedEntity);
    }

    @Override
    public ExtendedAd getAdById(Integer id) {
        log.info("Получение объявления по id: {}", id);

        AdEntity entity = adRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Объявление с id " + id +
                        " не найдено"));

        return adMapper.toExtendedDto(entity);
    }

    @Override
    @Transactional
    public Ad updateAd(Integer id, String email, CreateOrUpdateAd adDto) {
        log.info("Обновление объявления id: {}", id);

        AdEntity entity = adRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Объявление не найдено"));

        // Проверка ПРАВ: только автор
        if (!entity.getAuthor().getEmail().equals(email)) {
            throw new RuntimeException("Нет прав на редактирование этого объявления");
        }

        entity.setTitle(adDto.getTitle());
        entity.setDescription(adDto.getDescription());
        entity.setPrice(adDto.getPrice());

        AdEntity updatedEntity = adRepository.save(entity);

        return adMapper.toDto(updatedEntity);
    }

    @Override
    @Transactional
    public void deleteAd(Integer id, String email) {
        log.info("Удаление объявления id: {}", id);

        AdEntity entity = adRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Объявление не найдено"));

        UserEntity currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        // Проверка ПРАВ: автор или админ
        boolean isAuthor = entity.getAuthor().getEmail().equals(email);
        boolean isAdmin = currentUser.getRole().name().equals("ADMIN");

        log.info("Автор объявления: {}", entity.getAuthor().getEmail());
        log.info("Роль автора: {}", entity.getAuthor().getRole());
        log.info("Текущий пользователь: {}, роль: {}", email, currentUser.getRole());
        log.info("isAuthor: {}, isAdmin: {}", isAuthor, isAdmin);

        if (!isAuthor && !isAdmin) {
            throw new RuntimeException("Нет прав на удаление этого объявления");
        }

        adRepository.deleteById(id);
        log.info("Объявление {} удалено", id);
    }

    @Override
    @Transactional
    public void updateAdImage(Integer id, String email, MultipartFile image) {
        log.info("Обновление картинки объявления id: {}", id);

        AdEntity entity = adRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Объявление не найдено"));

        // Проверка ПРАВ: только автор
        if (!entity.getAuthor().getEmail().equals(email)) {
            throw new RuntimeException("Нет прав на изменение картинки");
        }

        try {
            if (entity.getImage() != null) {
                fileService.deleteImage(entity.getImage());
            }
            String imagePath = fileService.saveImage(image, "ads");
            entity.setImage(imagePath);
            adRepository.save(entity);

            log.info("Картинка объявления {} обновлена", id);
        } catch (IOException e) {
            log.error("Ошибка при сохранении картинки", e);
            throw new RuntimeException("Не удалось сохранить изображение");
        }
    }

    @Override
    public String getAdImagePath(Integer id) {
        AdEntity entity = adRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Объявление не найдено"));
        return entity.getImage();
    }
}
