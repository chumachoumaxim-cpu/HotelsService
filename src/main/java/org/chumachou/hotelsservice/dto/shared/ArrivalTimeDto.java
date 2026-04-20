package org.chumachou.hotelsservice.dto.shared;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Hotel arrival/departure times")
public record ArrivalTimeDto(

        @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$",
                message = "must be in HH:mm format, e.g. 14:00")
        @Schema(description = "Check-in time, e.g. 14:00") String checkIn,

        @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$",
                message = "must be in HH:mm format, e.g. 12:00")
        @Schema(description = "Check-out time, e.g. 12:00") String checkOut
) {
}
