package org.chumachou.hotelsservice.service;

import org.chumachou.hotelsservice.entity.Amenity;

import java.util.List;
import java.util.Set;

/**
 * Сервис для работы со справочником удобств.
 *
 * <p>Реализация находится в
 * {@link org.chumachou.hotelsservice.service.impl.AmenityServiceImpl}.
 *
 */
public interface AmenityService {

    /**
     * Разрешает список названий удобств в сущности.
     * Если удобство с таким названием не существует — создаёт его.
     *
     * @param names список названий удобств
     * @return множество сущностей {@link Amenity}
     */
    Set<Amenity> resolveOrCreate(List<String> names);
}
