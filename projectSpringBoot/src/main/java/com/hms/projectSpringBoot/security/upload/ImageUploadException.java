package com.hms.projectSpringBoot.security.upload;

/**
 * Thrown when an uploaded image fails security validation (type, size, magic bytes).
 */
public class ImageUploadException extends RuntimeException {

    public ImageUploadException(String message) {
        super(message);
    }
}
