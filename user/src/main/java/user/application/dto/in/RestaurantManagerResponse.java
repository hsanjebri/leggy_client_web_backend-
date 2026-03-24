package user.application.dto.in;

public record RestaurantManagerResponse(
        String id,
        String username,
        String firstname,
        String lastname,
        String email,
        String phoneNumber,
        String rib
) {}
