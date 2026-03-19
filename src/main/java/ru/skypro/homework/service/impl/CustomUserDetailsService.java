package ru.skypro.homework.service.impl;

import org.springframework.security.core.userdetails.UserDetailsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.repository.UserRepository;

/**
 * Сервис для загрузки данных пользователя при аутентификации.
 * Реализует интерфейс UserDetailsService для интеграции со Spring Security.
 * Этот сервис автоматически вызывается Spring Security каждый раз,
 * когда пользователь пытается войти в систему.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Загружает пользователя по email для аутентификации.
     * Используется Spring Security при входе в систему.
     *
     * @param username email пользователя
     * @return объект UserDetails с данными пользователя
     * @throws UsernameNotFoundException если пользователь не найден
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("ЗАГРУЗКА ПОЛЬЗОВАТЕЛЯ: {}", username);

        // 1. Ищем пользователя в БД по email
        UserEntity user = userRepository.findByEmail(username)
                .orElseThrow(() -> {
                    log.error("Пользователь НЕ НАЙДЕН: {}", username);
                    return new UsernameNotFoundException("Пользователь не найден: " + username);
                });

        log.info("Пользователь НАЙДЕН: {}, роль: {}", user.getEmail(), user.getRole());

        // 2. Преобразуем нашу сущность UserEntity в объект UserDetails,
        // который понимает Spring Security
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
    }
}
