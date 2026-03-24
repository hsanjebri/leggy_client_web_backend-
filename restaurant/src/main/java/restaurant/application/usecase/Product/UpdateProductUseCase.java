package restaurant.application.usecase.Product;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import restaurant.application.dto.Ingredient.IngredientResponseDTO;
import restaurant.application.dto.Product.ProductRequestDTO;
import restaurant.application.dto.Product.ProductResponseDTO;
import restaurant.application.dto.Supplement.SupplementResponseDTO;
import restaurant.domain.model.Product;
import restaurant.domain.service.CategoryDomainService;
import restaurant.domain.service.IngredientDomainService;
import restaurant.domain.service.ProductDomainService;
import restaurant.domain.service.SupplementDomainService;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UpdateProductUseCase {

    private final ProductDomainService productDomainService;
    private final CategoryDomainService categoryDomainService;
    private final SupplementDomainService supplementDomainService;
    private final IngredientDomainService ingredientDomainService;

    @Autowired
    public UpdateProductUseCase(
            ProductDomainService productDomainService,
            CategoryDomainService categoryDomainService,
            SupplementDomainService supplementDomainService,
            IngredientDomainService ingredientDomainService
    ) {
        this.productDomainService = productDomainService;
        this.categoryDomainService = categoryDomainService;
        this.supplementDomainService = supplementDomainService;
        this.ingredientDomainService = ingredientDomainService;
    }

    public ProductResponseDTO execute(String id, ProductRequestDTO request) {
        Product product = productDomainService.getProductById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        if (request.getName() != null)
            product.setName(request.getName());

        if (request.getPrice() != null)
            product.setPricePostCom(request.getPrice());

        if (request.getDescription() != null)
            product.setDescription(request.getDescription());

        if (request.getCategoryId() != null)
            product.setCategoryId(request.getCategoryId());

        if (request.getStatus() != null)
            product.setStatus(request.getStatus());

        if (request.getAvailability() != null)
            product.setAvailability(request.getAvailability());

        if (request.getPreptime() != null)
            product.setPreptime(request.getPreptime());

        if (request.getCreatedby() != null)
            product.setCreatedby(request.getCreatedby());


        List<String> supplementIds = request.getSupplementIds();
        List<String> ingredientIds = request.getIngredientIds();

        Product updatedProduct = productDomainService.updateProduct(product, supplementIds, ingredientIds);

        // Fetch and map supplements
        var supplementDTOs = updatedProduct.getSupplementIds() != null
                ? supplementDomainService.getSupplementsByIds(updatedProduct.getSupplementIds()).stream()
                .map(supp -> new SupplementResponseDTO(
                        supp.getId(),
                        supp.getName(),
                        supp.getDescription(),
                        supp.getPrice()))
                .collect(Collectors.toList())
                : null;

        // Fetch and map ingredients
        var ingredientDTOs = updatedProduct.getIngredientIds() != null
                ? ingredientDomainService.getIngredientsByIds(updatedProduct.getIngredientIds()).stream()
                .map(ing -> new IngredientResponseDTO(
                        ing.getId(),
                        ing.getName(),
                        ing.getCategoryId()))
                .collect(Collectors.toList())
                : null;

        return ProductResponseDTO.builder()
                .id(updatedProduct.getId())
                .restaurantId(updatedProduct.getRestaurantId())
                .name(updatedProduct.getName())
                .pricePostCom(updatedProduct.getPricePostCom())
                .description(updatedProduct.getDescription())
                .categoryId(updatedProduct.getCategoryId())
                .preptime(updatedProduct.getPreptime())
                .supplements(supplementDTOs)
                .ingredients(ingredientDTOs)
                .imageUrl(updatedProduct.getImageUrl())
                .status(updatedProduct.getStatus())
                .availability(updatedProduct.getAvailability())
                .build();
    }
}
