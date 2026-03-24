package user.application.dto.out;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class DeliveryZoneResponseDto {
    private int nbrRestaurants;
    private int nbrAssignedDrivers;
    private int maxCapacity;
}
