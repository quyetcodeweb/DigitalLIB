package app.com.thuvienso.service.impl;

import app.com.thuvienso.exception.BadRequestException;
import app.com.thuvienso.service.FileStorageService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements FileStorageService {
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");
    private final Path bookCoverDirectory = Path.of(System.getProperty("user.dir"), "uploads", "book-covers");

    @Override
    public String storeBookCover(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Vui lòng chọn ảnh bìa sách");
        }

        String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
        String extension = getExtension(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Ảnh bìa chỉ hỗ trợ JPG, PNG, WEBP hoặc GIF");
        }

        try {
            Files.createDirectories(bookCoverDirectory);
            String fileName = UUID.randomUUID() + "." + extension;
            Path destination = bookCoverDirectory.resolve(fileName).normalize();
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/book-covers/" + fileName;
        } catch (IOException e) {
            throw new BadRequestException("Không thể lưu ảnh bìa sách");
        }
    }

    private String getExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dotIndex + 1).toLowerCase();
    }
}
