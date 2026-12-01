package za.co.turacomarket.identity.internal;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A row of {@code app_user}. The database fills in the timestamps and the default role. */
@Entity
@Table(name = "app_user")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "auth_subject", nullable = false, updatable = false)
    private String authSubject;

    @Column(nullable = false)
    private String email;

    @Column(name = "display_name")
    private String displayName;

    @Column(nullable = false, insertable = false, updatable = false)
    private String role;

    @Column(name = "updated_at", nullable = false, insertable = false)
    private Instant updatedAt;

    @Column(name = "disabled_at", insertable = false)
    private Instant disabledAt;

    protected AppUser() {
        // For JPA.
    }

    public void update(String newEmail, String newName) {
        if (!email.equals(newEmail) || !Objects.equals(displayName, newName)) {
            email = newEmail;
            displayName = newName;
            updatedAt = Instant.now();
        }
    }

    public boolean isDisabled() {
        return disabledAt != null;
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getRole() {
        return role;
    }
}
