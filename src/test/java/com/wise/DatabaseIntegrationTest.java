package com.wise;  // тест лежит в корневом пакете проекта, рядом с WiseBackendApplicationTests

import com.wise.support.AbstractIntegrationTest;  // наш базовый класс: даёт приложение, тестовый профиль и базу в контейнере
import org.junit.jupiter.api.Test;  // аннотация JUnit 5, помечает метод как тест
import org.springframework.beans.factory.annotation.Autowired;  // просит Spring подставить готовый объект в поле
import org.springframework.jdbc.core.JdbcTemplate;  // помощник Spring: отправляет в базу обычный SQL и возвращает ответ

import static org.assertj.core.api.Assertions.assertThat;  // проверки AssertJ: assertThat(значение).что-то-проверить

// Проверяет, что тесты работают с настоящей базой: версия PostgreSQL 17 и миграция V1 (citext) накатилась.
// Своих аннотаций не добавляем, чтобы попасть в тот же контекст и не поднимать вторую базу.
class DatabaseIntegrationTest extends AbstractIntegrationTest {

    @Autowired  // Spring сам положит сюда JdbcTemplate, подключённый к базе в контейнере
    private JdbcTemplate jdbcTemplate; // задача: взять строку с обычным SQL, отправить в базу и вернуть ответ.

    @Test
    void postgresVersionIs17() {
        // спрашиваем у базы её версию; если кто-то поменяет образ в TestcontainersConfiguration, тест упадёт
        assertThat(jdbcTemplate.queryForObject("SHOW server_version", String.class))
                .startsWith("17");  // ответ вида "17.x", поэтому проверяем только начало строки
    }

    @Test
    void citextExtensionIsInstalled() {
        // pg_extension: системная таблица со списком установленных расширений; считаем строки с citext
        assertThat(jdbcTemplate.queryForObject("SELECT count(1) FROM pg_extension WHERE extname = 'citext'", Integer.class))
                .isEqualTo(1);  // 1 = Flyway накатил V1 и citext установлен, 0 = миграция не сработала
    }
}
