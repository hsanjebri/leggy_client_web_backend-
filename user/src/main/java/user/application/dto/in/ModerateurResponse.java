package user.application.dto.in;

public record ModerateurResponse(
        String username,
        String firstname,
        String lastname,
        String email,
        String phoneNumber,
        String rib
) {}
