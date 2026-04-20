package org.chumachou.hotelsservice.controller;

/**
 * Централизованное хранилище констант путей API.
 *
 * <p>Все пути объявлены в одном месте — переименование маршрута
 * требует изменения только одной строки.
 *
 */
public final class ApiRoutes {
    /**
     * Общий префикс всех эндпоинтов.
     */
    public static final String BASE = "/property-view";

    /**
     * Список всех отелей / создание нового отеля.
     */
    public static final String HOTELS = BASE + "/hotels";

    /**
     * Получение отеля по идентификатору.
     */
    public static final String HOTEL_BY_ID = HOTELS + "/{id}";

    /**
     * Добавление удобств к конкретному отелю.
     */
    public static final String HOTEL_AMENITIES = HOTEL_BY_ID + "/amenities";

    /**
     * Поиск отелей по фильтрам.
     */
    public static final String SEARCH = BASE + "/search";

    /**
     * Гистограмма — количество отелей по значению параметра.
     */
    public static final String HISTOGRAM = BASE + "/histogram/{param}";

    private ApiRoutes() {
    }
}
