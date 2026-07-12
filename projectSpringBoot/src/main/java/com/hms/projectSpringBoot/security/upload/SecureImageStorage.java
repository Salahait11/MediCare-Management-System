package com.hms.projectSpringBoot.security.upload;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Validates and stores avatar/profile images safely:
 * <ul>
 *   <li>Max size (default 2 MiB)</li>
 *   <li>Whitelist MIME + extension</li>
 *   <li>Magic-byte sniff (JPEG / PNG / WebP) — ignores client Content-Type spoofing</li>
 *   <li>Random UUID filename; extension derived from sniffed type (not original name)</li>
 *   <li>Rejects SVG/HTML/executable polyglots by content sniff</li>
 * </ul>
 */
@Component
public class SecureImageStorage {

    public static final long DEFAULT_MAX_BYTES = 2L * 1024 * 1024; // 2 MiB

    private static final Set<String> ALLOWED_MIME = Set.of(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/webp"
    );

    private static final Set<String> ALLOWED_EXT = Set.of(
            ".jpg", ".jpeg", ".png", ".webp"
    );

    private static final Map<String, String> EXT_BY_SNIFF = Map.of(
            "jpeg", ".jpg",
            "png", ".png",
            "webp", ".webp"
    );

    private final Path imagesDir;
    private final long maxBytes;

    public SecureImageStorage(
            @Value("${images.dir}") String imagesDir,
            @Value("${security.upload.max-bytes:2097152}") long maxBytes) {
        this.imagesDir = Paths.get(imagesDir).toAbsolutePath().normalize();
        this.maxBytes = maxBytes > 0 ? maxBytes : DEFAULT_MAX_BYTES;
    }

    /**
     * Validate and store image. Returns relative path for DB (e.g. {@code imagesDir/uuid.jpg}).
     */
    public String storeAvatar(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ImageUploadException("Empty file");
        }

        if (file.getSize() > maxBytes) {
            throw new ImageUploadException(
                    "File too large (max " + (maxBytes / 1024) + " KB)");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new ImageUploadException(
                    "Invalid content type. Allowed: JPEG, PNG, WebP");
        }

        String original = file.getOriginalFilename();
        if (original != null) {
            // Path traversal / null-byte in name
            if (original.contains("..") || original.contains("/") || original.contains("\\")
                    || original.indexOf('\0') >= 0) {
                throw new ImageUploadException("Invalid file name");
            }
            String ext = extensionOf(original);
            if (!ext.isEmpty() && !ALLOWED_EXT.contains(ext)) {
                throw new ImageUploadException(
                        "Invalid file extension. Allowed: .jpg, .jpeg, .png, .webp");
            }
        }

        byte[] header;
        try (InputStream in = file.getInputStream()) {
            header = in.readNBytes(16);
        } catch (IOException e) {
            throw new ImageUploadException("Unable to read uploaded file");
        }

        if (header.length < 12) {
            throw new ImageUploadException("File content too short or corrupt");
        }

        // Reject obvious HTML/SVG disguised as image (XSS when served)
        if (looksLikeHtmlOrSvg(header)) {
            throw new ImageUploadException("File content is not a safe image");
        }

        String sniffed = sniffImageType(header);
        if (sniffed == null) {
            throw new ImageUploadException(
                    "File signature does not match JPEG, PNG or WebP");
        }

        // Content-Type must agree with magic bytes (blocks MIME spoofing)
        if (!mimeMatchesSniff(contentType, sniffed)) {
            throw new ImageUploadException(
                    "Content-Type does not match file content");
        }

        String safeExt = EXT_BY_SNIFF.get(sniffed);
        String randomFileName = UUID.randomUUID() + safeExt;

        try {
            if (!Files.exists(imagesDir)) {
                Files.createDirectories(imagesDir);
            }
            Path target = imagesDir.resolve(randomFileName).normalize();
            if (!target.startsWith(imagesDir)) {
                throw new ImageUploadException("Invalid storage path");
            }
            // Re-open stream for full copy (header was only a peek)
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
            // Defense: stored size check
            long stored = Files.size(target);
            if (stored > maxBytes) {
                Files.deleteIfExists(target);
                throw new ImageUploadException("Stored file exceeds size limit");
            }
            return "imagesDir/" + randomFileName;
        } catch (ImageUploadException e) {
            throw e;
        } catch (IOException e) {
            throw new ImageUploadException("Failed to store image: " + e.getMessage());
        }
    }

    static String extensionOf(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot).toLowerCase(Locale.ROOT);
    }

    /**
     * @return "jpeg" | "png" | "webp" | null
     */
    static String sniffImageType(byte[] header) {
        // JPEG: FF D8 FF
        if (header.length >= 3
                && (header[0] & 0xFF) == 0xFF
                && (header[1] & 0xFF) == 0xD8
                && (header[2] & 0xFF) == 0xFF) {
            return "jpeg";
        }
        // PNG: 89 50 4E 47 0D 0A 1A 0A
        if (header.length >= 8
                && (header[0] & 0xFF) == 0x89
                && header[1] == 0x50
                && header[2] == 0x4E
                && header[3] == 0x47
                && header[4] == 0x0D
                && header[5] == 0x0A
                && header[6] == 0x1A
                && header[7] == 0x0A) {
            return "png";
        }
        // WebP: RIFF....WEBP
        if (header.length >= 12
                && header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F'
                && header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P') {
            return "webp";
        }
        return null;
    }

    static boolean looksLikeHtmlOrSvg(byte[] header) {
        String start = new String(header, 0, Math.min(header.length, 16),
                java.nio.charset.StandardCharsets.US_ASCII)
                .toLowerCase(Locale.ROOT)
                .trim();
        return start.startsWith("<svg")
                || start.startsWith("<?xml")
                || start.startsWith("<!doctype")
                || start.startsWith("<html")
                || start.startsWith("<script");
    }

    static boolean mimeMatchesSniff(String contentType, String sniffed) {
        String ct = contentType.toLowerCase(Locale.ROOT);
        return switch (sniffed) {
            case "jpeg" -> ct.equals("image/jpeg") || ct.equals("image/jpg");
            case "png" -> ct.equals("image/png");
            case "webp" -> ct.equals("image/webp");
            default -> false;
        };
    }
}
