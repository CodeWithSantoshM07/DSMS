package com.dsms.service;

import com.dsms.exception.BadRequestException;
import com.dsms.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Stores uploaded documents on the local filesystem under the configured
 * upload directory (default ./uploads). The database only keeps the relative
 * file reference/path - simpler to explain in a viva than storing BLOBs.
 */
@Service
public class FileStorageService {

    private final Path uploadDir;

    public FileStorageService(@Value("${dsms.upload-dir:uploads}") String uploadDir) {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory", e);
        }
    }

    /** Saves a multipart file, returning its unique stored file name. */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Uploaded file is empty");
        }
        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "file" : file.getOriginalFilename());
        // Unique name to avoid collisions between different students' uploads.
        String storedName = UUID.randomUUID().toString() + "_" + original;
        Path target = this.uploadDir.resolve(storedName).normalize();
        if (!target.startsWith(this.uploadDir)) {
            throw new BadRequestException("Invalid file path");
        }
        try {
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BadRequestException("Could not store file: " + e.getMessage());
        }
        return storedName;
    }

    /** Loads a stored file by its stored name for download. */
    public Resource loadAsResource(String storedName) {
        Path file = this.uploadDir.resolve(storedName).normalize();
        if (!file.startsWith(this.uploadDir) || !Files.exists(file)) {
            throw new ResourceNotFoundException("File not found: " + storedName);
        }
        try {
            return new UrlResource(file.toUri());
        } catch (MalformedURLException e) {
            throw new ResourceNotFoundException("File not found: " + storedName);
        }
    }
}
