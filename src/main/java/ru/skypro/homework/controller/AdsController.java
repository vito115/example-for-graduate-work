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

@Slf4j
@CrossOrigin(value = "http://localhost:3000")
@RestController
@RequestMapping("/ads")
@RequiredArgsConstructor
public class AdsController {

    private final AdService adService;

    @GetMapping
    public ResponseEntity<Ads> getAllAds() {
        log.info("Запрос на получение всех объявлений");

        Ads ads = adService.getAllAds();
        return ResponseEntity.ok(ads);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Ad> addAd(
            @RequestPart("properties") CreateOrUpdateAd properties,
            @RequestPart("image") MultipartFile image, Authentication authentication) {
        String email = authentication.getName();
        log.info("Создание нового объявления пользователем: {}", email);

        Ad ad = adService.addAd(email, properties, image);
        return ResponseEntity.status(HttpStatus.CREATED).body(ad);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExtendedAd> getAd(@PathVariable Integer id) {
        log.info("Запрос объявления по id: {}", id);

        ExtendedAd ad = adService.getAdById(id);
        return ResponseEntity.ok(ad);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAd(@PathVariable Integer id,
                                      Authentication authentication) {
        String email = authentication.getName();
        log.info("Удаление объявления id: {} пользователем: {}", id, email);

        adService.deleteAd(id, email);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Ad> updateAd(@PathVariable Integer id,
                                       @RequestBody CreateOrUpdateAd ad,
                                       Authentication authentication) {
        String email = authentication.getName();
        log.info("Обновление объявления id: {} пользователем: {}", id, email);

        Ad updatedAd = adService.updateAd(id, email, ad);
        return ResponseEntity.ok(updatedAd);
    }

    @GetMapping("/me")
    public ResponseEntity<Ads> getAdsMe(Authentication authentication) {
        String email = authentication.getName();
        log.info("Запрос объявлений пользователя: {}", email);

        Ads ads = adService.getAdsByUser(email);
        return ResponseEntity.ok(ads);
    }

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
