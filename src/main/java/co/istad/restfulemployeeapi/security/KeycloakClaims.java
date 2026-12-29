package co.istad.restfulemployeeapi.security;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

public record KeycloakClaims(

        String keycloakId,

        String username,

        String email,

        Boolean emailVerified,

        String firstName,

        String lastName

) {

    public static KeycloakClaims from(Jwt jwt) {

        String sub = jwt.getSubject();
        if (sub == null || sub.isBlank()) {
            // Happens when the "basic" client scope is missing in Keycloak
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Token has no subject (sub) claim"
            );
        }

        String username = jwt.getClaimAsString("preferred_username");

        return new KeycloakClaims(
                sub,
                username != null ? username : sub,
                jwt.getClaimAsString("email"),
                jwt.getClaimAsBoolean("email_verified"),
                jwt.getClaimAsString("given_name"),
                jwt.getClaimAsString("family_name")
        );
    }

}
