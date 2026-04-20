package org.chumachou.hotelsservice.dto.shared;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Hotel contacts")
public record ContactsDto(

        @NotBlank
        @Size(max = 50)
        @Pattern(regexp = "^[+\\d][\\d\\s()\\-]{4,48}$",
                message = "must be a valid phone number")
        @Schema(description = "Phone number") String phone,

        @NotBlank
        @Email
        @Size(max = 255)
        @Schema(description = "Email address") String email
) {
}
