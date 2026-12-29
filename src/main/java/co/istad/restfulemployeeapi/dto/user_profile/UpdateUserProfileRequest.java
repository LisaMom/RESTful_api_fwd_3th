package co.istad.restfulemployeeapi.dto.user_profile;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateUserProfileRequest(

        @Pattern(regexp = "^\\+?[0-9 ]{6,20}$", message = "Phone number is invalid")
        String phoneNumber,

        @Size(max = 255, message = "Avatar URL must be at most 255 characters")
        String avatarUrl,

        @Size(max = 500, message = "Bio must be at most 500 characters")
        String bio

) {
}
