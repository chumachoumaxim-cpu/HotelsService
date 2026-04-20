package org.chumachou.hotelsservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.chumachou.hotelsservice.dto.request.CreateHotelRequest;
import org.chumachou.hotelsservice.dto.response.HotelDetailResponse;
import org.chumachou.hotelsservice.dto.response.HotelShortResponse;
import org.chumachou.hotelsservice.dto.shared.AddressDto;
import org.chumachou.hotelsservice.dto.shared.ArrivalTimeDto;
import org.chumachou.hotelsservice.dto.shared.ContactsDto;
import org.chumachou.hotelsservice.service.HotelService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.chumachou.hotelsservice.config.SecurityConfig;

@WebMvcTest(HotelController.class)
@Import(SecurityConfig.class)
class HotelControllerTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @MockBean
    HotelService hotelService;

    private static final HotelShortResponse SHORT_RESPONSE = new HotelShortResponse(
            1L,
            "DoubleTree by Hilton Minsk",
            "Description...",
            "9 Pobediteley Avenue, Minsk, 220004, Belarus",
            "+375 17 309-80-00"
    );

    private static final HotelDetailResponse DETAIL_RESPONSE = new HotelDetailResponse(
            1L,
            "DoubleTree by Hilton Minsk",
            "Description...",
            "Hilton",
            new AddressDto(9, "Pobediteley Avenue", "Minsk", "Belarus", "220004"),
            new ContactsDto("+375 17 309-80-00", "doubletreeminsk.info@hilton.com"),
            new ArrivalTimeDto("14:00", "12:00"),
            List.of("Free WiFi", "Free parking")
    );

    @Test
    void getAllHotels_returnsOk() throws Exception {
        when(hotelService.getAllHotels()).thenReturn(List.of(SHORT_RESPONSE));

        mockMvc.perform(get(ApiRoutes.HOTELS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("DoubleTree by Hilton Minsk"));
    }

    @Test
    void getAllHotels_hasSecurityHeaders() throws Exception {
        when(hotelService.getAllHotels()).thenReturn(List.of());

        mockMvc.perform(get(ApiRoutes.HOTELS))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "SAMEORIGIN"));
    }

    @Test
    void getHotelById_returnsOk() throws Exception {
        when(hotelService.getHotelById(1L)).thenReturn(DETAIL_RESPONSE);

        mockMvc.perform(get("/property-view/hotels/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.brand").value("Hilton"))
                .andExpect(jsonPath("$.address.city").value("Minsk"))
                .andExpect(jsonPath("$.contacts.phone").value("+375 17 309-80-00"));
    }

    @Test
    void getHotelById_notFound_returns404() throws Exception {
        when(hotelService.getHotelById(99L))
                .thenThrow(new org.chumachou.hotelsservice.exception.HotelNotFoundException(99L));

        mockMvc.perform(get("/property-view/hotels/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchHotels_byCity_returnsOk() throws Exception {
        when(hotelService.searchHotels(null, null, "Minsk", null, null))
                .thenReturn(List.of(SHORT_RESPONSE));

        mockMvc.perform(get(ApiRoutes.SEARCH).param("city", "Minsk"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void createHotel_returnsCreated() throws Exception {
        CreateHotelRequest request = new CreateHotelRequest(
                "DoubleTree by Hilton Minsk", "Description...", "Hilton",
                new AddressDto(9, "Pobediteley Avenue", "Minsk", "Belarus", "220004"),
                new ContactsDto("+375 17 309-80-00", "doubletreeminsk.info@hilton.com"),
                new ArrivalTimeDto("14:00", "12:00")
        );
        when(hotelService.createHotel(any())).thenReturn(SHORT_RESPONSE);

        mockMvc.perform(post(ApiRoutes.HOTELS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void createHotel_blankName_returns400() throws Exception {
        String invalidJson = """
                {"name": "", "brand": "Hilton",
                 "address": {"houseNumber": 9, "street": "St", "city": "Minsk", "country": "Belarus", "postCode": "220004"},
                 "contacts": {"phone": "+375 17 309-80-00", "email": "test@test.com"},
                 "arrivalTime": {"checkIn": "14:00", "checkOut": "12:00"}}
                """;

        mockMvc.perform(post(ApiRoutes.HOTELS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createHotel_invalidEmail_returns400() throws Exception {
        String invalidJson = """
                {"name": "Test", "brand": "Brand",
                 "address": {"houseNumber": 1, "street": "St", "city": "City", "country": "Country", "postCode": "00000"},
                 "contacts": {"phone": "+375 17 309-80-00", "email": "not-an-email"}}
                """;

        mockMvc.perform(post(ApiRoutes.HOTELS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createHotel_invalidTimeFormat_returns400() throws Exception {
        String invalidJson = """
                {"name": "Test", "brand": "Brand",
                 "address": {"houseNumber": 1, "street": "St", "city": "City", "country": "Country", "postCode": "00000"},
                 "contacts": {"phone": "+375 17 309-80-00", "email": "test@test.com"},
                 "arrivalTime": {"checkIn": "25:99", "checkOut": "abc"}}
                """;

        mockMvc.perform(post(ApiRoutes.HOTELS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createHotel_negativeHouseNumber_returns400() throws Exception {
        String invalidJson = """
                {"name": "Test", "brand": "Brand",
                 "address": {"houseNumber": -1, "street": "St", "city": "City", "country": "Country", "postCode": "00000"},
                 "contacts": {"phone": "+375 17 309-80-00", "email": "test@test.com"}}
                """;

        mockMvc.perform(post(ApiRoutes.HOTELS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addAmenities_returnsOk() throws Exception {
        when(hotelService.addAmenities(eq(1L), anyList())).thenReturn(DETAIL_RESPONSE);

        mockMvc.perform(post("/property-view/hotels/1/amenities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(List.of("Free WiFi", "Free parking"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amenities[0]").value("Free WiFi"));
    }

    @Test
    void getHistogram_byCity_returnsOk() throws Exception {
        when(hotelService.getHistogram("city")).thenReturn(Map.of("Minsk", 2L, "Moscow", 1L));

        mockMvc.perform(get("/property-view/histogram/city"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Minsk").value(2));
    }

    @Test
    void getHotelById_wrongType_returns400() throws Exception {
        mockMvc.perform(get("/property-view/hotels/not-a-number"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createHotel_malformedJson_returns400() throws Exception {
        mockMvc.perform(post(ApiRoutes.HOTELS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("MALFORMED_REQUEST"));
    }

    @Test
    void createHotel_validationError_hasViolationsList() throws Exception {
        String invalidJson = """
                {"name": "", "brand": "Hilton",
                 "address": {"houseNumber": 9, "street": "St", "city": "Minsk", "country": "Belarus", "postCode": "220004"},
                 "contacts": {"phone": "+375 17 309-80-00", "email": "test@test.com"}}
                """;

        mockMvc.perform(post(ApiRoutes.HOTELS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.violations").isArray())
                .andExpect(jsonPath("$.violations[0].field").exists())
                .andExpect(jsonPath("$.violations[0].message").exists());
    }

    @Test
    void wrongHttpMethod_returns405() throws Exception {
        mockMvc.perform(delete(ApiRoutes.HOTELS))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.errorCode").value("METHOD_NOT_ALLOWED"));
    }
}
