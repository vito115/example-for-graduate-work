package ru.skypro.homework.service;


import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Сервис для работы с файлами.
 */
public interface FileService {

    String saveImage(MultipartFile file, String subDir) throws IOException;

    void deleteImage(String filePath);

    byte[] getImage(String path) throws IOException;
}
