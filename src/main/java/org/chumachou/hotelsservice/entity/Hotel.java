package org.chumachou.hotelsservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Основная сущность отеля.
 *
 * <p>Адрес, контакты и время заезда/выезда вынесены в отдельные
 * {@code @Embeddable} value-объекты ({@link Address}, {@link Contacts}, {@link ArrivalTime}),
 * что отражает доменную модель и упрощает маппинг.
 *
 * <p>Связь с удобствами реализована через таблицу {@code hotel_amenity} (many-to-many).
 *
 */
@Entity
@Table(name = "hotel")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Hotel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Название отеля.
     */
    @Column(nullable = false)
    private String name;

    /**
     * Описание отеля (необязательное поле).
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * Бренд или сеть отеля.
     */
    @Column(nullable = false)
    private String brand;

    /**
     * Адрес отеля — встроенный value-объект.
     */
    @Embedded
    private Address address;

    /**
     * Контактные данные — встроенный value-объект.
     */
    @Embedded
    private Contacts contacts;

    /**
     * Время заезда и выезда — встроенный value-объект.
     */
    @Embedded
    private ArrivalTime arrivalTime;

    /**
     * Список удобств отеля.
     * Загружается лениво (LAZY) — не попадает в запрос, если не запрошен явно.
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "hotel_amenity",
            joinColumns = @JoinColumn(name = "hotel_id"),
            inverseJoinColumns = @JoinColumn(name = "amenity_id")
    )
    @Builder.Default
    private Set<Amenity> amenities = new HashSet<>();
}
