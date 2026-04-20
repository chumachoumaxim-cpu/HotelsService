package org.chumachou.hotelsservice.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import org.chumachou.hotelsservice.dto.shared.AddressDto;
import org.chumachou.hotelsservice.dto.shared.ArrivalTimeDto;
import org.chumachou.hotelsservice.dto.shared.ContactsDto;

import java.util.List;

@Schema(description = "Full hotel information")
public record HotelDetailResponse(

        @Schema(description = "Hotel ID") Long id,

        @Schema(description = "Hotel name") String name,

        @Schema(description = "Hotel description") String description,

        @Schema(description = "Brand") String brand,

        @Schema(description = "Address") AddressDto address,

        @Schema(description = "Contacts") ContactsDto contacts,

        @Schema(description = "Arrival time") ArrivalTimeDto arrivalTime,

        @Schema(description = "List of amenities") List<String> amenities
) {
}
