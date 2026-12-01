package za.co.turacomarket.shared;

import java.util.Locale;

public final class SearchText {

    private SearchText() {
    }

    /**
     * A SQL LIKE pattern matching text that contains what was typed. The typed text is
     * escaped with {@code !}, so {@code %} and {@code _} are searched for literally.
     */
    public static String containing(String typed) {
        String text = typed == null ? "" : typed.strip().toLowerCase(Locale.ROOT);
        if (text.length() > 100) {
            text = text.substring(0, 100);
        }
        return "%" + text.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }
}
