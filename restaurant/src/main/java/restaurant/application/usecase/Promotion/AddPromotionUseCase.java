package restaurant.application.usecase.Promotion;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import restaurant.application.dto.Product.ProductDTO;
import restaurant.application.dto.Promotion.PromotionRequestDTO;
import restaurant.application.dto.Promotion.PromotionResponseDTO;
import restaurant.domain.model.Promotion;
import restaurant.domain.repository.PromotionRepository;
import restaurant.domain.service.ProductDomainService;
import restaurant.domain.service.ProductQueryService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AddPromotionUseCase {

    private static final Logger log = LoggerFactory.getLogger(AddPromotionUseCase.class);

    private final PromotionRepository repo;
    private final ProductQueryService productQueryService;
    private final ProductDomainService productDomainService;


    public PromotionResponseDTO execute(PromotionRequestDTO request, String restaurantId) {
        List<String> productIds = request.getProductIds();

        log.info("Creating promotion for restaurant {} with products: {}", restaurantId, productIds);

        if (productIds == null || productIds.isEmpty()) {
            log.warn("No product IDs provided in the promotion request.");
            throw new IllegalArgumentException("Product IDs list is missing or empty in the request.");
        }

        boolean conflictExists = repo.findAll().stream().anyMatch(existing ->
                existing.getProductIds() != null &&
                        existing.getProductIds().stream().anyMatch(productIds::contains) &&
                        isActive(existing)
        );

        if (conflictExists) {
            log.warn("Promotion conflict detected with active promotions for some products: {}", productIds);
            throw new IllegalArgumentException("One or more products already have an active promotion.");
        }

        Promotion promo = Promotion.builder()
                .description(request.getDescription())
                .amount(request.getAmount())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .productIds(productIds)
                .restaurantId(restaurantId)
                .imageUrl(request.getImageUrl())
                .build();

        promo = repo.save(promo);

        log.info("Promotion saved with ID: {}", promo.getId());

        for (String productId : productIds) {
            productDomainService.setPromotionIdForProduct(productId, promo.getId());
        }
        log.info("Promotion saved with ID: {}", promo.getId());

        List<ProductDTO> productDTOs = productQueryService.getProductsByIds(productIds);
        log.info("Products fetched: {}", productDTOs);

        return PromotionResponseDTO.builder()
                .id(promo.getId())
                .description(promo.getDescription())
                .amount(promo.getAmount())
                .startDate(promo.getStartDate())
                .endDate(promo.getEndDate())
                .productIds(productIds)
                .products(productDTOs)
                .imageUrl(promo.getImageUrl())
                .restaurantId(promo.getRestaurantId())
                .build();
    }

    private boolean isActive(Promotion promo) {
        LocalDateTime now = LocalDateTime.now();
        return (promo.getStartDate() == null || !promo.getStartDate().isAfter(now)) &&
                (promo.getEndDate() == null || !promo.getEndDate().isBefore(now));
    }
}
