package org.chumachou.hotelsservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.chumachou.hotelsservice.entity.Amenity;
import org.chumachou.hotelsservice.repository.AmenityRepository;
import org.chumachou.hotelsservice.service.AmenityService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Реализация {@link AmenityService}.
 *
 * <p>При разрешении удобств применяется паттерн "find or create":
 * если удобство с таким названием уже существует — возвращается существующее,
 * иначе создаётся новое. Это гарантирует уникальность названий в справочнике.
 *
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AmenityServiceImpl implements AmenityService {

    private final AmenityRepository amenityRepository;

    /**
     * {@inheritDoc}
     *
     * <p>Порядок элементов в результирующем множестве соответствует порядку входного списка
     * (используется {@link LinkedHashSet}).
     */
    @Override
    @Transactional
    public Set<Amenity> resolveOrCreate(List<String> names) {
        Set<Amenity> result = new LinkedHashSet<>();
        for (String name : names) {
            Amenity amenity = amenityRepository.findByName(name)
                    .orElseGet(() -> {
                        log.debug("Создание нового удобства: '{}'", name);
                        return amenityRepository.save(new Amenity(name));
                    });
            result.add(amenity);
        }
        return result;
    }
}
