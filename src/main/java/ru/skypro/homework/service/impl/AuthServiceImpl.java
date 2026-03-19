package ru.skypro.homework.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.skypro.homework.dto.Register;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.AuthService;

/**
 * Реализация сервиса аутентификации и регистрации.
 * Обеспечивает вход в систему и создание новых учетных записей.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder encoder;

    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder encoder) {
        this.userRepository = userRepository;
        this.encoder = encoder;
    }

    /**
     * Выполняет вход пользователя в систему.
     *
     * @param userName логин пользователя (email)
     * @param password пароль
     * @return true если аутентификация успешна, иначе false
     */
    @Override
    public boolean login(String userName, String password) {
        // 1. Ищем пользователя в базе данных по email
        UserEntity user = userRepository.findByEmail(userName).orElse(null);
        // 2. Если пользователь не существует, вход невозможен
        if (user == null) {
            return false;
        }
        // 3. Сравниваем введенный пароль с зашифрованным паролем из БД
        return encoder.matches(password, user.getPassword());
    }

    /**
     * Регистрирует нового пользователя.
     *
     * @param register данные нового пользователя
     * @return true если регистрация успешна, иначе false
     */
    @Override
    public boolean register(Register register) {
        // 1. Проверяем, не занят ли email
        if (userRepository.existsByEmail(register.getUsername())) {
            return false;
        }

        // 2. Создаем новую сущность и заполняем данными
        UserEntity user = new UserEntity();
        user.setEmail(register.getUsername());
        user.setPassword(encoder.encode(register.getPassword()));
        user.setFirstName(register.getFirstName());
        user.setLastName(register.getLastName());
        user.setPhone(register.getPhone());
        user.setRole(register.getRole());

        // 3. Сохраняем в БД
        userRepository.save(user);

        return true;
    }
}
