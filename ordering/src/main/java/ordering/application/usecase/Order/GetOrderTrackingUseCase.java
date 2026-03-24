package ordering.application.usecase.Order;

import ordering.application.dto.Order.OrderTrackingDTO;

public interface GetOrderTrackingUseCase {
    OrderTrackingDTO handle(String orderId);
}