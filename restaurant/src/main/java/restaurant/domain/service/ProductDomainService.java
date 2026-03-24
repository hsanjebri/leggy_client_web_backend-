package restaurant.domain.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import restaurant.application.dto.Ingredient.IngredientInfoDTO;
import restaurant.application.dto.Ingredient.IngredientResponseDTO;
import restaurant.application.dto.Supplement.SupplementInfoDTO;
import restaurant.domain.model.Category;
import restaurant.domain.model.Ingredient;
import restaurant.domain.model.Product;
import restaurant.domain.model.Supplement;
import restaurant.domain.repository.CategoryRepository;
import restaurant.domain.repository.IngredientRepository;
import restaurant.domain.repository.ProductRepository;
import restaurant.domain.repository.SupplementRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductDomainService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplementRepository supplementRepository;
    private final IngredientRepository ingredientRepository;
    private final CloudinaryService cloudinaryService;

    public Product addProduct(Product product, List<String> supplementIds, List<String> ingredientIds) {
        Optional<Category> category = categoryRepository.findById(product.getCategory().getId());

        if (category.isPresent()) {
            product.setCategory(category.get());

            if (supplementIds != null && !supplementIds.isEmpty()) {
                List<Supplement> supplements = supplementRepository.findAllById(supplementIds);
                product.setSupplements(supplements);
            }

            if (ingredientIds != null && !ingredientIds.isEmpty()) {
                List<Ingredient> ingredients = ingredientRepository.findAllById(ingredientIds);
                product.setIngredients(ingredients);
            }

            Product saved = productRepository.save(product);

            // Recharge le produit avec fetch des relations si elles sont lazy
            return productRepository.findById(saved.getId())
                    .orElseThrow(() -> new RuntimeException("Erreur lors du chargement du produit sauvegardé"));
        } else {
            throw new RuntimeException("Category not found with id: " + product.getCategory().getId());
        }
    }

    /**
     * Get products by restaurantId.
     * @param restaurantId The restaurant's ID.
     * @return List of products for the restaurant.
     */
    public Page<Product> getProductsByRestaurantId(String restaurantId, int page, int size) {
        // Optional: validate restaurant existence if needed
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return productRepository.findPageByRestaurantId(restaurantId, pageable);
    }
    public List<Product> getProductsByRestaurantId(String restaurantId) {
        return productRepository.findByRestaurantId(restaurantId);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> getProductById(String id) {
        return productRepository.findById(id);
    }

    public Product updateProduct(Product product, List<String> supplementIds, List<String> ingredientIds) {
        if (supplementIds != null) {
            List<Supplement> supplements = supplementIds.isEmpty()
                    ? List.of()
                    : supplementRepository.findAllById(supplementIds);
            product.setSupplements(supplements);
        }

        if (ingredientIds != null) {
            List<Ingredient> ingredients = ingredientIds.isEmpty()
                    ? List.of()
                    : ingredientRepository.findAllById(ingredientIds);
            product.setIngredients(ingredients);
        }

        return productRepository.save(product);
    }


    public Product updateProductImage(Product product) {
        return productRepository.save(product);
    }


    public void deleteProduct(String id) {
        Optional<Product> productOpt = productRepository.findById(id);
        if (productOpt.isPresent()) {
            Product product = productOpt.get();
            cloudinaryService.deleteFile(product.getImageUrl());
            productRepository.deleteById(id);
        } else {
            throw new RuntimeException("Product not found with id: " + id);
        }
    }


    public List<Product> getProductsByCategoryId(String categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }



    public List<Product> getProductsByRestaurantAndCategory(
            String restaurantId,
            String categoryId
    ) {
        return productRepository.findByRestaurantIdAndCategoryId(restaurantId, categoryId);
    }
    public List<SupplementInfoDTO> getSupplementsByProductId(String productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        return product.getSupplements().stream()
                .map(s -> new SupplementInfoDTO(s.getId(), s.getName(), s.getPrice()))
                .collect(Collectors.toList());
    }
    public List<IngredientInfoDTO> getIngredientsByProductId(String productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        List<Ingredient> ingredients = product.getIngredients();
        if (ingredients == null || ingredients.isEmpty()) {
            return List.of();
        }

        return ingredients.stream()
                .map(i -> new IngredientInfoDTO(i.getId(), i.getName()))
                .collect(Collectors.toList());
    }

    public List<IngredientResponseDTO> getIngredientByProductId(String productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        List<Ingredient> ingredients = product.getIngredients();
        if (ingredients == null || ingredients.isEmpty()) {
            return List.of();
        }

        return ingredients.stream()
                .map(i -> new IngredientResponseDTO(i.getId(), i.getName(),i.getCategory().getId(),i.getCreatedby()))
                .collect(Collectors.toList());
    }
    public void setPromotionIdForProduct(String productId, String promotionId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));
        product.setPromotionId(promotionId);
        productRepository.save(product);
    }

}