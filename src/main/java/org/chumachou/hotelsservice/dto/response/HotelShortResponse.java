package org.chumachou.hotelsservice.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Brief hotel information")
public record HotelShortResponse(

        @Schema(description = "Hotel ID") Long id,

        @Schema(description = "Hotel name") String name,

        @Schema(description = "Hotel description") String description,

        @Schema(description = "Full address string, e.g. '9 Pobediteley Avenue, Minsk, 220004, Belarus'")
        String address,

        @Schema(description = "Phone number") String phone
) {
}
