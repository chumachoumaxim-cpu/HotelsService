package org.chumachou.hotelsservice.service;

import org.chumachou.hotelsservice.dto.request.CreateHotelRequest;
import org.chumachou.hotelsservice.dto.response.HotelDetailResponse;
import org.chumachou.hotelsservice.dto.response.HotelShortResponse;

import java.util.List;
import java.util.Map;

/**
 * Сервис для управления отелями.
 *
 * <p>Определяет контракт бизнес-логики. Реализация находится в
 * {@link org.chumachou.hotelsservice.service.impl.HotelServiceImpl}.
 *
 */
public interface HotelService {

    /**
     * Возвращает краткую информацию по всем отелям.
     */
    List<HotelShortResponse> getAllHotels();

    /**
     * Возвращает полную информацию по отелю с указанным идентификатором.
     *
     * @param id идентификатор отеля
     * @throws org.chumachou.hotelsservice.exception.HotelNotFoundException если отель не найден
     */
    HotelDetailResponse getHotelById(Long id);

    /**
     * Ищет отели по заданным фильтрам. Все параметры опциональны.
     *
     * @param name      частичное совпадение по названию
     * @param brand     частичное совпадение по бренду
     * @param city      фильтр по городу
     * @param country   фильтр по стране
     * @param amenities список удобств (отель должен иметь хотя бы одно)
     */
    List<HotelShortResponse> searchHotels(String name, String brand, String city, String country, List<String> amenities);

    /**
     * Создаёт новый отель и возвращает его краткую информацию.
     *
     * @param request данные нового отеля
     */
    HotelShortResponse createHotel(CreateHotelRequest request);

    /**
     * Добавляет список удобств к существующему отелю.
     * Несуществующие удобства создаются автоматически.
     *
     * @param id           идентификатор отеля
     * @param amenityNames список названий удобств
     * @throws org.chumachou.hotelsservice.exception.HotelNotFoundException если отель не найден
     */
    HotelDetailResponse addAmenities(Long id, List<String> amenityNames);

    /**
     * Возвращает количество отелей, сгруппированных по значению параметра.
     *
     * @param param параметр группировки: {@code brand}, {@code city}, {@code country}, {@code amenities}
     * @throws org.chumachou.hotelsservice.exception.InvalidHistogramParamException если параметр неизвестен
     */
    Map<String, Long> getHistogram(String param);
}
