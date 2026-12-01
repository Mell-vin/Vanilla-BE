package za.co.turacomarket.identity;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import za.co.turacomarket.identity.internal.AppUser;
import za.co.turacomarket.identity.internal.AppUserRepository;
import za.co.turacomarket.shared.ApiException;

/**
 * Links a Keycloak token to our own user row. Keycloak owns passwords; we only
 * keep the account that the rest of the data hangs off.
 */
@Service
public class UserAccounts {

    private final AppUserRepository users;

    UserAccounts(AppUserRepository users) {
        this.users = users;
    }

    /** Returns the account for this token, creating it the first time the user calls the API. */
    @Transactional
    public UserAccount signedIn(Jwt token) {
        String subject = token.getSubject();
        String email = token.getClaimAsString("email");
        if (subject == null || email == null || email.isBlank()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "The sign-in token has no email address.");
        }
        if (!Boolean.TRUE.equals(token.getClaimAsBoolean("email_verified"))) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Confirm your email address first.");
        }

        AppUser user = users.findByAuthSubject(subject).orElseGet(() -> create(subject, email));
        if (user.isDisabled()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This account has been disabled.");
        }
        // Saved automatically when the transaction ends.
        user.update(email, token.getClaimAsString("name"));

        return new UserAccount(user.getId(), user.getEmail(), user.getDisplayName(), user.getRole());
    }

    private AppUser create(String subject, String email) {
        // Does nothing if a parallel request created the row first.
        users.insertIfAbsent(subject, email);
        // Still missing means the email belongs to a different sign-in. Never link by email.
        return users.findByAuthSubject(subject).orElseThrow(() ->
                new ApiException(HttpStatus.CONFLICT, "Another account already uses this email address."));
    }
}
