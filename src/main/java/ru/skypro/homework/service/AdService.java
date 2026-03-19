package ru.skypro.homework.service;

import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;

/**
 * Сервис для работы с объявлениями.
 */
public interface AdService {

    Ads getAllAds();

    Ads getAdsByUser(String email);

    Ad addAd(String email, CreateOrUpdateAd ad, MultipartFile image);

    ExtendedAd getAdById(Integer id);

    Ad updateAd(Integer id, String email, CreateOrUpdateAd ad);

    void deleteAd(Integer id, String email);

    void updateAdImage(Integer id, String email, MultipartFile image);

    String getAdImagePath(Integer id);
}
