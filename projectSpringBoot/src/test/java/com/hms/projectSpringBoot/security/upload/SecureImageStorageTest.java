package com.hms.projectSpringBoot.security.upload;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SecureImageStorageTest {

    @TempDir
    Path tempDir;

    private SecureImageStorage storage;

    // JPEG magic + padding (header sniff needs >= 12 bytes)
    private static final byte[] JPEG_MIN = new byte[]{
            (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0,
            0, 0, 0, 0, 0, 0, 0, 0, 0, 0, (byte) 0xFF, (byte) 0xD9
    };

    // PNG signature + padding
    private static final byte[] PNG_HEADER = new byte[]{
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
            0, 0, 0, 0, 0, 0, 0, 0
    };

    @BeforeEach
    void setUp() {
        storage = new SecureImageStorage(tempDir.toString(), 2048);
    }

    @Test
    void acceptsValidJpeg() {
        MockMultipartFile file = new MockMultipartFile(
                "imageFile", "photo.jpg", "image/jpeg", JPEG_MIN);
        String path = storage.storeAvatar(file);
        assertTrue(path.startsWith("imagesDir/"));
        assertTrue(path.endsWith(".jpg"));
    }

    @Test
    void acceptsValidPng() {
        MockMultipartFile file = new MockMultipartFile(
                "imageFile", "pic.png", "image/png", PNG_HEADER);
        String path = storage.storeAvatar(file);
        assertTrue(path.endsWith(".png"));
    }

    @Test
    void rejectsSvgDisguisedAsPng() {
        byte[] svg = "<svg xmlns='http://www.w3.org/2000/svg'></svg>".getBytes();
        MockMultipartFile file = new MockMultipartFile(
                "imageFile", "x.png", "image/png", svg);
        ImageUploadException ex = assertThrows(ImageUploadException.class,
                () -> storage.storeAvatar(file));
        assertTrue(ex.getMessage().toLowerCase().contains("safe")
                || ex.getMessage().toLowerCase().contains("signature")
                || ex.getMessage().toLowerCase().contains("content"));
    }

    @Test
    void rejectsExeExtension() {
        MockMultipartFile file = new MockMultipartFile(
                "imageFile", "malware.exe", "image/jpeg", JPEG_MIN);
        assertThrows(ImageUploadException.class, () -> storage.storeAvatar(file));
    }

    @Test
    void rejectsOversized() {
        byte[] big = new byte[3000];
        big[0] = (byte) 0xFF;
        big[1] = (byte) 0xD8;
        big[2] = (byte) 0xFF;
        MockMultipartFile file = new MockMultipartFile(
                "imageFile", "big.jpg", "image/jpeg", big);
        ImageUploadException ex = assertThrows(ImageUploadException.class,
                () -> storage.storeAvatar(file));
        assertTrue(ex.getMessage().toLowerCase().contains("large"));
    }

    @Test
    void rejectsMimeMismatch() {
        // PNG bytes with JPEG content-type
        MockMultipartFile file = new MockMultipartFile(
                "imageFile", "x.jpg", "image/jpeg", PNG_HEADER);
        assertThrows(ImageUploadException.class, () -> storage.storeAvatar(file));
    }

    @Test
    void rejectsPathTraversalName() {
        MockMultipartFile file = new MockMultipartFile(
                "imageFile", "../evil.jpg", "image/jpeg", JPEG_MIN);
        assertThrows(ImageUploadException.class, () -> storage.storeAvatar(file));
    }

    @Test
    void sniffHelpers() {
        assertEquals("jpeg", SecureImageStorage.sniffImageType(JPEG_MIN));
        assertEquals("png", SecureImageStorage.sniffImageType(PNG_HEADER));
        assertTrue(SecureImageStorage.looksLikeHtmlOrSvg("<svg".getBytes()));
        assertEquals(".png", SecureImageStorage.extensionOf("a.PNG"));
    }
}
