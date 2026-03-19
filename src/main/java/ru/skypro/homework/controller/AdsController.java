package ru.skypro.homework.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;
import ru.skypro.homework.service.AdService;
import ru.skypro.homework.service.FileService;

import java.io.IOException;

@Slf4j
@CrossOrigin(value = "http://localhost:3000")
@RestController
@RequestMapping("/ads")
@RequiredArgsConstructor
/**
 * Контроллер для работы с объявлениями.
 * Обрабатывает запросы на создание, просмотр, обновление и удаление объявлений,
 * а также загрузку и получение изображений.
 */
public class AdsController {

    private final AdService adService;
    private final FileService fileService;

    /**
     * Получает список всех объявлений.
     * Доступно без авторизации.
     */
    @GetMapping
    public ResponseEntity<Ads> getAllAds() {
        log.info("Запрос на получение всех объявлений");

        Ads ads = adService.getAllAds();
        return ResponseEntity.ok(ads);
    }

    /**
     * Создает новое объявление.
     * Принимает данные объявления и изображение.
     * Доступно только авторизованным пользователям.
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Ad> addAd(
            @RequestPart("properties") CreateOrUpdateAd properties,
            @RequestPart("image") MultipartFile image, Authentication authentication) {
        String email = authentication.getName();
        log.info("Создание нового объявления пользователем: {}", email);

        Ad ad = adService.addAd(email, properties, image);
        return ResponseEntity.status(HttpStatus.CREATED).body(ad);
    }

    /**
     * Получает детальную информацию об объявлении по ID.
     * Доступно без авторизации.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ExtendedAd> getAd(@PathVariable Integer id) {
        log.info("Запрос объявления по id: {}", id);

        ExtendedAd ad = adService.getAdById(id);
        return ResponseEntity.ok(ad);
    }

    /**
     * Удаляет объявление.
     * Доступно автору объявления или администратору.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAd(@PathVariable Integer id,
                                      Authentication authentication) {
        String email = authentication.getName();
        log.info("Удаление объявления id: {} пользователем: {}", id, email);

        adService.deleteAd(id, email);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /**
     * Обновляет существующее объявление.
     * Доступно только автору объявления.
     */
    @PatchMapping("/{id}")
    public ResponseEntity<Ad> updateAd(@PathVariable Integer id,
                                       @RequestBody CreateOrUpdateAd ad,
                                       Authentication authentication) {
        String email = authentication.getName();
        log.info("Обновление объявления id: {} пользователем: {}", id, email);

        Ad updatedAd = adService.updateAd(id, email, ad);
        return ResponseEntity.ok(updatedAd);
    }

    /**
     * Получает объявления текущего пользователя.
     * Доступно только авторизованным пользователям.
     */
    @GetMapping("/me")
    public ResponseEntity<Ads> getAdsMe(Authentication authentication) {
        String email = authentication.getName();
        log.info("Запрос объявлений пользователя: {}", email);

        Ads ads = adService.getAdsByUser(email);
        return ResponseEntity.ok(ads);
    }

    /**
     * Получает изображение объявления по ID.
     * Возвращает картинку для отображения на фронтенде.
     */
    @GetMapping(value = "/{id}/image", produces = {MediaType.IMAGE_PNG_VALUE, MediaType.IMAGE_JPEG_VALUE})
    public ResponseEntity<byte[]> getAdImage(@PathVariable Integer id) {
        log.info("Запрос картинки объявления id: {}", id);

        try {
            String imagePath = adService.getAdImagePath(id);
            log.info("Физический путь к картинке: {}", imagePath);

        if (imagePath == null) {
            log.warn("У объявления {} нет картинки", id);
            return ResponseEntity.notFound().build();
        }
            byte[] image = fileService.getImage(imagePath);
            return ResponseEntity.ok(image);

        } catch (IOException e) {
            log.error("Ошибка загрузки картинки объявления {}: {}", id, e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Обновляет изображение объявления.
     * Доступно только автору объявления.
     */
    @PatchMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<byte[]> updateImage(
            @PathVariable Integer id,
            @RequestParam("image") MultipartFile image,
            Authentication authentication) {
        String email = authentication.getName();
        log.info("Обновление картинки объявления id: {} пользователем: {}", id, email);

        adService.updateAdImage(id, email, image);
        return ResponseEntity.ok(new byte[0]);
    }
}
