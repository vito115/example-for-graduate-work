package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.mapper.UserMapper;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.FileService;
import ru.skypro.homework.service.UserService;

import java.io.IOException;

/**
 * Реализация сервиса для работы с пользователями.
 * Управляет профилями, аватарами и паролями пользователей.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder encoder;
    private final FileService fileService;

    /**
     * Получает пользователя по ID.
     *
     * @param id идентификатор пользователя
     * @return DTO с данными пользователя
     */
    @Override
    public User getUserById(Integer id) {
        log.info("Получение пользователя по id: {}", id);

        // 1. Ищем пользователя по ID
        UserEntity entity = userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь с id "
                        + id + " не найден"));

        // 2. Преобразуем в DTO и возвращаем
        return userMapper.toDto(entity);
    }

    /**
     * Получает пользователя по email.
     *
     * @param email email пользователя
     * @return DTO с данными пользователя
     */
    @Override
    public User getUserByEmail(String email) {
        log.info("Получение пользователя по email: {}", email);

        // 1. Ищем пользователя по email
        UserEntity entity = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь с email "
                        + email + " не найден"));

        // 2. Преобразуем в DTO и возвращаем
        return userMapper.toDto(entity);
    }

    /**
     * Обновляет данные пользователя.
     *
     * @param email email пользователя
     * @param updateUser новые данные (имя, фамилия, телефон)
     * @return обновленные данные
     */
    @Override
    @Transactional
    public UpdateUser updateUser(String email, UpdateUser updateUser) {
        log.info("Обновление пользователя: {}", email);

        // 1. Находим пользователя в БД
        UserEntity entity = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));

        // 2. Обновляем поля, которые могут быть изменены
        entity.setFirstName(updateUser.getFirstName());
        entity.setLastName(updateUser.getLastName());
        entity.setPhone(updateUser.getPhone());

        // 3. Сохраняем изменения
        userRepository.save(entity);

        // 4. Возвращаем обновленные данные
        return updateUser;
    }

    /**
     * Обновляет аватар пользователя.
     *
     * @param email email пользователя
     * @param image новый файл аватара
     */
    @Override
    @Transactional
    public void updateUserImage(String email, MultipartFile image) {
        log.info("Обновление автара пользователя: {}", email);

        // 1. Находим пользователя
        UserEntity entity = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));

        try {
            // 2. Если у пользователя уже был аватар, удаляем старый файл
            if (entity.getImage() != null) {
                fileService.deleteImage(entity.getImage());
            }

            // 3. Сохраняем новый аватар на диск
            String imagePath = fileService.saveImage(image, "avatars");

            // 4. Обновляем путь в БД
            entity.setImage(imagePath);
            userRepository.save(entity);

            log.info("Аватар пользователя {} обновлен", email);
        } catch (IOException e) {
            log.error("Ошибка при сохранении аватара: {}", e);
            throw new RuntimeException("Не удалось сохранить изображение");
        }
    }
    /**
     * Получает путь к аватару пользователя.
     *
     * @param id идентификатор пользователя
     * @return путь к файлу аватара
     */
    @Override
    public String getUserImagePath(Integer id) {
        // Вспомогательный метод для получения пути к аватару
        UserEntity entity = userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
        return entity.getImage();
    }

    /**
     * Изменяет пароль пользователя.
     *
     * @param email email пользователя
     * @param newPassword данные с текущим и новым паролем
     */
    @Override
    @Transactional
    public void setPassword(String email, NewPassword newPassword) {
        log.info("Смена пароля для пользователя: {}", email);

        // 1. Находим пользователя
        UserEntity entity = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));

        // 2. Проверяем, что текущий пароль введен верно
        if (!encoder.matches(newPassword.getCurrentPassword(), entity.getPassword())) {

            log.warn("Неверный текущий пароль для пользователя: {}", email);
            throw new IllegalArgumentException("Неверный текущий пароль");
        }

        // 3. Шифруем и сохраняем новый пароль
        entity.setPassword(encoder.encode(newPassword.getNewPassword()));
        userRepository.save(entity);

        log.info("Пароль успешно изменен для пользователя: {}", email);
    }
}
