package org.chumachou.hotelsservice.config;

import org.chumachou.hotelsservice.service.histogram.HistogramParam;
import org.chumachou.hotelsservice.service.histogram.HistogramStrategy;
import org.chumachou.hotelsservice.service.histogram.impl.FieldHistogramStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Регистрирует стратегии гистограмм на основе полей сущности {@code Hotel}.
 *
 * <p>Паттерн: Strategy + Registry.
 * Для добавления нового параметра группировки — достаточно объявить
 * один новый {@code @Bean} в этом классе. Никаких изменений в сервисе не требуется.
 *
 * @see FieldHistogramStrategy
 * @see org.chumachou.hotelsservice.service.histogram.impl.HistogramStrategyRegistry
 */
@Configuration
public class HistogramConfig {

    /**
     * Стратегия группировки отелей по бренду.
     * Пример: {@code GET /property-view/histogram/brand}
     */
    @Bean
    public HistogramStrategy brandHistogram() {
        return new FieldHistogramStrategy(HistogramParam.BRAND, hotel -> hotel.getBrand());
    }

    /**
     * Стратегия группировки отелей по городу.
     * Пример: {@code GET /property-view/histogram/city}
     */
    @Bean
    public HistogramStrategy cityHistogram() {
        return new FieldHistogramStrategy(HistogramParam.CITY, hotel -> hotel.getAddress().getCity());
    }

    /**
     * Стратегия группировки отелей по стране.
     * Пример: {@code GET /property-view/histogram/country}
     */
    @Bean
    public HistogramStrategy countryHistogram() {
        return new FieldHistogramStrategy(HistogramParam.COUNTRY, hotel -> hotel.getAddress().getCountry());
    }
}
