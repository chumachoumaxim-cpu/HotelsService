package org.chumachou.hotelsservice.exception;

import org.chumachou.hotelsservice.exception.model.ErrorCode;
import org.springframework.http.HttpStatus;

/**
 * Выбрасывается, когда отель с указанным идентификатором не найден в базе данных.
 *
 * <p>Возвращает HTTP 404 Not Found.
 *
 */
public class HotelNotFoundException extends ApplicationException {

    /**
     * Идентификатор отеля, который не был найден.
     */
    private final Long hotelId;

    /**
     * @param hotelId идентификатор отсутствующего отеля
     */
    public HotelNotFoundException(Long hotelId) {
        super("Hotel not found with id: " + hotelId, HttpStatus.NOT_FOUND, ErrorCode.HOTEL_NOT_FOUND);
        this.hotelId = hotelId;
    }

    public Long getHotelId() {
        return hotelId;
    }
}
