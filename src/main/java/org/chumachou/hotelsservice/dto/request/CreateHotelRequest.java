package org.chumachou.hotelsservice.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.chumachou.hotelsservice.dto.shared.AddressDto;
import org.chumachou.hotelsservice.dto.shared.ArrivalTimeDto;
import org.chumachou.hotelsservice.dto.shared.ContactsDto;

@Schema(description = "Request body for creating a hotel")
public record CreateHotelRequest(

        @NotBlank
        @Size(max = 255)
        @Schema(description = "Hotel name") String name,

        @Size(max = 2000)
        @Schema(description = "Hotel description (optional)") String description,

        @NotBlank
        @Size(max = 255)
        @Schema(description = "Brand") String brand,

        @NotNull @Valid
        @Schema(description = "Address") AddressDto address,

        @NotNull @Valid
        @Schema(description = "Contacts") ContactsDto contacts,

        @Valid
        @Schema(description = "Arrival time (optional)") ArrivalTimeDto arrivalTime
) {
}
