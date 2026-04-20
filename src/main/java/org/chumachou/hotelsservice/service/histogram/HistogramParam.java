package org.chumachou.hotelsservice.service.histogram;

/**
 * Константы допустимых параметров группировки для гистограмм.
 *
 * <p>Используются в реализациях {@link HistogramStrategy} и в
 * {@link org.chumachou.hotelsservice.config.HistogramConfig}
 * для исключения разрозненных строковых литералов.
 */
public final class HistogramParam {

    /**
     * Группировка по бренду отеля.
     */
    public static final String BRAND = "brand";

    /**
     * Группировка по городу.
     */
    public static final String CITY = "city";

    /**
     * Группировка по стране.
     */
    public static final String COUNTRY = "country";

    /**
     * Группировка по удобствам.
     */
    public static final String AMENITIES = "amenities";

    private HistogramParam() {
    }
}
