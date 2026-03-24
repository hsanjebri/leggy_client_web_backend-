package restaurant.domain.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import restaurant.domain.service.CloudinaryService;

import java.io.IOException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductImageStorageService {

    private final CloudinaryService cloudinaryService;

    
    private static final String FOLDER_PREFIX = "product-image/";

    public String upload(MultipartFile file) throws IOException {
        String publicId = FOLDER_PREFIX + UUID.randomUUID();
        return cloudinaryService.uploadFileWithPublicId(file, publicId);
    }
}
