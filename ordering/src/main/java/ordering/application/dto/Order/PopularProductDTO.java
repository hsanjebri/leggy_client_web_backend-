package ordering.application.dto.Order;

public record PopularProductDTO(
        String productId,
         String name,
         String imageUrl,
        int totalSold
) {
}
