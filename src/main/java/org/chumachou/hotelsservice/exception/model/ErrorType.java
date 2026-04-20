package org.chumachou.hotelsservice.exception.model;

import java.net.URI;

/**
 * URI-идентификаторы типов ошибок в формате RFC 9457 Problem Detail.
 *
 * <p>Каждый URI уникально идентифицирует тип ошибки и может указывать
 * на страницу документации с описанием причин и способов устранения.
 *
 */
public final class ErrorType {

    /**
     * Отель не найден.
     */
    public static final URI HOTEL_NOT_FOUND = URI.create("https://hotels-service/errors/hotel-not-found");

    /**
     * Ошибка валидации входных данных.
     */
    public static final URI VALIDATION_FAILED = URI.create("https://hotels-service/errors/validation-failed");

    /**
     * Недопустимый параметр запроса.
     */
    public static final URI INVALID_PARAMETER = URI.create("https://hotels-service/errors/invalid-parameter");

    /**
     * Некорректное тело запроса.
     */
    public static final URI MALFORMED_REQUEST = URI.create("https://hotels-service/errors/malformed-request");

    /**
     * HTTP-метод не поддерживается.
     */
    public static final URI METHOD_NOT_ALLOWED = URI.create("https://hotels-service/errors/method-not-allowed");

    /**
     * Внутренняя ошибка сервера.
     */
    public static final URI INTERNAL_ERROR = URI.create("https://hotels-service/errors/internal-error");

    private ErrorType() {
    }
}
