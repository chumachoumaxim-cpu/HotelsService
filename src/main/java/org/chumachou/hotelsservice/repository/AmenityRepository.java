package org.chumachou.hotelsservice.repository;

import org.chumachou.hotelsservice.entity.Amenity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Репозиторий для работы с сущностью {@link Amenity}.
 */
@Repository
public interface AmenityRepository extends JpaRepository<Amenity, Long> {

    /**
     * Ищет удобство по точному названию.
     * Используется при добавлении удобств к отелю для избежания дублирования.
     *
     * @param name название удобства
     * @return {@link Optional} с найденным удобством или пустой
     */
    Optional<Amenity> findByName(String name);
}
