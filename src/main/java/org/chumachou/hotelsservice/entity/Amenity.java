package org.chumachou.hotelsservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Сущность удобства (amenity) — справочник услуг, предоставляемых отелями.
 *
 * <p>Название удобства уникально в рамках всей системы.
 * Новые удобства создаются автоматически при добавлении через API,
 * если такого названия ещё нет в базе.
 *
 */
@Entity
@Table(name = "amenity")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Amenity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Уникальное название удобства, например: "Free WiFi", "Fitness center".
     */
    @Column(nullable = false, unique = true)
    private String name;

    /**
     * Отели, у которых есть данное удобство. Обратная сторона связи.
     */
    @ManyToMany(mappedBy = "amenities")
    @Builder.Default
    private Set<Hotel> hotels = new HashSet<>();

    /**
     * Конструктор для создания нового удобства по названию.
     *
     * @param name название удобства
     */
    public Amenity(String name) {
        this.name = name;
    }
}
