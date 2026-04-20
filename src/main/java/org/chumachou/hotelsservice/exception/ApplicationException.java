package org.chumachou.hotelsservice.exception;

import org.chumachou.hotelsservice.exception.model.ErrorCode;
import org.springframework.http.HttpStatus;

/**
 * Базовый класс для всех бизнес-исключений приложения.
 *
 * <p>Каждое исключение несёт в себе HTTP-статус и машиночитаемый код ошибки,
 * что позволяет {@code GlobalExceptionHandler} обрабатывать их единообразно
 * без привязки к конкретным подклассам.
 *
 * <p>Все бизнес-исключения наследуются от этого класса.
 *
 * @see org.chumachou.hotelsservice.exception.handler.GlobalExceptionHandler
 */
public abstract class ApplicationException extends RuntimeException {

    /**
     * HTTP-статус, который будет возвращён клиенту.
     */
    private final HttpStatus status;

    /**
     * Машиночитаемый код ошибки для программной обработки на стороне клиента.
     */
    private final ErrorCode errorCode;

    /**
     * @param message   человекочитаемое описание ошибки
     * @param status    HTTP-статус ответа
     * @param errorCode код ошибки из {@link ErrorCode}
     */
    protected ApplicationException(String message, HttpStatus status, ErrorCode errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
