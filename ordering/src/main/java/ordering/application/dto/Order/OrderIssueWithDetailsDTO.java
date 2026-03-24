package ordering.application.dto.Order;

public record OrderIssueWithDetailsDTO(
        ReportIssueResponseDTO issue,
        OrderInfoDTO order
) {}