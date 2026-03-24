package user.application.dto.in;

public record LoginRestoManagerResponse(
        String token,
        String refreshToken,
        String role,
        String restaurantId
) {}
