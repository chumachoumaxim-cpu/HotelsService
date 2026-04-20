package org.chumachou.hotelsservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.chumachou.hotelsservice.dto.request.CreateHotelRequest;
import org.chumachou.hotelsservice.dto.response.HotelDetailResponse;
import org.chumachou.hotelsservice.dto.response.HotelShortResponse;
import org.chumachou.hotelsservice.service.HotelService;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST-контроллер для управления отелями.
 *
 * <p>Все маршруты имеют общий префикс {@code /property-view}, объявленный в {@link ApiRoutes}.
 * Валидация входных данных выполняется на уровне контроллера ({@code @Validated})
 * и на уровне тела запроса ({@code @Valid}).
 *
 */
@RestController
@RequiredArgsConstructor
@Validated
@Tag(name = "Hotels", description = "API управления отелями")
public class HotelController {

    private final HotelService hotelService;

    /**
     * Возвращает краткую информацию по всем отелям в системе.
     */
    @GetMapping(ApiRoutes.HOTELS)
    @Operation(summary = "Список всех отелей", description = "Возвращает краткую информацию по каждому отелю")
    public List<HotelShortResponse> getAllHotels() {
        return hotelService.getAllHotels();
    }

    /**
     * Возвращает полную информацию по отелю с указанным идентификатором.
     *
     * @param id идентификатор отеля
     */
    @GetMapping(ApiRoutes.HOTEL_BY_ID)
    @Operation(
            summary = "Получить отель по ID",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Отель найден"),
                    @ApiResponse(responseCode = "404", description = "Отель не найден")
            }
    )
    public HotelDetailResponse getHotelById(
            @Parameter(description = "Идентификатор отеля") @PathVariable Long id) {
        return hotelService.getHotelById(id);
    }

    /**
     * Поиск отелей по одному или нескольким фильтрам.
     * Все параметры опциональны и комбинируются.
     *
     * @param name      частичное совпадение по названию
     * @param brand     частичное совпадение по бренду
     * @param city      фильтр по городу
     * @param country   фильтр по стране
     * @param amenities список удобств (отель должен иметь хотя бы одно из них)
     */
    @GetMapping(ApiRoutes.SEARCH)
    @Operation(summary = "Поиск отелей", description = "Фильтрация по названию, бренду, городу, стране или удобствам")
    public List<HotelShortResponse> searchHotels(
            @Parameter(description = "Частичное название отеля")
            @RequestParam(required = false) @Size(max = 255) String name,

            @Parameter(description = "Частичное название бренда")
            @RequestParam(required = false) @Size(max = 255) String brand,

            @Parameter(description = "Город")
            @RequestParam(required = false) @Size(max = 100) String city,

            @Parameter(description = "Страна")
            @RequestParam(required = false) @Size(max = 100) String country,

            @Parameter(description = "Одно или несколько удобств")
            @RequestParam(required = false) @Size(max = 50) List<@Size(max = 100) String> amenities) {
        return hotelService.searchHotels(name, brand, city, country, amenities);
    }

    /**
     * Создаёт новый отель и возвращает его краткую информацию.
     *
     * @param request данные нового отеля
     */
    @PostMapping(ApiRoutes.HOTELS)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Создать отель",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Отель создан"),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации")
            }
    )
    public HotelShortResponse createHotel(@Valid @RequestBody CreateHotelRequest request) {
        return hotelService.createHotel(request);
    }

    /**
     * Добавляет список удобств к существующему отелю.
     * Если удобство с таким названием ещё не существует — оно будет создано автоматически.
     *
     * @param id        идентификатор отеля
     * @param amenities список названий удобств
     */
    @PostMapping(ApiRoutes.HOTEL_AMENITIES)
    @Operation(
            summary = "Добавить удобства",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Удобства добавлены"),
                    @ApiResponse(responseCode = "404", description = "Отель не найден")
            }
    )
    public HotelDetailResponse addAmenities(
            @Parameter(description = "Идентификатор отеля") @PathVariable Long id,
            @RequestBody @Size(max = 50, message = "список удобств не должен превышать 50 элементов")
            List<@Size(max = 100, message = "название удобства не должно превышать 100 символов") String> amenities) {
        return hotelService.addAmenities(id, amenities);
    }

    /**
     * Возвращает количество отелей, сгруппированных по значению указанного параметра.
     *
     * @param param параметр группировки: {@code brand}, {@code city}, {@code country}, {@code amenities}
     */
    @GetMapping(ApiRoutes.HISTOGRAM)
    @Operation(
            summary = "Гистограмма отелей",
            description = "Количество отелей по каждому значению параметра. Допустимые значения: brand, city, country, amenities"
    )
    public Map<String, Long> getHistogram(
            @Parameter(description = "Параметр группировки: brand | city | country | amenities")
            @PathVariable @Size(max = 50) String param) {
        return hotelService.getHistogram(param);
    }
}
