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

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder encoder;
    private final FileService fileService;

    @Override
    public User getUserById(Integer id) {
        log.info("Получение пользователя по id: {}", id);

        // 1. Ищем в БД
        UserEntity entity = userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь с id "
                        + id + " не найден"));

        // 2. Преобразуем Entity -> DTO через маппер
        return userMapper.toDto(entity);
    }

    @Override
    public User getUserByEmail(String email) {
        log.info("Получение пользователя по email: {}", email);

        // 1. Ищем в БД
        UserEntity entity = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь с email "
                        + email + " не найден"));

        // 2. Преобразуем Entity -> DTO через маппер
        return userMapper.toDto(entity);
    }

    @Override
    @Transactional
    public UpdateUser updateUser(String email, UpdateUser updateUser) {
        log.info("Обновление пользователя: {}", email);

        UserEntity entity = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));

        entity.setFirstName(updateUser.getFirstName());
        entity.setLastName(updateUser.getLastName());
        entity.setPhone(updateUser.getPhone());

        userRepository.save(entity);

        return updateUser;
    }

    @Override
    @Transactional
    public void updateUserImage(String email, MultipartFile image) {
        log.info("Обновление автара пользователя: {}", email);

        UserEntity entity = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));

        try {
            if (entity.getImage() != null) {
                fileService.deleteImage(entity.getImage());
            }

            String imagePath = fileService.saveImage(image, "avatars");
            entity.setImage(imagePath);
            userRepository.save(entity);

            log.info("Аватар пользователя {} обновлен", email);
        } catch (IOException e) {
            log.error("Ошибка при сохранении аватара: {}", e);
            throw new RuntimeException("Не удалось сохранить изображение");
        }
    }

    @Override
    public String getUserImagePath(Integer id) {
        UserEntity entity = userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
        return entity.getImage();
    }

    @Override
    @Transactional
    public void setPassword(String email, NewPassword newPassword) {
        log.info("Смена пароля для пользователя: {}", email);

        UserEntity entity = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));

        if (!encoder.matches(newPassword.getCurrentPassword(), entity.getPassword())) {

            log.warn("Неверный текущий пароль для пользователя: {}", email);
            throw new IllegalArgumentException("Неверный текущий пароль");
        }

        entity.setPassword(encoder.encode(newPassword.getNewPassword()));
        userRepository.save(entity);

        log.info("Пароль успешно изменен для пользователя: {}", email);
    }
}
