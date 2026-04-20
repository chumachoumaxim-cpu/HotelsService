package org.chumachou.hotelsservice.mapper;

import org.chumachou.hotelsservice.dto.request.CreateHotelRequest;
import org.chumachou.hotelsservice.dto.response.HotelDetailResponse;
import org.chumachou.hotelsservice.dto.response.HotelShortResponse;
import org.chumachou.hotelsservice.dto.shared.AddressDto;
import org.chumachou.hotelsservice.dto.shared.ArrivalTimeDto;
import org.chumachou.hotelsservice.dto.shared.ContactsDto;
import org.chumachou.hotelsservice.entity.Address;
import org.chumachou.hotelsservice.entity.Amenity;
import org.chumachou.hotelsservice.entity.ArrivalTime;
import org.chumachou.hotelsservice.entity.Contacts;
import org.chumachou.hotelsservice.entity.Hotel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * MapStruct-маппер для преобразования между сущностями и DTO отеля.
 *
 * <p>Генерация реализации происходит автоматически во время компиляции.
 * Бин регистрируется в Spring-контексте через {@code componentModel = "spring"}.
 *
 */
@Mapper(componentModel = "spring")
public interface HotelMapper {

    // ---- Hotel → HotelShortResponse ----

    /**
     * Преобразует сущность отеля в краткий ответ.
     * Адрес форматируется в одну строку через {@link Address#toFormattedString()}.
     */
    @Mapping(target = "address", expression = "java(hotel.getAddress().toFormattedString())")
    @Mapping(target = "phone", source = "contacts.phone")
    HotelShortResponse toShortResponse(Hotel hotel);

    // ---- Hotel → HotelDetailResponse ----

    /**
     * Преобразует сущность отеля в полный ответ со всеми вложенными объектами.
     * Список удобств сортируется по алфавиту.
     */
    @Mapping(target = "address", source = "address")
    @Mapping(target = "contacts", source = "contacts")
    @Mapping(target = "arrivalTime", source = "arrivalTime")
    @Mapping(target = "amenities", expression = "java(toAmenityNames(hotel.getAmenities()))")
    HotelDetailResponse toDetailResponse(Hotel hotel);

    // ---- CreateHotelRequest → Hotel ----

    /**
     * Создаёт новую сущность отеля из запроса на создание.
     * Поля {@code id} и {@code amenities} игнорируются — задаются отдельно.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "amenities", ignore = true)
    @Mapping(target = "address", source = "address")
    @Mapping(target = "contacts", source = "contacts")
    @Mapping(target = "arrivalTime", source = "arrivalTime")
    Hotel toEntity(CreateHotelRequest request);

    Address toAddress(AddressDto dto);

    AddressDto toAddressDto(Address address);

    Contacts toContacts(ContactsDto dto);

    ContactsDto toContactsDto(Contacts contacts);

    ArrivalTime toArrivalTime(ArrivalTimeDto dto);

    ArrivalTimeDto toArrivalTimeDto(ArrivalTime arrivalTime);

    /**
     * Преобразует множество сущностей удобств в отсортированный список названий.
     *
     * @param amenities множество удобств отеля
     * @return отсортированный список названий
     */
    default List<String> toAmenityNames(Set<Amenity> amenities) {
        if (amenities == null) return List.of();
        return amenities.stream()
                .map(Amenity::getName)
                .sorted()
                .collect(Collectors.toList());
    }
}
