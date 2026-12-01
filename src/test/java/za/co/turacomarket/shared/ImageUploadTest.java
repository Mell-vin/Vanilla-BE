package za.co.turacomarket.shared;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

class ImageUploadTest {

    @Test
    void removesHiddenDetailsFromAJpeg() throws IOException {
        byte[] plain = picture("jpg");
        // An EXIF segment (marker FFE1) placed right after the start of the image.
        byte[] secret = "Exif\0\0SECRET-GPS".getBytes(StandardCharsets.US_ASCII);
        ByteArrayOutputStream tagged = new ByteArrayOutputStream();
        tagged.write(plain, 0, 2);
        tagged.write(new byte[] {(byte) 0xFF, (byte) 0xE1, 0, (byte) (secret.length + 2)});
        tagged.write(secret);
        tagged.write(plain, 2, plain.length - 2);

        ImageUpload upload = ImageUpload.from(tagged.toByteArray());

        assertEquals("image/jpeg", upload.contentType());
        assertFalse(new String(upload.data(), StandardCharsets.ISO_8859_1).contains("SECRET-GPS"));
        assertTrue(ImageIO.read(new java.io.ByteArrayInputStream(upload.data())) != null);
    }

    @Test
    void acceptsAPng() throws IOException {
        ImageUpload upload = ImageUpload.from(picture("png"));

        assertEquals("image/png", upload.contentType());
        assertTrue(ImageIO.read(new java.io.ByteArrayInputStream(upload.data())) != null);
    }

    @Test
    void refusesOtherFiles() {
        byte[][] bad = {
            null, new byte[0], "<svg onload=alert(1)>".getBytes(StandardCharsets.US_ASCII),
            {(byte) 0xFF, (byte) 0xD8, 1, 2, 3, 4}, new byte[ImageUpload.MAX_BYTES + 1],
        };
        for (byte[] bytes : bad) {
            assertThrows(IllegalArgumentException.class, () -> ImageUpload.from(bytes));
        }
    }

    private static byte[] picture(String format) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(8, 8, BufferedImage.TYPE_INT_RGB), format, out);
        return out.toByteArray();
    }
}
