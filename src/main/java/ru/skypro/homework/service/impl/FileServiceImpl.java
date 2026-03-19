package ru.skypro.homework.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.service.FileService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Реализация сервиса для работы с файлами.
 * Сохраняет, удаляет и загружает изображения на диск.
 */
@Slf4j
@Service
public class FileServiceImpl implements FileService {

    @Value("${images.path:./images}")
    private String imagePath;

    /**
     * Сохраняет файл на диск.
     *
     * @param file загружаемый файл
     * @param subDir поддиректория для сохранения (avatars или ads)
     * @return путь к сохраненному файлу
     * @throws IOException если ошибка при сохранении
     */
    @Override
    public String saveImage(MultipartFile file, String subDir) throws IOException {

        // 1. Формируем полный путь к директории: ./images/avatars или ./images/ad
        Path uploadPath = Paths.get(imagePath, subDir);

        // 2. Создаем директорию, если она еще не существует
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // 3. Генерируем уникальное имя файла, чтобы избежать конфликтов
        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName);

        // 4. Сохраняем файл на диск
        Files.copy(file.getInputStream(), filePath);
        log.info("Файл сохранен: {}", filePath);

        // 5. Возвращаем относительный путь для сохранения в БД
        return "/" + subDir + "/" + fileName;
    }

    /**
     * Удаляет файл с диска.
     *
     * @param filePath путь к файлу
     */
    @Override
    public void deleteImage(String filePath) {
        try {
            // 1. Формируем полный путь к файлу
            Path path = Paths.get(imagePath, filePath);

            // 2. Удаляем файл, если он существует
            Files.deleteIfExists(path);
            log.info("Файл удален: {}", path);
        } catch (IOException e) {
            log.error("Ошибка при удалении файла: {}", e.getMessage());
        }
    }

    /**
     * Получает файл с диска в виде массива байт.
     *
     * @param path путь к файлу
     * @return массив байт изображения
     * @throws IOException если файл не найден или ошибка чтения
     */
    @Override
    public byte[] getImage(String path) throws IOException {
        // 1. Формируем полный путь к файлу
        Path filePath = Paths.get(imagePath, path);

        // 2. Читаем файл в массив байт для отправки клиенту
        return Files.readAllBytes(filePath);
    }
}
