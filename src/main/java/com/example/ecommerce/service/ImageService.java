package com.example.ecommerce.service;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ImageService {
    private final Path uploadDir = Paths.get("src/main/resources/static/uploads");
    
    // File validation constants
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "gif", "webp");
    private static final List<String> ALLOWED_MIME_TYPES = Arrays.asList("image/jpeg", "image/png", "image/gif", "image/webp");
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB

    public ImageService() {
        try {
            Files.createDirectories(uploadDir);
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory", e);
        }
    }

    /**
     * Save an image file with validation
     * @param file The multipart file to save
     * @return The relative path to the saved file
     * @throws IllegalArgumentException if file validation fails
     * @throws IOException if file save fails
     */
    public String save(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty or null");
        }
        
        // Validate file size
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds 5MB limit. Size: " + file.getSize() / (1024 * 1024) + "MB");
        }
        
        // Validate file name and extension
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new IllegalArgumentException("File name is invalid");
        }
        
        String extension = getFileExtension(originalFilename).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("File type not allowed. Allowed types: " + ALLOWED_EXTENSIONS);
        }
        
        // Validate MIME type
        String mimeType = file.getContentType();
        if (mimeType == null || !ALLOWED_MIME_TYPES.contains(mimeType.toLowerCase())) {
            throw new IllegalArgumentException("Invalid MIME type: " + mimeType);
        }
        
        // Generate secure filename
        String secureFilename = System.currentTimeMillis() + "_" + UUID.randomUUID().toString() + "." + extension;
        Path target = uploadDir.resolve(secureFilename);
        
        // Prevent directory traversal attacks
        if (!target.normalize().startsWith(uploadDir.normalize())) {
            throw new IllegalArgumentException("Invalid file path");
        }
        
        try {
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + secureFilename;
        } catch (IOException e) {
            throw new IOException("Failed to save file: " + e.getMessage(), e);
        }
    }
    
    /**
     * Extract file extension from filename
     */
    private String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot > 0 && lastDot < filename.length() - 1) {
            return filename.substring(lastDot + 1);
        }
        return "";
    }

    public List<String> listImages() throws IOException {
        return Files.list(uploadDir)
                .filter(p -> Files.isRegularFile(p))
                .map(p -> "/uploads/" + p.getFileName().toString())
                .collect(Collectors.toList());
    }
}
