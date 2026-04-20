package org.chumachou.hotelsservice.dto.shared;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Hotel address")
public record AddressDto(

        @NotNull
        @Min(1) @Max(99999)
        @Schema(description = "House number") Integer houseNumber,

        @NotBlank
        @Size(max = 255)
        @Schema(description = "Street") String street,

        @NotBlank
        @Size(max = 100)
        @Schema(description = "City") String city,

        @NotBlank
        @Size(max = 100)
        @Schema(description = "Country") String country,

        @NotBlank
        @Size(max = 20)
        @Schema(description = "Post code") String postCode
) {
}
