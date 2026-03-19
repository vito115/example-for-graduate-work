package ru.skypro.homework.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.service.FileService;
import ru.skypro.homework.service.UserService;

import java.io.IOException;

@Slf4j
@CrossOrigin(value = "http://localhost:3000")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
/**
 * Контроллер для работы с пользователями.
 * Обрабатывает запросы на получение, обновление профиля,
 * смену пароля и загрузку аватара.
 */
public class UserController {

    private final UserService userService;
    private final FileService fileService;

    /**
     * Смена пароля текущего пользователя.
     * Проверяет текущий пароль и устанавливает новый.
     */
    @PostMapping("/set_password")
    public ResponseEntity<?> setPassword(@RequestBody NewPassword newPassword,
                                         Authentication authentication) {
        String email = authentication.getName();
        log.info("Запрос на смену пароля от пользователя: {}", email);
        userService.setPassword(email, newPassword);
        return ResponseEntity.ok().build();
    }

    /**
     * Получает информацию о текущем пользователе.
     */
    @GetMapping("/me")
    public ResponseEntity<User> getUser(Authentication authentication) {
        String email = authentication.getName();
        log.info("Запрос информации о пользователе: {}", email);

        User user = userService.getUserByEmail(email);
        return ResponseEntity.ok(user);
    }

    /**
     * Обновляет данные текущего пользователя.
     * Можно изменить имя, фамилию и телефон.
     */
    @PatchMapping("/me")
    public ResponseEntity<UpdateUser> updateUser(@RequestBody UpdateUser updateUser,
                                                 Authentication authentication) {
        String email = authentication.getName();
        log.info("Обновление данных пользователя: {}", email);

        UpdateUser updatedUser = userService.updateUser(email, updateUser);
        return ResponseEntity.ok(updatedUser);
    }

    /**
     * Обновляет аватар текущего пользователя.
     * Принимает файл изображения в формате multipart/form-data.
     */
    @PatchMapping(value = "/me/image", consumes = "multipart/form-data")
    public ResponseEntity<?> updateUserImage(@RequestParam("image") MultipartFile image,
                                             Authentication authentication) {
        String email = authentication.getName();
        log.info("Обновление аватара пользователя: {}", email);

        userService.updateUserImage(email, image);
        return ResponseEntity.ok().build();
    }

    /**
     * Получает аватар пользователя по его ID.
     * Возвращает изображение для отображения на фронтенде.
     */
    @GetMapping(value = "/{id}/image", produces = {MediaType.IMAGE_PNG_VALUE, MediaType.IMAGE_JPEG_VALUE})
    public ResponseEntity<byte[]> getUserImage(@PathVariable Integer id) {
        log.info("Запрос аватара пользователя id: {}", id);

        User user = userService.getUserById(id);
        String imagePath = user.getImage();

        String physicalPath = userService.getUserImagePath(id);

        try {
            byte[] image = fileService.getImage(physicalPath);
            return ResponseEntity.ok(image);
        } catch (IOException e) {
            log.error("Ошибка загрузки аватара пользователя", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
