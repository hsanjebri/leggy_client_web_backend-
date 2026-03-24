package restaurant.application.usecase.Promotion;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import restaurant.application.dto.Product.ProductDTO;
import restaurant.application.dto.Promotion.PromotionRequestDTO;
import restaurant.application.dto.Promotion.PromotionResponseDTO;
import restaurant.domain.model.Promotion;
import restaurant.domain.repository.PromotionRepository;

import java.util.List;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
public class UpdatePromotionUseCase {

    private final PromotionRepository repo;
    public PromotionResponseDTO execute(String id, PromotionRequestDTO request) {
        Promotion promo = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Promotion not found"));

        if (request.getDescription() != null) {
            promo.setDescription(request.getDescription());
        }
        if (request.getAmount() != null) {
            promo.setAmount(request.getAmount());
        }
        if (request.getStartDate() != null) {
            promo.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null) {
            promo.setEndDate(request.getEndDate());
        }
        if (request.getProductIds() != null) {
            promo.setProductIds(request.getProductIds());
        }
        if (request.getRestaurantId() != null) {
            promo.setRestaurantId(request.getRestaurantId());
        }

        repo.save(promo);

        return PromotionResponseDTO.builder()
                .id(promo.getId())
                .description(promo.getDescription())
                .amount(promo.getAmount())
                .startDate(promo.getStartDate())
                .endDate(promo.getEndDate())
                .productIds(promo.getProductIds())
                .restaurantId(promo.getRestaurantId())
                .build();
    }


}
