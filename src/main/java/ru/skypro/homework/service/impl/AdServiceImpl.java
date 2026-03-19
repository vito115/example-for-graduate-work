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

/**
 * Сервис для работы с объявлениями.
 * Создание, редактирование, удаление, получение объявлений.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdServiceImpl implements AdService {

    private final AdRepository adRepository;
    private final UserRepository userRepository;
    private final AdMapper adMapper;
    private final FileService fileService;

    /**
     * Получает список всех объявлений.
     *
     * @return список всех объявлений
     */
    @Override
    public Ads getAllAds() {
        log.info("Получение всех объявлений");
        // 1. Получаем все записи из таблицы ads
        List<AdEntity> entities = adRepository.findAll();

        // 2. Преобразуем каждую сущность в DTO для отправки клиенту
        Ads ads = new Ads();
        ads.setCount(entities.size());

        List<Ad> adDtos = entities.stream()
                .map(adMapper::toDto)
                .collect(Collectors.toList());

        ads.setResults(adDtos);
        return ads;
    }

    /**
     * Получает объявления конкретного пользователя.
     *
     * @param email email пользователя
     * @return список объявлений пользователя
     */
    @Override
    public Ads getAdsByUser(String email) {
        log.info("Получение объявлений пользователя: {}", email);

        // 1. Находим пользователя по email
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        // 2. Находим все объявления этого пользователя
        List<AdEntity> entities = adRepository.findByAuthor(user);

        // 3. Преобразуем в DTO и возвращаем
        Ads ads = new Ads();
        ads.setCount(entities.size());

        List<Ad> adDtos = entities.stream()
                .map(adMapper::toDto)
                .collect(Collectors.toList());
        ads.setResults(adDtos);
        return ads;
    }

    /**
     * Создает новое объявление.
     *
     * @param email email автора
     * @param adDto данные объявления
     * @param image изображение объявления
     * @return созданное объявление
     */
    @Override
    @Transactional
    public Ad addAd(String email, CreateOrUpdateAd adDto, MultipartFile image) {
        log.info("Создание объявления пользователем: {}", email);

        // 1. Находим автора объявления в БД
        UserEntity author = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        // 2. Создаем новую сущность и заполняем данными из DTO
        AdEntity entity = new AdEntity();
        entity.setAuthor(author);
        entity.setTitle(adDto.getTitle());
        entity.setDescription(adDto.getDescription());
        entity.setPrice(adDto.getPrice());

        // 3. Сохраняем загруженное изображение на диск
        try {
            String imagePath = fileService.saveImage(image, "ads");
            entity.setImage(imagePath);
        } catch (IOException e) {
            log.error("Ошибка при сохранении картинки", e);
            throw new RuntimeException("Не удалось сохранить изображение");
        }

        // 4. Сохраняем объявление в БД и возвращаем DTO для ответа
        AdEntity savedEntity = adRepository.save(entity);
        return adMapper.toDto(savedEntity);
    }

    /**
     * Получает детальную информацию об объявлении по ID.
     *
     * @param id идентификатор объявления
     * @return расширенная информация об объявлении
     */
    @Override
    public ExtendedAd getAdById(Integer id) {
        log.info("Получение объявления по id: {}", id);

        // 1. Ищем объявление по ID
        AdEntity entity = adRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Объявление с id " + id +
                        " не найдено"));

        // 2. Возвращаем расширенную информацию (с данными автора)
        return adMapper.toExtendedDto(entity);
    }

    /**
     * Обновляет существующее объявление.
     *
     * @param id идентификатор объявления
     * @param email email пользователя
     * @param adDto новые данные объявления
     * @return обновленное объявление
     */
    @Override
    @Transactional
    public Ad updateAd(Integer id, String email, CreateOrUpdateAd adDto) {
        log.info("Обновление объявления id: {}", id);

        // 1. Находим объявление по ID
        AdEntity entity = adRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Объявление не найдено"));

        // 2. Проверяем, что текущий пользователь является автором объявления
        if (!entity.getAuthor().getEmail().equals(email)) {
            throw new RuntimeException("Нет прав на редактирование этого объявления");
        }

        // 3. Обновляем поля из DTO
        entity.setTitle(adDto.getTitle());
        entity.setDescription(adDto.getDescription());
        entity.setPrice(adDto.getPrice());

        // 4. Сохраняем изменения и возвращаем обновленное объявление
        AdEntity updatedEntity = adRepository.save(entity);
        return adMapper.toDto(updatedEntity);
    }

    /**
     * Удаляет объявление.
     *
     * @param id идентификатор объявления
     * @param email email пользователя
     */
    @Override
    @Transactional
    public void deleteAd(Integer id, String email) {
        log.info("Удаление объявления id: {}", id);

        // 1. Находим объявление по ID
        AdEntity entity = adRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Объявление не найдено"));

        // 2. Находим текущего пользователя для проверки прав
        UserEntity currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        // 3. Проверяем права: автор или админ могут удалять
        boolean isAuthor = entity.getAuthor().getEmail().equals(email);
        boolean isAdmin = currentUser.getRole().name().equals("ADMIN");

        log.info("Автор объявления: {}", entity.getAuthor().getEmail());
        log.info("Роль автора: {}", entity.getAuthor().getRole());
        log.info("Текущий пользователь: {}, роль: {}", email, currentUser.getRole());
        log.info("isAuthor: {}, isAdmin: {}", isAuthor, isAdmin);

        if (!isAuthor && !isAdmin) {
            throw new RuntimeException("Нет прав на удаление этого объявления");
        }

        // 4. Удаляем объявление из БД
        adRepository.deleteById(id);
        log.info("Объявление {} удалено", id);
    }

    /**
     * Обновляет изображение объявления.
     *
     * @param id идентификатор объявления
     * @param email email пользователя
     * @param image новое изображение
     */
    @Override
    @Transactional
    public void updateAdImage(Integer id, String email, MultipartFile image) {
        log.info("Обновление картинки объявления id: {}", id);

        // 1. Находим объявление по ID
        AdEntity entity = adRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Объявление не найдено"));

        // 2. Проверяем, что текущий пользователь является автором
        if (!entity.getAuthor().getEmail().equals(email)) {
            throw new RuntimeException("Нет прав на изменение картинки");
        }

        // 3. Обновляем картинку: удаляем старую, сохраняем новую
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

    /**
     * Получает путь к изображению объявления.
     *
     * @param id идентификатор объявления
     * @return путь к изображению
     */
    @Override
    public String getAdImagePath(Integer id) {
        // Вспомогательный метод для получения пути к картинке
        AdEntity entity = adRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Объявление не найдено"));
        return entity.getImage();
    }
}
