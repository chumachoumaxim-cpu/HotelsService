package org.chumachou.hotelsservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.chumachou.hotelsservice.dto.request.CreateHotelRequest;
import org.chumachou.hotelsservice.dto.response.HotelDetailResponse;
import org.chumachou.hotelsservice.dto.response.HotelShortResponse;
import org.chumachou.hotelsservice.entity.Amenity;
import org.chumachou.hotelsservice.entity.Hotel;
import org.chumachou.hotelsservice.exception.HotelNotFoundException;
import org.chumachou.hotelsservice.mapper.HotelMapper;
import org.chumachou.hotelsservice.repository.HotelRepository;
import org.chumachou.hotelsservice.repository.spec.HotelSpecification;
import org.chumachou.hotelsservice.service.AmenityService;
import org.chumachou.hotelsservice.service.HotelService;
import org.chumachou.hotelsservice.service.histogram.impl.HistogramStrategyRegistry;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Реализация {@link HotelService}.
 *
 * <p>Все методы чтения работают в транзакции только для чтения
 * ({@code @Transactional(readOnly = true)}).
 * Методы записи переопределяют это поведение через {@code @Transactional}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;
    private final AmenityService amenityService;
    private final HotelMapper hotelMapper;
    private final HistogramStrategyRegistry histogramRegistry;

    /**
     * {@inheritDoc}
     */
    @Override
    public List<HotelShortResponse> getAllHotels() {
        log.debug("Получение списка всех отелей");
        return hotelRepository.findAll().stream()
                .map(hotelMapper::toShortResponse)
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public HotelDetailResponse getHotelById(Long id) {
        log.debug("Получение отеля по id={}", id);
        return hotelMapper.toDetailResponse(findOrThrow(id));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<HotelShortResponse> searchHotels(
            String name, String brand, String city, String country, List<String> amenities) {

        log.debug("Поиск отелей: name={}, brand={}, city={}, country={}, amenities={}",
                name, brand, city, country, amenities);

        Specification<Hotel> spec = Specification
                .where(HotelSpecification.hasName(name))
                .and(HotelSpecification.hasBrand(brand))
                .and(HotelSpecification.hasCity(city))
                .and(HotelSpecification.hasCountry(country))
                .and(HotelSpecification.hasAmenities(amenities));

        List<HotelShortResponse> result = hotelRepository.findAll(spec).stream()
                .map(hotelMapper::toShortResponse)
                .toList();

        log.debug("Найдено отелей: {}", result.size());
        return result;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public HotelShortResponse createHotel(CreateHotelRequest request) {
        log.info("Создание нового отеля: name='{}', brand='{}'", request.name(), request.brand());
        Hotel hotel = hotelMapper.toEntity(request);
        HotelShortResponse response = hotelMapper.toShortResponse(hotelRepository.save(hotel));
        log.info("Отель создан: id={}", response.id());
        return response;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public HotelDetailResponse addAmenities(Long id, List<String> amenityNames) {
        log.info("Добавление удобств к отелю id={}: {}", id, amenityNames);
        Hotel hotel = findOrThrow(id);
        Set<Amenity> resolved = amenityService.resolveOrCreate(amenityNames);
        hotel.getAmenities().addAll(resolved);
        return hotelMapper.toDetailResponse(hotelRepository.save(hotel));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Long> getHistogram(String param) {
        log.debug("Запрос гистограммы по параметру '{}'", param);
        List<Hotel> hotels = hotelRepository.findAll();
        return histogramRegistry.compute(param, hotels);
    }

    /**
     * Ищет отель по идентификатору или выбрасывает исключение.
     *
     * @param id идентификатор отеля
     * @return найденная сущность
     * @throws HotelNotFoundException если отель не найден
     */
    private Hotel findOrThrow(Long id) {
        return hotelRepository.findById(id)
                .orElseThrow(() -> new HotelNotFoundException(id));
    }
}
