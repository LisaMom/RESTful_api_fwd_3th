package co.istad.restfulemployeeapi.dto.user_profile;

import java.time.Instant;

public record UserProfileResponse(

        String id,

        String keycloakId,

        String username,

        String email,

        String firstName,

        String lastName,

        Boolean emailVerified,

        String phoneNumber,

        String avatarUrl,

        String bio,

        Instant createdAt,

        Instant updatedAt,

        Instant lastLoginAt

) {
}
