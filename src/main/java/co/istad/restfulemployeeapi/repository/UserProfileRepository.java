package co.istad.restfulemployeeapi.repository;

import co.istad.restfulemployeeapi.domain.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserProfileRepository extends JpaRepository<UserProfile, String> {

    Optional<UserProfile> findByKeycloakId(String keycloakId);

}
