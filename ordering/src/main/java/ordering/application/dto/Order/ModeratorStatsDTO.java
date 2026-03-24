package ordering.application.dto.Order;

public record ModeratorStatsDTO(
        String moderatorId,
        int totalIssuesHandled,
        int issuesResolved,
        double avgResolutionTimeHours,
        double resolutionRate
) {}
