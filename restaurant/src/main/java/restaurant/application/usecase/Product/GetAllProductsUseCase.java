package restaurant.application.usecase.Product;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import restaurant.application.dto.Ingredient.IngredientResponseDTO;
import restaurant.application.dto.Product.ProductResponseDTO;
import restaurant.application.dto.Supplement.SupplementResponseDTO;
import restaurant.domain.model.Product;
import restaurant.domain.service.IngredientDomainService;
import restaurant.domain.service.ProductDomainService;
import restaurant.domain.service.SupplementDomainService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GetAllProductsUseCase {

    private final ProductDomainService productDomainService;
    private final SupplementDomainService supplementDomainService;
    private final IngredientDomainService ingredientDomainService;

    public List<ProductResponseDTO> execute() {
        return productDomainService.getAllProducts()
                .stream()
                .map(product -> {
                    // Fetch and map supplements
                    List<SupplementResponseDTO> supplementDTOs = product.getSupplementIds() != null
                            ? supplementDomainService.getSupplementsByIds(product.getSupplementIds()).stream()
                            .map(supp -> new SupplementResponseDTO(
                                    supp.getId(),
                                    supp.getName(),
                                    supp.getDescription(),
                                    supp.getPrice()))
                            .collect(Collectors.toList())
                            : null;

                    // Fetch and map ingredients
                    List<IngredientResponseDTO> ingredientDTOs = product.getIngredientIds() != null
                            ? ingredientDomainService.getIngredientsByIds(product.getIngredientIds()).stream()
                            .map(ing -> new IngredientResponseDTO(
                                    ing.getId(),
                                    ing.getName(),
                                    ing.getCategoryId()))
                            .collect(Collectors.toList())
                            : null;

                    return ProductResponseDTO.builder()
                            .id(product.getId())
                            .restaurantId(product.getRestaurantId())
                            .name(product.getName())
                            .pricePostCom(product.getPricePostCom())
                            .description(product.getDescription())
                            .categoryId(product.getCategoryId())
                            .preptime(product.getPreptime())
                            .supplements(supplementDTOs)
                            .ingredients(ingredientDTOs)
                            .imageUrl(product.getImageUrl())
                            .status(product.getStatus())
                            .availability(product.getAvailability())
                            .build();
                })
                .collect(Collectors.toList());
    }
}
