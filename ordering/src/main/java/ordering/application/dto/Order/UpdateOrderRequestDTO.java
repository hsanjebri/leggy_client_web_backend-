package ordering.application.dto.Order;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import ordering.domain.model.LivreurOrderStatus;
import ordering.domain.model.OrderStatus;
import ordering.domain.model.value.DeliveryInfo;

import java.util.List;

@Builder

public record UpdateOrderRequestDTO(
        @NotNull
        String orderId,
        List<OrderItemDTO> items,
        OrderStatus status,
        Boolean isPrepaid ,
        LivreurOrderStatus livreurStatus,
        RestaurantInfoDTO    restaurantInfoDTO,
        String livreurId
) {

}
