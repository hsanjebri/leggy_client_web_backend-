package ordering.application.dto.Order;

public record WeeklyCourierPaymentSummary(
        String deliveryPersonId,
        String deliveryPersonName,
        int totalDeliveries,
        int totalRefusals,
        double totalDeliveryPayout,
        double bonus,
        double penalty,
        double finalPayout,
        int totalOrders ,
        double avgPayoutPerDelivery // ✅ new field


) {}