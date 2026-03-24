package ordering.application.dto.Order;

public record ClientInfoDTO(
        String clientId,
        String firstName,
        String lastName,
        String phone,
        String address,
        Double longitude,
        Double latitude
) {


}
