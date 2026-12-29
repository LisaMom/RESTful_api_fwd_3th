package co.istad.restfulemployeeapi.domain;

import co.istad.restfulemployeeapi.domain.audit.Auditable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "user_profiles")
public class UserProfile extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(unique = true, nullable = false, updatable = false, length = 36)
    private String keycloakId;

    private String username;

    private String email;

    private String firstName;

    private String lastName;

    private Boolean emailVerified;

    /*user own attribute*/

    private String avatarUrl;

    private String bio;

    private String phoneNumber;

    private Instant lastLoginAt;

    @OneToOne(mappedBy = "userProfile")
    private Employee employee;
}
