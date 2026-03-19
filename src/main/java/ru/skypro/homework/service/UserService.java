package ru.skypro.homework.service;

import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;

/**
 * Сервис для работы с пользователями.
 */
public interface UserService {

    User getUserById(Integer id);

    User getUserByEmail(String email);

    UpdateUser updateUser(String email, UpdateUser updateUser);

    void updateUserImage(String email, MultipartFile image);

    void setPassword(String email, NewPassword newPassword);

    String getUserImagePath(Integer id);
}
