package za.co.turacomarket.identity;

import java.util.UUID;

public record UserAccount(UUID id, String email, String displayName, String role) {
}
