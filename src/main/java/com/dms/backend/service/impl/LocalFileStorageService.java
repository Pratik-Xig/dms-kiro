package com.dms.backend.service.impl;

import com.dms.backend.config.AppProperties;
import com.dms.backend.exception.BusinessRuleException;
import com.dms.backend.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Local filesystem implementation of {@link FileStorageService}.
 *
 * <p>Files are written to {@code FILE_STORAGE_PATH/subDirectory/UUID.ext}.
 * The client-supplied filename is never used — the storage path is always
 * server-generated to prevent path traversal attacks.
 *
 * <p>Security measures:
 * <ul>
 *   <li>MIME type validated against configured whitelist before any I/O</li>
 *   <li>File size validated against configured maximum before any I/O</li>
 *   <li>Storage path is always {@code basePath/subDirectory/UUID.ext} — no user input in path</li>
 *   <li>Target directory is created automatically if it does not exist</li>
 *   <li>Path traversal is prevented by using {@link Path#normalize()} and
 *       verifying the resolved path starts with the base path</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LocalFileStorageService implements FileStorageService {

    private final AppProperties appProperties;

    @Override
    public String store(MultipartFile file, String subDirectory) {
        AppProperties.FileStorage config = appProperties.getFileStorage();

        // Step 1 — MIME type validation (before any file I/O)
        String contentType = file.getContentType();
        if (contentType == null || !config.getAllowedMimeTypes().contains(contentType)) {
            throw new BusinessRuleException(
                    "File type not allowed. Allowed types: " + config.getAllowedMimeTypes());
        }

        // Step 2 — File size validation (before any file I/O)
        if (file.getSize() > config.getMaxSizeBytes()) {
            throw new BusinessRuleException(
                    "File size exceeds the maximum allowed size of "
                            + (config.getMaxSizeBytes() / 1_048_576) + " MB");
        }

        // Step 3 — Generate a safe server-controlled storage path
        String extension = extractExtension(file.getOriginalFilename());
        String storedFilename = UUID.randomUUID() + extension;

        // Sanitize subDirectory to prevent path traversal
        String sanitizedSubDir = Paths.get(subDirectory).normalize().toString();
        if (sanitizedSubDir.contains("..")) {
            throw new BusinessRuleException("Invalid storage subdirectory");
        }

        Path basePath = Paths.get(config.getBasePath()).toAbsolutePath().normalize();
        Path targetDir = basePath.resolve(sanitizedSubDir).normalize();

        // Verify the resolved target directory is still within the base path
        if (!targetDir.startsWith(basePath)) {
            throw new BusinessRuleException("Invalid storage subdirectory");
        }

        Path targetFile = targetDir.resolve(storedFilename);

        try {
            // Create directory structure if it does not exist
            Files.createDirectories(targetDir);
            Files.copy(file.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            log.error("Failed to store file: {}", e.getMessage(), e);
            throw new BusinessRuleException("File storage failed. Please try again.");
        }

        // Return relative path from base (e.g., "bookings/uuid.pdf")
        return sanitizedSubDir + "/" + storedFilename;
    }

    @Override
    public void delete(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            return;
        }

        Path basePath = Paths.get(appProperties.getFileStorage().getBasePath())
                .toAbsolutePath().normalize();
        Path target = basePath.resolve(filePath).normalize();

        // Verify the resolved path is within the base path before deleting
        if (!target.startsWith(basePath)) {
            log.warn("Attempted to delete file outside storage root: {}", filePath);
            return;
        }

        try {
            Files.deleteIfExists(target);
        } catch (IOException e) {
            log.warn("Failed to delete file {}: {}", filePath, e.getMessage());
            // Silently ignore — deletion failure is non-critical
        }
    }

    /**
     * Extracts the file extension from the original filename.
     * Returns an empty string if no extension is found.
     * The original filename is used only to extract the extension — never as a path.
     */
    private String extractExtension(String originalFilename) {
        if (originalFilename == null || !originalFilename.contains(".")) {
            return "";
        }
        String ext = originalFilename.substring(originalFilename.lastIndexOf('.'));
        // Only allow safe single-segment extensions (e.g., .pdf, .jpg)
        if (ext.contains("/") || ext.contains("\\") || ext.length() > 10) {
            return "";
        }
        return ext.toLowerCase();
    }
}
