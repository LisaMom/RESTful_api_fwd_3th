package co.istad.restfulemployeeapi.controller;

import co.istad.restfulemployeeapi.dto.user_profile.*;
import co.istad.restfulemployeeapi.dto.user_profile.*;
import co.istad.restfulemployeeapi.security.KeycloakClaims;
import co.istad.restfulemployeeapi.service.UserProfileService;
import co.istad.restfulemployeeapi.utils.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserProfileService service;

    /**
     * Register (201) on first call, refresh cached Keycloak data (200) afterwards.
     * Call this once right after login.
     */
    @PostMapping("/me")
    public ResponseEntity<UserProfileResponse> registerOrSync(@AuthenticationPrincipal Jwt jwt) {

        var result = service.syncFromToken(KeycloakClaims.from(jwt));

        return ResponseEntity
                .status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(result.profile());
    }

    @GetMapping("/me")
    public UserProfileResponse getMyProfile(@AuthenticationPrincipal Jwt jwt) {
        return service.getByKeycloakId(jwt.getSubject());
    }

    @PatchMapping("/me")
    public UserProfileResponse updateMyProfile(@AuthenticationPrincipal Jwt jwt,
                                               @Valid @RequestBody UpdateUserProfileRequest request) {
        return service.updateMyProfile(jwt.getSubject(), request);
    }

    // ADMIN only (enforced in SecurityConfig)
    @GetMapping
    public PageResponse<UserProfileResponse> getAllProfiles(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "8") int size
    ) {
        return service.getAllWithPage(page, size);
    }

}
