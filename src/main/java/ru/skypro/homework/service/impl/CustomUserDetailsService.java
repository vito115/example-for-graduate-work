package ru.skypro.homework.service.impl;

import org.springframework.security.core.userdetails.UserDetailsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.repository.UserRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("ЗАГРУЗКА ПОЛЬЗОВАТЕЛЯ: {}", username);

        UserEntity user = userRepository.findByEmail(username)
                .orElseThrow(() -> {
                    log.error("Пользователь НЕ НАЙДЕН: {}", username);
                    return new UsernameNotFoundException("Пользователь не найден: " + username);
                });

        log.info("Пользователь НАЙДЕН: {}, роль: {}", user.getEmail(), user.getRole());

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
    }
}
