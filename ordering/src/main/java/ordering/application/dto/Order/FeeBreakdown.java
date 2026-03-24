package ordering.application.dto.Order;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class FeeBreakdown {
    double baseFee;
    double distanceFee;
    double weatherFee;
    double total;
}