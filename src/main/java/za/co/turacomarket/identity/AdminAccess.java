package za.co.turacomarket.identity;

import java.util.function.Supplier;

import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.authorization.AuthorizationResult;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;

import za.co.turacomarket.identity.internal.AppUserRepository;

/**
 * Allows only administrators. The role is read from the database on every request,
 * so taking it away works at once.
 */
@Component
public class AdminAccess implements AuthorizationManager<RequestAuthorizationContext> {

    private final AppUserRepository users;

    AdminAccess(AppUserRepository users) {
        this.users = users;
    }

    @Override
    public AuthorizationResult authorize(Supplier<? extends Authentication> authentication,
            RequestAuthorizationContext request) {
        boolean admin = authentication.get() instanceof JwtAuthenticationToken token
                && users.isAdmin(token.getToken().getSubject());
        return new AuthorizationDecision(admin);
    }
}
