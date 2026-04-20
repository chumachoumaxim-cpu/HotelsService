package org.chumachou.hotelsservice.service.histogram.impl;

import org.chumachou.hotelsservice.entity.Hotel;
import org.chumachou.hotelsservice.service.histogram.HistogramStrategy;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Универсальная стратегия гистограммы, группирующая отели по одному строковому полю.
 *
 * <p>Не является Spring-бином напрямую — создаётся через фабричные методы
 * в {@link org.chumachou.hotelsservice.config.HistogramConfig}.
 * Это позволяет переиспользовать одну реализацию для разных полей
 * (бренд, город, страна), передавая нужный экстрактор через конструктор.
 *
 */
public class FieldHistogramStrategy implements HistogramStrategy {

    /**
     * Имя параметра, за который отвечает данная стратегия.
     */
    private final String param;

    /**
     * Функция извлечения значения поля из сущности отеля.
     */
    private final Function<Hotel, String> fieldExtractor;

    /**
     * @param param          имя параметра (одна из констант {@link org.chumachou.hotelsservice.service.histogram.HistogramParam})
     * @param fieldExtractor функция извлечения значения поля
     */
    public FieldHistogramStrategy(String param, Function<Hotel, String> fieldExtractor) {
        this.param = param;
        this.fieldExtractor = fieldExtractor;
    }

    @Override
    public String getParam() {
        return param;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Long> compute(List<Hotel> hotels) {
        return hotels.stream()
                .collect(Collectors.groupingBy(fieldExtractor, Collectors.counting()));
    }
}
