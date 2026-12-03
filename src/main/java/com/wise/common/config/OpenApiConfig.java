package com.wise.common.config;

import com.wise.common.exception.ErrorCode;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.ArraySchema;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class OpenApiConfig {

    static final String PROBLEM_DETAIL = "ProblemDetail";
    static final String PROBLEM_JSON = "application/problem+json";

    @Bean
    OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("WISE API")
                        .version("0.1.0")
                        .description("Бэкенд платформы WISE для сопровождения студентов при поступлении в зарубежные университеты"));
    }

    // springdoc вызывает этот код, когда собирает описание API.
    // Кладёт схему ProblemDetail на полку и прикрепляет ошибки к каждому эндпоинту.
    // Ответы, которые эндпоинт описал сам, не перезаписываются.
    @Bean
    GlobalOpenApiCustomizer problemDetailCustomizer() {
        return openApi -> {
            if (openApi.getComponents() == null) {
                openApi.components(new Components());
            }
            openApi.getComponents().addSchemas(PROBLEM_DETAIL, problemDetailSchema());

            if (openApi.getPaths() == null) {
                return;
            }
            for (PathItem pathItem : openApi.getPaths().values()) {
                for (Operation operation : pathItem.readOperations()) {
                    if (operation.getResponses() == null) {
                        operation.setResponses(new ApiResponses());
                    }
                    for (ErrorCode errorCode : ErrorCode.values()) {
                        String status = String.valueOf(errorCode.getStatus().value());
                        operation.getResponses().putIfAbsent(status, errorResponse(errorCode));
                    }
                }
            }
        };
    }

    private Schema<?> problemDetailSchema() {
        Schema<?> fieldSchema = new ObjectSchema()
                .addProperty("field", new StringSchema()
                        .description("Название поля запроса, которое не прошло проверку")
                        .example("email"))
                .addProperty("message", new StringSchema()
                        .description("Что не так с этим полем, текст для пользователя")
                        .example("Некорректный формат email"));

        return new ObjectSchema()
                .description("Единый формат ошибки WISE")
                .addProperty("type", new StringSchema()
                        .description("Ссылка на тип ошибки, у нас всегда about:blank")
                        .example("about:blank"))
                .addProperty("title", new StringSchema()
                        .description("Короткое название ошибки")
                        .example(ErrorCode.NOT_FOUND.getTitle()))
                .addProperty("status", new IntegerSchema()
                        .description("HTTP-код ошибки")
                        .example(404))
                .addProperty("detail", new StringSchema()
                        .description("Понятное описание ошибки, можно показать пользователю")
                        .example("Студент не найден"))
                .addProperty("instance", new StringSchema()
                        .description("Адрес запроса, на котором случилась ошибка")
                        .example("/api/v1/students/123"))
                .addProperty("code", new StringSchema()
                        .description("Код ошибки WISE. Возможные значения: BAD_REQUEST, VALIDATION_FAILED, NOT_FOUND, CONFLICT, INTERNAL_ERROR")
                        .example(ErrorCode.NOT_FOUND.name()))
                .addProperty("errors", new ArraySchema()
                        .items(fieldSchema)
                        .description("Ошибки по полям, есть только у ошибки 422"));
    }

    private ApiResponse errorResponse(ErrorCode errorCode) {
        Map<String, Object> example = new LinkedHashMap<>();
        example.put("type", "about:blank");
        example.put("title", errorCode.getTitle());
        example.put("status", errorCode.getStatus().value());
        example.put("detail", exampleDetail(errorCode));
        example.put("instance", "/api/v1/students/123");
        example.put("code", errorCode.name());
        if (errorCode == ErrorCode.VALIDATION_FAILED) {
            example.put("errors", List.of(Map.of("field", "email", "message", "Некорректный формат email")));
        }

        MediaType mediaType = new MediaType()
                .schema(new Schema<>().$ref("#/components/schemas/" + PROBLEM_DETAIL))
                .example(example);

        return new ApiResponse()
                .description(errorCode.getTitle())
                .content(new Content().addMediaType(PROBLEM_JSON, mediaType));
    }

    private String exampleDetail(ErrorCode errorCode) {
        return switch (errorCode) {
            case BAD_REQUEST -> "Некорректный формат JSON в теле запроса";
            case VALIDATION_FAILED -> "Проверьте выделенные поля";
            case NOT_FOUND -> "Студент не найден";
            case CONFLICT -> "Пользователь с таким email уже существует";
            case INTERNAL_ERROR -> "Что-то пошло не так. Попробуйте позже.";
        };
    }
}
