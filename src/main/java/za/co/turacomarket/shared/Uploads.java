package za.co.turacomarket.shared;

import java.io.IOException;
import java.time.Duration;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

/** Turning web uploads into pictures, and pictures back into responses. */
public final class Uploads {

    private Uploads() {
    }

    public static ImageUpload picture(MultipartFile file) {
        try {
            return ImageUpload.from(file.getBytes());
        } catch (IllegalArgumentException problem) {
            throw new ApiException(HttpStatus.BAD_REQUEST, problem.getMessage());
        } catch (IOException problem) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "The upload could not be read.");
        }
    }

    /** A changed picture gets a new address, so this one can be cached for a long time. */
    public static ResponseEntity<byte[]> respond(String contentType, byte[] data) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePublic())
                .contentType(MediaType.parseMediaType(contentType))
                .body(data);
    }
}
