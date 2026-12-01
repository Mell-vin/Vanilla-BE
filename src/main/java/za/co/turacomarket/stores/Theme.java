package za.co.turacomarket.stores;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** What a seller may change about the look of their store. The layout is the same for all. */
@Embeddable
public record Theme(
        @Column(name = "primary_colour") @NotNull @Pattern(regexp = COLOUR) String primary,
        @Column(name = "secondary_colour") @NotNull @Pattern(regexp = COLOUR) String secondary,
        @Column(name = "tertiary_colour") @NotNull @Pattern(regexp = COLOUR) String tertiary,
        @Column(name = "heading_font") @NotNull @Pattern(regexp = HEADING_FONTS) String headingFont,
        @Column(name = "body_font") @NotNull @Pattern(regexp = BODY_FONTS) String bodyFont,
        @Column(name = "heading_size") @Min(28) @Max(56) short headingSize,
        @Column(name = "body_size") @Min(14) @Max(20) short bodySize) {

    static final String COLOUR = "#[0-9a-fA-F]{6}";

    /** Keep in step with the fonts the website loads. */
    static final String HEADING_FONTS = "Instrument Serif|Fraunces|Lora|Manrope|Karla|Work Sans";

    static final String BODY_FONTS = "Manrope|Karla|Work Sans|Lora";

    public static final Theme DEFAULT =
            new Theme("#14503A", "#E6EEE6", "#8E1033", "Instrument Serif", "Manrope", (short) 40, (short) 16);
}
