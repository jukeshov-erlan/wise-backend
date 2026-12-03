package com.wise.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("WISE API")
                .version("0.1.0")
                .description("Бэкенд платформы WISE для сопровождения студентов при поступлении в зарубежные университеты"));
    }

}
