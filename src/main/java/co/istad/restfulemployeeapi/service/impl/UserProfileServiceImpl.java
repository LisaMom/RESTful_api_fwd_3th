package co.istad.restfulemployeeapi.service.impl;

import co.istad.restfulemployeeapi.domain.UserProfile;
import co.istad.restfulemployeeapi.dto.user_profile.UpdateUserProfileRequest;
import co.istad.restfulemployeeapi.dto.user_profile.UserProfileResponse;
import co.istad.restfulemployeeapi.mapper.UserProfileMapper;
import co.istad.restfulemployeeapi.repository.UserProfileRepository;
import co.istad.restfulemployeeapi.security.KeycloakClaims;
import co.istad.restfulemployeeapi.service.UserProfileService;
import co.istad.restfulemployeeapi.utils.PageResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserProfileServiceImpl implements UserProfileService {

    private final UserProfileRepository userProfileRepository;
    private final UserProfileMapper userProfileMapper;

    // NOT @Transactional on purpose (see the note above)
    @Override
    public SyncResult syncFromToken(KeycloakClaims claims) {

        var existing = userProfileRepository.findByKeycloakId(claims.keycloakId());

        if (existing.isPresent()) {
            UserProfile profile = existing.get();
            applyKeycloakClaims(profile, claims);
            profile.setLastLoginAt(Instant.now());
            UserProfile saved = userProfileRepository.save(profile);
            return new SyncResult(userProfileMapper.toResponse(saved), false);
        }

        UserProfile profile = new UserProfile();
        profile.setKeycloakId(claims.keycloakId());
        applyKeycloakClaims(profile, claims);
        profile.setLastLoginAt(Instant.now());

        try {
            UserProfile saved = userProfileRepository.saveAndFlush(profile);
            log.info("Registered new user profile for keycloakId={}", claims.keycloakId());
            return new SyncResult(userProfileMapper.toResponse(saved), true);
        } catch (DataIntegrityViolationException e) {
            // Another request registered this user at the same moment
            log.debug("Concurrent registration for keycloakId={}, re-reading", claims.keycloakId());
            UserProfile winner = userProfileRepository.findByKeycloakId(claims.keycloakId())
                    .orElseThrow(() -> e);
            return new SyncResult(userProfileMapper.toResponse(winner), false);
        }
    }

    @Transactional(readOnly = true)
    @Override
    public UserProfileResponse getByKeycloakId(String keycloakId) {
        return userProfileMapper.toResponse(findOrThrow(keycloakId));
    }

    @Transactional
    public UserProfileResponse updateMyProfile(String keycloakId, UpdateUserProfileRequest request) {
        UserProfile profile = findOrThrow(keycloakId);
        userProfileMapper.updateEntity(profile, request);
        // Dirty checking saves the changes when the transaction commits
        return userProfileMapper.toResponse(profile);
    }

    @Transactional(readOnly = true)
    @Override
    public PageResponse<UserProfileResponse> getAllWithPage(int page, int size) {

        Page<UserProfile> result = userProfileRepository.findAll(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        );

        return PageResponse.<UserProfileResponse>builder()
                .content(result.getContent().stream().map(userProfileMapper::toResponse).toList())
                .pageNumber(result.getNumber())
                .size(result.getSize())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .build();
    }

    // ---------- helpers ----------

    private UserProfile findOrThrow(String keycloakId) {
        return userProfileRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User profile not found. Call POST /api/v1/users/me to register first."
                ));
    }

    /** Copies only the Keycloak-owned fields; app-owned fields are untouched. */
    private void applyKeycloakClaims(UserProfile profile, KeycloakClaims claims) {
        profile.setUsername(claims.username());
        profile.setEmail(claims.email());
        profile.setEmailVerified(claims.emailVerified());
        profile.setFirstName(claims.firstName());
        profile.setLastName(claims.lastName());
    }

}
