package za.co.turacomarket.shared;

import java.text.Normalizer;
import java.util.Locale;

/** Web-address friendly names, such as {@code karoo-kettle}. */
public final class Slugs {

    private static final int MAX_LENGTH = 40;

    private Slugs() {
    }

    /** May return an empty string, when the name has no letters or numbers. */
    public static String from(String name) {
        String plain = Normalizer.normalize(name, Normalizer.Form.NFKD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        return plain.length() <= MAX_LENGTH ? plain : plain.substring(0, MAX_LENGTH).replaceAll("-+$", "");
    }
}
