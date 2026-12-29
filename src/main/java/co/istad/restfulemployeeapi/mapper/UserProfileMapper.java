package co.istad.restfulemployeeapi.mapper;

import co.istad.restfulemployeeapi.domain.UserProfile;
import co.istad.restfulemployeeapi.dto.user_profile.UpdateUserProfileRequest;
import co.istad.restfulemployeeapi.dto.user_profile.UserProfileResponse;
import org.mapstruct.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface UserProfileMapper {

    UserProfileResponse toResponse(UserProfile userProfile);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(@MappingTarget UserProfile userProfile,
                      UpdateUserProfileRequest request);

    default Instant map(LocalDateTime value) {
        return value == null ? null : value.toInstant(ZoneOffset.UTC);
    }

}
