package org.chumachou.hotelsservice.repository;

import org.chumachou.hotelsservice.entity.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/**
 * Репозиторий для работы с сущностью {@link Hotel}.
 *
 * <p>Расширяет {@link JpaSpecificationExecutor} для поддержки динамических
 * запросов через JPA Criteria API (используется в поиске и гистограммах).
 *
 */
@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long>, JpaSpecificationExecutor<Hotel> {
}
