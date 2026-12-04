package com.wise.support;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;


//инструкция для Spring, как в тестах сделать коробку с базой. описывает: «нужна коробка с PostgreSQL из образа postgres:17». А создаёт и запускает её Spring, когда начинаются тесты.
@TestConfiguration(proxyBeanMethods = false)
//сообщает Spring, что этот класс содержит дополнительную конфигурацию, предназначенную для тестов.
public class TestcontainersConfiguration {
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17");

    @Bean
    @ServiceConnection
        // нужен, чтобы Spring узнал у коробки, куда стучаться(адрес) и с каким логином и паролем.
    PostgreSQLContainer postgresContainer() {
        return POSTGRES;
    }
}
