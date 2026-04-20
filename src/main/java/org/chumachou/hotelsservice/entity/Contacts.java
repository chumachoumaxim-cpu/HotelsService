package org.chumachou.hotelsservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Value-объект контактных данных отеля.
 *
 * <p>Хранится в таблице {@code hotel} как встроенные колонки ({@code @Embeddable}).
 *
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Contacts {

    /**
     * Номер телефона.
     */
    @Column(nullable = false)
    private String phone;

    /**
     * Адрес электронной почты.
     */
    @Column(nullable = false)
    private String email;
}
