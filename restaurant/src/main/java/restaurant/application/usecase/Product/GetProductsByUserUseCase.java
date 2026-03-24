package restaurant.application.usecase.Product;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import restaurant.domain.model.Product;
import restaurant.domain.model.Restaurant;
import restaurant.domain.repository.RestaurantRepository;
import restaurant.domain.service.ProductDomainService;

import java.util.List;

@AllArgsConstructor
@Component
public class GetProductsByUserUseCase {

    private final RestaurantRepository restaurantRepository;
    private final ProductDomainService productDomainService;

    public List<Product> execute(String userId) {
        Restaurant restaurant = restaurantRepository
                .findByCreatedBy(userId)
                .orElseThrow(() -> new RuntimeException(
                        "Aucun restaurant associé à l’utilisateur " + userId));

        return productDomainService.getProductsByRestaurantId(restaurant.getId());
    }
}

