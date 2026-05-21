package app.com.thuvienso.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    String storeBookCover(MultipartFile file);
}
