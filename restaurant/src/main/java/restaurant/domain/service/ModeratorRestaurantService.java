package restaurant.domain.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import restaurant.application.dto.Product.ProductDTO;
import restaurant.application.dto.Product.ProductResponseDTO;
import restaurant.application.dto.Restaurant.*;
import restaurant.domain.model.Restaurant;
import restaurant.domain.repository.ProductRepository;
import restaurant.domain.repository.RestaurantRepository;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ModeratorRestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final ProductRepository productRepository;

    public RestaurantStatsDTO getRestaurantStats() {
        long totalRestaurants = restaurantRepository.count();
        long totalOrders = restaurantRepository.findAll()
                .stream()
                .mapToLong(r -> r.getNbrCommandesTotal() != null ? r.getNbrCommandesTotal() : 0)
                .sum();

        double totalPlatformRevenue = restaurantRepository.findAll().stream()
                .mapToDouble(r -> r.getRevenueTotalCommission() != null ? r.getRevenueTotalCommission() : 0.0)
                .sum();


        var topOrders = restaurantRepository.findTop5ByOrderByNbrCommandesTotalDesc()
                .stream()
                .map(r -> new TopRestaurantDTO(r.getId(), r.getNom(), r.getNbrCommandesTotal(), r.getAverageRating()))
                .toList();

        var topRatings = restaurantRepository.findTop5ByOrderByAverageRatingDesc()
                .stream()
                .map(r -> new TopRestaurantDTO(r.getId(), r.getNom(), r.getNbrCommandesTotal(), r.getAverageRating()))
                .toList();


     return new RestaurantStatsDTO(totalRestaurants, totalOrders, totalPlatformRevenue,topOrders, topRatings);
    }

    public List<RestaurantListItemDTO> getRestaurants(String name, String address, Integer minOrders) {
        return restaurantRepository.findAll()
                .stream()
                .filter(r -> (name == null || r.getNom().toLowerCase().contains(name.toLowerCase())) &&
                        (address == null || r.getAdresse().toLowerCase().contains(address.toLowerCase())) &&
                        (minOrders == null || r.getNbrCommandesTotal() >= minOrders))
                .map(r -> new RestaurantListItemDTO(
                        r.getNom(),
                        r.getEmail(),
                        r.getAdresse(),
                        r.getRestaurantStatus(),
                        r.getCommission()
                ))
                .toList();
    }


    public RestaurantDetailsDTO getRestaurantDetails(String restaurantId) {
        var restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found: " + restaurantId));

        var products = productRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(p -> new ProductDTO(p.getId(), p.getName(), p.getPricePostCom(),p.getPricePreCom(),p.getStatus(), p.getImageUrl()))
                .toList();

       /* var promotions = promotionRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(promo -> new PromotionDTO(promo.getId(), promo.getNom(), promo.getStatut().toString(),
                        promo.getStartDate().toString(), promo.getEndDate().toString()))
                .toList();*/

        return new RestaurantDetailsDTO(
                restaurant.getId(),
                restaurant.getNom(),
                restaurant.getEmail(),
                restaurant.getAdresse(),
                restaurant.getRestaurantStatus(),
                restaurant.getNbrCommandesTotal(),
                restaurant.getRevenueTotalCommission(),
                restaurant.getAverageRating(),
                products
                //promotions
        );
    }





}
