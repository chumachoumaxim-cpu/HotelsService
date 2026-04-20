package org.chumachou.hotelsservice.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Фильтр, обеспечивающий сквозную трассировку запросов через Correlation ID.
 *
 * <p>Логика работы:
 * <ol>
 *   <li>Читает заголовок {@value #CORRELATION_ID_HEADER} из входящего запроса.</li>
 *   <li>Если заголовок отсутствует — генерирует новый UUID.</li>
 *   <li>Помещает ID в {@link MDC} под ключом {@value #MDC_KEY} — он автоматически
 *       появляется во всех лог-сообщениях текущего потока.</li>
 *   <li>Добавляет ID в заголовок ответа, чтобы клиент мог использовать его
 *       при обращении в поддержку.</li>
 *   <li>Очищает MDC после завершения запроса во избежание утечек в пуле потоков.</li>
 * </ol>
 */
@Component
public class CorrelationIdFilter extends OncePerRequestFilter {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    public static final String MDC_KEY = "correlationId";

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        String correlationId = request.getHeader(CORRELATION_ID_HEADER);

        if (!StringUtils.hasText(correlationId)) {
            correlationId = UUID.randomUUID().toString();
        }

        MDC.put(MDC_KEY, correlationId);
        response.setHeader(CORRELATION_ID_HEADER, correlationId);

        try {
            filterChain.doFilter(request, response);
        } finally {
            // Обязательная очистка — потоки переиспользуются в пуле
            MDC.remove(MDC_KEY);
        }
    }
}
