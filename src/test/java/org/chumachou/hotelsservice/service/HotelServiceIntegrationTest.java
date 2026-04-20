package org.chumachou.hotelsservice.service;

import org.chumachou.hotelsservice.dto.request.CreateHotelRequest;
import org.chumachou.hotelsservice.dto.response.HotelDetailResponse;
import org.chumachou.hotelsservice.dto.response.HotelShortResponse;
import org.chumachou.hotelsservice.dto.shared.AddressDto;
import org.chumachou.hotelsservice.dto.shared.ArrivalTimeDto;
import org.chumachou.hotelsservice.dto.shared.ContactsDto;
import org.chumachou.hotelsservice.exception.HotelNotFoundException;
import org.chumachou.hotelsservice.exception.InvalidHistogramParamException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("h2")
@Transactional
class HotelServiceIntegrationTest {

    @Autowired
    HotelService hotelService;

    @Test
    void getAllHotels_returnsNonEmptyList() {
        List<HotelShortResponse> hotels = hotelService.getAllHotels();
        assertThat(hotels).isNotEmpty();
    }

    @Test
    void getHotelById_returnsCorrectHotel() {
        HotelDetailResponse hotel = hotelService.getHotelById(1L);
        assertThat(hotel.name()).isEqualTo("DoubleTree by Hilton Minsk");
        assertThat(hotel.brand()).isEqualTo("Hilton");
        assertThat(hotel.address().city()).isEqualTo("Minsk");
        assertThat(hotel.contacts().phone()).isEqualTo("+375 17 309-80-00");
    }

    @Test
    void getHotelById_notFound_throwsException() {
        assertThatThrownBy(() -> hotelService.getHotelById(999L))
                .isInstanceOf(HotelNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void searchHotels_byCity_returnsFiltered() {
        List<HotelShortResponse> results = hotelService.searchHotels(null, null, "Minsk", null, null);
        assertThat(results).isNotEmpty();
        assertThat(results).allMatch(h -> h.address().contains("Minsk"));
    }

    @Test
    void searchHotels_byBrand_returnsFiltered() {
        List<HotelShortResponse> results = hotelService.searchHotels(null, "Hilton", null, null, null);
        assertThat(results).isNotEmpty();
    }

    @Test
    void searchHotels_noMatch_returnsEmpty() {
        List<HotelShortResponse> results = hotelService.searchHotels("NonExistentHotelXYZ", null, null, null, null);
        assertThat(results).isEmpty();
    }

    @Test
    void createHotel_savesAndReturnsShortResponse() {
        CreateHotelRequest request = new CreateHotelRequest(
                "Test Hotel", "Test description", "TestBrand",
                new AddressDto(1, "Test Street", "TestCity", "TestCountry", "00000"),
                new ContactsDto("+1 000 000-00-00", "test@test.com"),
                new ArrivalTimeDto("15:00", "11:00")
        );
        HotelShortResponse result = hotelService.createHotel(request);
        assertThat(result.id()).isNotNull();
        assertThat(result.name()).isEqualTo("Test Hotel");
        assertThat(result.address()).contains("TestCity");
    }

    @Test
    void addAmenities_addsNewAndExistingAmenities() {
        HotelDetailResponse result = hotelService.addAmenities(1L, List.of("Swimming pool", "Spa"));
        assertThat(result.amenities()).contains("Swimming pool", "Spa");
    }

    @Test
    void getHistogram_byBrand_returnsGrouped() {
        Map<String, Long> histogram = hotelService.getHistogram("brand");
        assertThat(histogram).containsKey("Hilton");
        assertThat(histogram.get("Hilton")).isGreaterThanOrEqualTo(1L);
    }

    @Test
    void getHistogram_byCity_returnsGrouped() {
        Map<String, Long> histogram = hotelService.getHistogram("city");
        assertThat(histogram).containsKey("Minsk");
    }

    @Test
    void getHistogram_byCountry_returnsGrouped() {
        Map<String, Long> histogram = hotelService.getHistogram("country");
        assertThat(histogram).containsKey("Belarus");
    }

    @Test
    void getHistogram_byAmenities_returnsGrouped() {
        Map<String, Long> histogram = hotelService.getHistogram("amenities");
        assertThat(histogram).isNotEmpty();
    }

    @Test
    void getHistogram_unknownParam_throwsException() {
        assertThatThrownBy(() -> hotelService.getHistogram("unknown"))
                .isInstanceOf(InvalidHistogramParamException.class);
    }
}
