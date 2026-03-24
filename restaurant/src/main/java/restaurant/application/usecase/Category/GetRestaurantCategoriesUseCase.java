package restaurant.application.usecase.Category;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import restaurant.application.dto.Category.CategoryResponseDTO;
import restaurant.domain.model.Category;
import restaurant.domain.model.Product;
import restaurant.domain.service.CategoryDomainService;
import restaurant.domain.service.ProductDomainService;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GetRestaurantCategoriesUseCase {

    private final ProductDomainService productDomainService;
    private final CategoryDomainService categoryDomainService;

    public List<CategoryResponseDTO> execute(String restaurantId) {
        List<Product> products = productDomainService.getProductsByRestaurantId(restaurantId);

        // Récupérer les IDs de catégories uniques
        Set<String> categoryIds = products.stream()
                .map(Product::getCategoryId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // Récupérer les catégories depuis le service
        List<Category> categories = categoryDomainService.getCategoriesByIds(new ArrayList<>(categoryIds));

        // Mapper vers DTO
        return categories.stream()
                .map(c -> new CategoryResponseDTO(c.getId(), c.getName()))
                .collect(Collectors.toList());
    }
}
