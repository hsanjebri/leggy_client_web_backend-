package ordering.application.dto.Order;

public record MostSoldCategoryDTO(
        String categoryId,
        String categoryName,
        int totalSold
) {
}
