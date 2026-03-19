package ru.skypro.homework;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Главный класс приложения.
 * Точка входа для запуска Spring Boot приложения.
 */
@SpringBootApplication

/**
 * Запускает приложение.
 *
 * @param args аргументы командной строки
 */
public class HomeworkApplication {
  public static void main(String[] args) {
    SpringApplication.run(HomeworkApplication.class, args);
  }

}
