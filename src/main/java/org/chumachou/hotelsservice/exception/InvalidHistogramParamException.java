package org.chumachou.hotelsservice.exception;

import org.chumachou.hotelsservice.exception.model.ErrorCode;
import org.springframework.http.HttpStatus;

import java.util.Set;

/**
 * Выбрасывается, когда в запросе гистограммы передан неизвестный параметр группировки.
 *
 * <p>Возвращает HTTP 400 Bad Request вместе со списком допустимых значений.
 *
 */
public class InvalidHistogramParamException extends ApplicationException {

    /**
     * Переданный клиентом недопустимый параметр.
     */
    private final String param;

    /**
     * Множество допустимых значений параметра.
     */
    private final Set<String> allowed;

    /**
     * @param param   переданный недопустимый параметр
     * @param allowed множество допустимых значений
     */
    public InvalidHistogramParamException(String param, Set<String> allowed) {
        super("Unknown histogram parameter: '%s'. Allowed: %s".formatted(param, allowed),
                HttpStatus.BAD_REQUEST, ErrorCode.INVALID_PARAMETER);
        this.param = param;
        this.allowed = allowed;
    }

    public String getParam() {
        return param;
    }

    public Set<String> getAllowed() {
        return allowed;
    }
}
