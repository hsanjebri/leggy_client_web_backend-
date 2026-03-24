package ordering.application.usecase.Order;

import ordering.application.dto.Order.ReportIssueRequestDTO;
import ordering.application.dto.Order.ReportIssueResponseDTO;

public interface ReportOrderIssueUseCase {
    /**
     * @param request the problem report payload (orderId, type, description)
     * @param userId  the id of the reporting user, extracted from JWT
     */
    ReportIssueResponseDTO handle(ReportIssueRequestDTO request, String userId);
}
