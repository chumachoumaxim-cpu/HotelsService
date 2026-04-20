package org.chumachou.hotelsservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Value-объект адреса отеля.
 *
 * <p>Хранится в таблице {@code hotel} как встроенные колонки ({@code @Embeddable}).
 * Не является самостоятельной сущностью — существует только в контексте {@link Hotel}.
 *
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Address {

    /**
     * Номер дома.
     */
    @Column(name = "house_number", nullable = false)
    private Integer houseNumber;

    /**
     * Название улицы.
     */
    @Column(nullable = false)
    private String street;

    /**
     * Город.
     */
    @Column(nullable = false)
    private String city;

    /**
     * Страна.
     */
    @Column(nullable = false)
    private String country;

    /**
     * Почтовый индекс.
     */
    @Column(name = "post_code", nullable = false)
    private String postCode;

    /**
     * Возвращает адрес в виде отформатированной строки.
     * Используется в кратком ответе {@code HotelShortResponse}.
     *
     * @return строка вида "9 Pobediteley Avenue, Minsk, 220004, Belarus"
     */
    public String toFormattedString() {
        return houseNumber + " " + street + ", " + city + ", " + postCode + ", " + country;
    }
}
