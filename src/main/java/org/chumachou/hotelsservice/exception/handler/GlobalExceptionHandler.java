package org.chumachou.hotelsservice.exception.handler;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.chumachou.hotelsservice.exception.HotelNotFoundException;
import org.chumachou.hotelsservice.exception.InvalidHistogramParamException;
import org.chumachou.hotelsservice.exception.model.ErrorCode;
import org.chumachou.hotelsservice.exception.model.ErrorType;
import org.chumachou.hotelsservice.exception.model.ValidationViolation;
import org.chumachou.hotelsservice.filter.CorrelationIdFilter;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.util.List;

/**
 * Глобальный обработчик исключений приложения.
 *
 * <p>Перехватывает все исключения и преобразует их в структурированный ответ
 * формата RFC 9457 Problem Detail ({@link ProblemDetail}).
 *
 * <p>Каждый ответ об ошибке содержит:
 * <ul>
 *   <li>{@code type} — URI, идентифицирующий тип ошибки</li>
 *   <li>{@code status} — HTTP-статус</li>
 *   <li>{@code detail} — человекочитаемое описание</li>
 *   <li>{@code errorCode} — машиночитаемый код из {@link ErrorCode}</li>
 *   <li>дополнительные поля в зависимости от типа ошибки</li>
 * </ul>
 *
 * <p>Catch-all обработчик гарантирует, что внутренние детали реализации
 * никогда не попадут в ответ клиенту.
 *
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final String ERROR_CODE_PROPERTY = "errorCode";
    private static final String VIOLATIONS_PROPERTY = "violations";
    private static final String CORRELATION_ID_PROPERTY = "correlationId";

    /**
     * Обрабатывает ситуацию, когда отель не найден по идентификатору.
     * Возвращает HTTP 404 с идентификатором отсутствующего отеля.
     */
    @ExceptionHandler(HotelNotFoundException.class)
    public ProblemDetail handleHotelNotFound(HotelNotFoundException ex) {
        log.warn("Отель не найден: id={}", ex.getHotelId());
        ProblemDetail problem = buildProblem(ex.getStatus().value(), ErrorType.HOTEL_NOT_FOUND, ex.getMessage(), ex.getErrorCode());
        problem.setProperty("hotelId", ex.getHotelId());
        return problem;
    }

    /**
     * Обрабатывает передачу недопустимого параметра в запросе гистограммы.
     * Возвращает HTTP 400 со списком допустимых значений.
     */
    @ExceptionHandler(InvalidHistogramParamException.class)
    public ProblemDetail handleInvalidHistogramParam(InvalidHistogramParamException ex) {
        log.warn("Недопустимый параметр гистограммы: '{}', допустимые: {}", ex.getParam(), ex.getAllowed());
        ProblemDetail problem = buildProblem(ex.getStatus().value(), ErrorType.INVALID_PARAMETER, ex.getMessage(), ex.getErrorCode());
        problem.setProperty("param", ex.getParam());
        problem.setProperty("allowed", ex.getAllowed());
        return problem;
    }

    /**
     * Обрабатывает ошибки валидации тела запроса ({@code @Valid} на {@code @RequestBody}).
     * Возвращает структурированный список нарушений по полям.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        List<ValidationViolation> violations = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> new ValidationViolation(e.getField(), e.getDefaultMessage()))
                .toList();
        log.debug("Ошибка валидации: {}", violations);
        ProblemDetail problem = buildProblem(400, ErrorType.VALIDATION_FAILED, "Ошибка валидации запроса", ErrorCode.VALIDATION_FAILED);
        problem.setProperty(VIOLATIONS_PROPERTY, violations);
        return problem;
    }

    /**
     * Обрабатывает нарушения ограничений на {@code @RequestParam} и {@code @PathVariable}
     * (аннотация {@code @Validated} на контроллере).
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
        List<ValidationViolation> violations = ex.getConstraintViolations().stream()
                .map(v -> new ValidationViolation(extractFieldName(v), v.getMessage()))
                .toList();
        log.debug("Нарушение ограничений: {}", violations);
        ProblemDetail problem = buildProblem(400, ErrorType.VALIDATION_FAILED, "Ошибка валидации запроса", ErrorCode.VALIDATION_FAILED);
        problem.setProperty(VIOLATIONS_PROPERTY, violations);
        return problem;
    }

    /**
     * Обрабатывает невалидный или отсутствующий JSON в теле запроса.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleNotReadable(HttpMessageNotReadableException ex) {
        log.debug("Некорректное тело запроса: {}", ex.getMessage());
        return buildProblem(400, ErrorType.MALFORMED_REQUEST, "Тело запроса отсутствует или имеет неверный формат", ErrorCode.MALFORMED_REQUEST);
    }

    /**
     * Обрабатывает отсутствие обязательного параметра запроса.
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail handleMissingParam(MissingServletRequestParameterException ex) {
        log.debug("Отсутствует обязательный параметр: {}", ex.getParameterName());
        ProblemDetail problem = buildProblem(400, ErrorType.VALIDATION_FAILED,
                "Отсутствует обязательный параметр: " + ex.getParameterName(), ErrorCode.VALIDATION_FAILED);
        problem.setProperty("parameter", ex.getParameterName());
        return problem;
    }

    /**
     * Обрабатывает несоответствие типа параметра (например, строка вместо числа в пути).
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String detail = "Параметр '%s' должен быть типа %s".formatted(
                ex.getName(),
                ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown");
        log.debug("Несоответствие типа: {}", detail);
        ProblemDetail problem = buildProblem(400, ErrorType.VALIDATION_FAILED, detail, ErrorCode.VALIDATION_FAILED);
        problem.setProperty("parameter", ex.getName());
        return problem;
    }

    /**
     * Обрабатывает вызов эндпоинта с неподдерживаемым HTTP-методом.
     * Возвращает список допустимых методов.
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ProblemDetail handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex) {
        log.debug("Недопустимый HTTP-метод: {}", ex.getMethod());
        ProblemDetail problem = buildProblem(405, ErrorType.METHOD_NOT_ALLOWED,
                "HTTP-метод '%s' не поддерживается для данного эндпоинта".formatted(ex.getMethod()),
                ErrorCode.METHOD_NOT_ALLOWED);
        if (ex.getSupportedMethods() != null) {
            problem.setProperty("allowedMethods", ex.getSupportedMethods());
        }
        return problem;
    }

    /**
     * Перехватывает все необработанные исключения.
     * Логирует полный стектрейс, но возвращает клиенту только общее сообщение.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Непредвиденная ошибка: {}", ex.getMessage(), ex);
        return buildProblem(500, ErrorType.INTERNAL_ERROR,
                "Произошла непредвиденная ошибка. Пожалуйста, попробуйте позже.", ErrorCode.INTERNAL_ERROR);
    }

    /**
     * Создаёт объект {@link ProblemDetail} с заполненными полями type и errorCode.
     */
    private ProblemDetail buildProblem(int status, URI type, String detail, ErrorCode errorCode) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.valueOf(status), detail);
        problem.setType(type);
        problem.setProperty(ERROR_CODE_PROPERTY, errorCode);
        // Добавляем correlationId из MDC, чтобы клиент мог связать ошибку с логами
        String correlationId = MDC.get(CorrelationIdFilter.MDC_KEY);
        if (correlationId != null) {
            problem.setProperty(CORRELATION_ID_PROPERTY, correlationId);
        }
        return problem;
    }

    /**
     * Извлекает имя поля из пути нарушения ограничения.
     * Убирает префикс с именем метода.
     *
     * <p>Пример: {@code "addAmenities.amenities[0].<list element>"} → {@code "amenities[0]"}
     */
    private String extractFieldName(ConstraintViolation<?> violation) {
        String path = violation.getPropertyPath().toString();
        int dotIndex = path.indexOf('.');
        return dotIndex >= 0 ? path.substring(dotIndex + 1) : path;
    }
}
