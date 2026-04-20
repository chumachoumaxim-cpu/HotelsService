package org.chumachou.hotelsservice.repository.spec;

import jakarta.persistence.criteria.Join;
import org.chumachou.hotelsservice.entity.Amenity;
import org.chumachou.hotelsservice.entity.Hotel;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * JPA Specifications для динамической фильтрации отелей.
 *
 * <p>Каждый метод возвращает {@code null}, если значение фильтра не задано,
 * что позволяет безопасно комбинировать условия через {@link Specification#and}.
 *
 * <p>Все LIKE-паттерны экранируются через {@link #escapeLike(String)},
 * чтобы исключить возможность wildcard-инъекции через пользовательский ввод.
 *
 */
public final class HotelSpecification {

    /**
     * Символ экранирования в LIKE-выражениях.
     */
    private static final char ESCAPE_CHAR = '\\';

    private HotelSpecification() {
    }

    /**
     * Фильтр по частичному совпадению названия отеля (регистронезависимый).
     *
     * @param name строка для поиска
     * @return спецификация или {@code null}, если значение не задано
     */
    public static Specification<Hotel> hasName(String name) {
        return StringUtils.hasText(name)
                ? (root, query, cb) -> cb.like(cb.lower(root.get("name")), like(name), ESCAPE_CHAR)
                : null;
    }

    /**
     * Фильтр по частичному совпадению бренда (регистронезависимый).
     *
     * @param brand строка для поиска
     * @return спецификация или {@code null}, если значение не задано
     */
    public static Specification<Hotel> hasBrand(String brand) {
        return StringUtils.hasText(brand)
                ? (root, query, cb) -> cb.like(cb.lower(root.get("brand")), like(brand), ESCAPE_CHAR)
                : null;
    }

    /**
     * Фильтр по городу (регистронезависимый).
     *
     * @param city строка для поиска
     * @return спецификация или {@code null}, если значение не задано
     */
    public static Specification<Hotel> hasCity(String city) {
        return StringUtils.hasText(city)
                ? (root, query, cb) -> cb.like(cb.lower(root.get("address").get("city")), like(city), ESCAPE_CHAR)
                : null;
    }

    /**
     * Фильтр по стране (регистронезависимый).
     *
     * @param country строка для поиска
     * @return спецификация или {@code null}, если значение не задано
     */
    public static Specification<Hotel> hasCountry(String country) {
        return StringUtils.hasText(country)
                ? (root, query, cb) -> cb.like(cb.lower(root.get("address").get("country")), like(country), ESCAPE_CHAR)
                : null;
    }

    /**
     * Фильтр по наличию хотя бы одного из указанных удобств.
     * Использует JOIN с таблицей {@code hotel_amenity}.
     *
     * @param amenities список названий удобств
     * @return спецификация или {@code null}, если список пуст
     */
    public static Specification<Hotel> hasAmenities(List<String> amenities) {
        if (amenities == null || amenities.isEmpty()) return null;
        return (root, query, cb) -> {
            query.distinct(true);
            Join<Hotel, Amenity> join = root.join("amenities");
            return join.get("name").in(amenities);
        };
    }

    /**
     * Оборачивает экранированное значение в LIKE-wildcards.
     *
     * @param value пользовательский ввод
     * @return строка вида {@code %экранированное_значение%}
     */
    private static String like(String value) {
        return "%" + escapeLike(value.toLowerCase()) + "%";
    }

    /**
     * Экранирует спецсимволы LIKE: {@code %}, {@code _}, {@code \}.
     * Предотвращает манипуляцию паттерном через пользовательский ввод.
     *
     * @param value исходная строка
     * @return строка с экранированными спецсимволами
     */
    private static String escapeLike(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
