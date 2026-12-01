package za.co.turacomarket.shared;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Set;

/**
 * Checks an uploaded picture by its content, never by its file name, and removes hidden
 * details such as the GPS position a phone adds. Only JPEG and PNG are accepted.
 */
public record ImageUpload(String contentType, byte[] data) {

    public static final int MAX_BYTES = 5 * 1024 * 1024;

    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};

    private static final Set<String> PNG_METADATA = Set.of("eXIf", "tEXt", "zTXt", "iTXt", "tIME");

    /** @throws IllegalArgumentException with a message that can be shown to the user */
    public static ImageUpload from(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            throw new IllegalArgumentException("Choose a picture.");
        }
        if (bytes.length > MAX_BYTES) {
            throw new IllegalArgumentException("The picture must be 5 MB or smaller.");
        }
        if (bytes.length > 4 && (bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xD8) {
            return new ImageUpload("image/jpeg", cleanJpeg(bytes));
        }
        if (bytes.length > 8 && Arrays.equals(bytes, 0, 8, PNG_SIGNATURE, 0, 8)) {
            return new ImageUpload("image/png", cleanPng(bytes));
        }
        throw new IllegalArgumentException("Use a JPEG or PNG picture.");
    }

    /** Drops the EXIF, XMP, IPTC and comment segments that come before the picture data. */
    private static byte[] cleanJpeg(byte[] in) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(in.length);
        out.write(in, 0, 2);
        int at = 2;
        while (at + 4 <= in.length && (in[at] & 0xFF) == 0xFF) {
            int marker = in[at + 1] & 0xFF;
            if (marker == 0xDA) { // start of scan: the rest is the picture
                out.write(in, at, in.length - at);
                return out.toByteArray();
            }
            int length = ((in[at + 2] & 0xFF) << 8) | (in[at + 3] & 0xFF);
            if (length < 2 || at + 2 + length > in.length) {
                break;
            }
            boolean metadata = marker == 0xE1 || marker == 0xED || marker == 0xFE;
            if (!metadata) {
                out.write(in, at, length + 2);
            }
            at += length + 2;
        }
        throw new IllegalArgumentException("That picture is damaged.");
    }

    private static byte[] cleanPng(byte[] in) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(in.length);
        out.write(in, 0, 8);
        int at = 8;
        while (at + 12 <= in.length) {
            int length = ByteBuffer.wrap(in, at, 4).getInt();
            if (length < 0 || length > in.length - at - 12) {
                break;
            }
            String type = new String(in, at + 4, 4, java.nio.charset.StandardCharsets.US_ASCII);
            if (!PNG_METADATA.contains(type)) {
                out.write(in, at, length + 12);
            }
            at += length + 12;
            if (type.equals("IEND")) {
                return out.toByteArray();
            }
        }
        throw new IllegalArgumentException("That picture is damaged.");
    }
}
