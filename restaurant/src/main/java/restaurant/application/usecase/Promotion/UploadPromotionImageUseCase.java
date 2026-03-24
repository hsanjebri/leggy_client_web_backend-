package restaurant.application.usecase.Promotion;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import restaurant.domain.model.Promotion;
import restaurant.domain.repository.PromotionRepository;
import restaurant.domain.service.CloudinaryService;
import restaurant.domain.service.PromoImageStorageService;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class UploadPromotionImageUseCase {

    private final PromoImageStorageService storageService;

    public String execute(MultipartFile image) throws IOException {
        return storageService.upload(image);
    }

}
