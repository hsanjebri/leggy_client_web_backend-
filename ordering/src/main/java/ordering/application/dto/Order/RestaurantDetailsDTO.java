package ordering.application.dto.Order;

public record RestaurantDetailsDTO(
        String restaurantId,
        String name,
        String phone,
        String address
) {
}
