package org.chumachou.hotelsservice.service.histogram.impl;

import org.chumachou.hotelsservice.entity.Hotel;
import org.chumachou.hotelsservice.service.histogram.HistogramParam;
import org.chumachou.hotelsservice.service.histogram.HistogramStrategy;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Стратегия гистограммы, группирующая отели по удобствам.
 *
 * <p>Один отель может вносить вклад
 * в несколько групп одновременно (у отеля может быть несколько удобств).
 * Поэтому реализация использует {@code flatMap} для разворачивания коллекций.
 *
 * <p>Пример результата:
 * <pre>
 * {
 *   "Free WiFi": 5,
 *   "Free parking": 3,
 *   "Fitness center": 2
 * }
 * </pre>
 *
 */
@Component
public class AmenitiesHistogramStrategy implements HistogramStrategy {

    @Override
    public String getParam() {
        return HistogramParam.AMENITIES;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Long> compute(List<Hotel> hotels) {
        return hotels.stream()
                .flatMap(hotel -> hotel.getAmenities().stream())
                .collect(Collectors.groupingBy(amenity -> amenity.getName(), Collectors.counting()));
    }
}
