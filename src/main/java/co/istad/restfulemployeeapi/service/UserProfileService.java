package co.istad.restfulemployeeapi.service;

import co.istad.restfulemployeeapi.dto.user_profile.UpdateUserProfileRequest;
import co.istad.restfulemployeeapi.dto.user_profile.UserProfileResponse;
import co.istad.restfulemployeeapi.security.KeycloakClaims;
import co.istad.restfulemployeeapi.utils.PageResponse;

public interface UserProfileService {

    /**
     * Register (first call) or refresh (later calls) the profile
     * of the user who owns the token. Idempotent.
     */
    SyncResult syncFromToken(KeycloakClaims claims);

    UserProfileResponse getByKeycloakId(String keycloakId);

    UserProfileResponse updateMyProfile(String keycloakId, UpdateUserProfileRequest request);

    PageResponse<UserProfileResponse> getAllWithPage(int page, int size);

    record SyncResult(UserProfileResponse profile, boolean created) {
    }

}
