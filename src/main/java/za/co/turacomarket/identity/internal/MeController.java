package za.co.turacomarket.identity.internal;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import za.co.turacomarket.identity.UserAccount;
import za.co.turacomarket.identity.UserAccounts;

@RestController
@RequestMapping("/api/v1/me")
class MeController {

    private final UserAccounts accounts;

    MeController(UserAccounts accounts) {
        this.accounts = accounts;
    }

    @GetMapping
    @Operation(summary = "The signed-in user. Creates the account on the first call.")
    UserAccount me(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token) {
        return accounts.signedIn(token);
    }
}
