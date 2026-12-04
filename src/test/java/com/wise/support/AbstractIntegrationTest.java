package com.wise.support;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;


//базовый класс для всех интеграционных тестов.
// Любой тест, который от него наследуется, получает эти 4 аннотации автоматически этот класс — общая основа.
// Унаследовался от него, и тест сразу получает запущенное приложение, тестовые настройки и настоящую базу в коробке.
@SpringBootTest
//говорит: «перед тестами запусти всё приложение целиком» поднимает полный контекст приложения (контроллеры, сервисы, репозитории, конфигурацию Spring)
@ActiveProfiles("test")  //читает файл application-test.yml
@Import(TestcontainersConfiguration.class) //подключает конфигурацию с Testcontainers
@AutoConfigureMockMvc //создаёт MockMvc для запросов в контроллеры без запуска сервера
public abstract class AbstractIntegrationTest {  // от него наследуются остальные интеграционные тесты
}
