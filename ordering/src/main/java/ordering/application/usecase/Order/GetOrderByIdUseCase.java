package ordering.application.usecase.Order;

import ordering.application.dto.Order.OrderDetailsDTO;

public interface GetOrderByIdUseCase {
    OrderDetailsDTO handle(String orderId, String clientId);
}
