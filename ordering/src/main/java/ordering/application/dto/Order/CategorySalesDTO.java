package ordering.application.dto.Order;

public record CategorySalesDTO(
        String categoryId,
        String categoryName,
        int totalSold
) {}
