package org.chumachou.hotelsservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Value-объект времени заезда и выезда из отеля.
 *
 * <p>Хранится в таблице {@code hotel} как встроенные колонки ({@code @Embeddable}).
 * Время хранится в строковом формате {@code HH:mm}, например: "14:00".
 *
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ArrivalTime {

    /**
     * Время заезда в формате HH:mm, например "14:00".
     */
    @Column(name = "check_in")
    private String checkIn;

    /**
     * Время выезда в формате HH:mm, например "12:00".
     */
    @Column(name = "check_out")
    private String checkOut;
}
