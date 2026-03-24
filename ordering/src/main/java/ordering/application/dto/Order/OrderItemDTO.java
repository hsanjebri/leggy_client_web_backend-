package ordering.application.dto.Order;

import java.util.List;

public record OrderItemDTO(
        String productId,
        String productName,
        String productImage,
        Double unitPrice,
        Integer quantity,
        Double promotionAmount,
        List<SupplementSelectionDTO> selectedSupplements
) {}

