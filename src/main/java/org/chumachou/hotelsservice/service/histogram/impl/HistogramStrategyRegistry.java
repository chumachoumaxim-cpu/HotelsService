package org.chumachou.hotelsservice.service.histogram.impl;

import org.chumachou.hotelsservice.entity.Hotel;
import org.chumachou.hotelsservice.exception.InvalidHistogramParamException;
import org.chumachou.hotelsservice.service.histogram.HistogramStrategy;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Реестр стратегий гистограмм.
 *
 * <p>При старте приложения Spring автоматически инжектирует все бины,
 * реализующие {@link HistogramStrategy}, и регистрирует их в карте по имени параметра.
 *
 * <p>Диспетчеризация запроса к нужной стратегии происходит в методе {@link #compute}.
 * Добавление новой группировки не требует изменения этого класса —
 * достаточно создать новую реализацию {@link HistogramStrategy} и зарегистрировать
 * её как Spring-бин (через {@code @Component} или {@code @Bean} в конфигурации).
 *
 */
@Component
public class HistogramStrategyRegistry {

    /**
     * Карта: имя параметра (в нижнем регистре) → стратегия.
     */
    private final Map<String, HistogramStrategy> strategies;

    /**
     * Конструктор собирает все бины {@link HistogramStrategy} из контекста Spring.
     *
     * @param strategyList список всех зарегистрированных стратегий
     */
    public HistogramStrategyRegistry(List<HistogramStrategy> strategyList) {
        this.strategies = strategyList.stream()
                .collect(Collectors.toMap(
                        s -> s.getParam().toLowerCase(),
                        Function.identity()
                ));
    }

    /**
     * Находит стратегию по имени параметра и вычисляет гистограмму.
     *
     * @param param  имя параметра группировки (регистронезависимо)
     * @param hotels список отелей для вычисления
     * @return карта: значение параметра → количество отелей
     * @throws InvalidHistogramParamException если параметр не поддерживается
     */
    public Map<String, Long> compute(String param, List<Hotel> hotels) {
        HistogramStrategy strategy = strategies.get(param.toLowerCase());
        if (strategy == null) {
            throw new InvalidHistogramParamException(param, strategies.keySet());
        }
        return strategy.compute(hotels);
    }
}
