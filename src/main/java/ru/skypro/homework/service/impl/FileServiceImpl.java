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

@Slf4j
@Service
public class FileServiceImpl implements FileService {

    @Value("${images.path:./images}")
    private String imagePath;

    @Override
    public String saveImage(MultipartFile file, String subDir) throws IOException {

        Path uploadPath = Paths.get(imagePath, subDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName);

        Files.copy(file.getInputStream(), filePath);

        log.info("Файл сохранен: {}", filePath);

        return "/" + subDir + "/" + fileName;
    }

    @Override
    public void deleteImage(String filePath) {
        try {
            Path path = Paths.get(imagePath, filePath);
            Files.deleteIfExists(path);
            log.info("Файл удален: {}", path);
        } catch (IOException e) {
            log.error("Ошибка при удалении файла: {}", e.getMessage());
        }
    }

    @Override
    public byte[] getImage(String path) throws IOException {
        Path filePath = Paths.get(imagePath, path);
        return Files.readAllBytes(filePath);
    }
}
