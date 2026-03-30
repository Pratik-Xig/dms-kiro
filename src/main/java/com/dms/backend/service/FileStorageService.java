package com.dms.backend.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * Abstraction for file storage operations.
 *
 * <p>The current implementation ({@link com.dms.backend.service.impl.LocalFileStorageService})
 * writes files to the local filesystem. The interface allows swapping to
 * MinIO, S3, or any other storage backend by replacing the implementation
 * without changing any calling code.
 *
 * <p>Dealer isolation for file uploads is enforced in the calling service method,
 * not here. This service only handles storage mechanics and validation.
 */
public interface FileStorageService {

    /**
     * Validates and stores an uploaded file.
     *
     * <p>Validation performed before any file I/O:
     * <ol>
     *   <li>MIME type must be in the configured whitelist</li>
     *   <li>File size must not exceed the configured maximum</li>
     * </ol>
     *
     * <p>The stored filename is generated internally as {@code UUID.extension}.
     * The client-supplied filename is never used as the storage path.
     *
     * @param file         the uploaded file
     * @param subDirectory the subdirectory under the storage root (e.g., "bookings", "customers")
     * @return the stored relative path (e.g., "bookings/uuid.pdf")
     * @throws com.dms.backend.exception.BusinessRuleException if MIME type or size is invalid
     */
    String store(MultipartFile file, String subDirectory);

    /**
     * Deletes a stored file by its relative path.
     * Silently ignores the request if the file does not exist.
     *
     * @param filePath the relative path returned by {@link #store}
     */
    void delete(String filePath);
}
