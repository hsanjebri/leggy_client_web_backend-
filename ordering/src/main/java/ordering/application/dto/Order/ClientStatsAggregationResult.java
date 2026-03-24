package ordering.application.dto.Order;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClientStatsAggregationResult {
    private long totalOrders;
    private double totalAmountSpent;
}