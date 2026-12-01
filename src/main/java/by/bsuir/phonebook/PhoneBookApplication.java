package by.bsuir.phonebook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Лабораторная работа 1. Вариант 16 — "Телефонная книга".
 * Приложение демонстрирует решение одной задачи в двух стилях:
 *  - пакет structural — процедурно-структурный подход (JdbcTemplate + статические функции);
 *  - пакет oop        — объектно-ориентированный подход (сущность, репозиторий, сервис).
 */
@SpringBootApplication
public class PhoneBookApplication {

    public static void main(String[] args) {
        SpringApplication.run(PhoneBookApplication.class, args);
    }
}
