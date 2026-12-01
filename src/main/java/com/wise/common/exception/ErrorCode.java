package com.wise.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    BAD_REQUEST(HttpStatus.BAD_REQUEST, "Некорректный запрос"),
    VALIDATION_FAILED(HttpStatus.UNPROCESSABLE_CONTENT, "Данные не прошли проверку"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "Не найдено"),
    CONFLICT(HttpStatus.CONFLICT, "Конфликт данных"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Внутренняя ошибка сервера");

    private final HttpStatus status;
    private final String title;

    ErrorCode(HttpStatus status, String title) {
        this.status = status;
        this.title = title;
    }

}
