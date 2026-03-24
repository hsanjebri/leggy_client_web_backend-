package user.application.dto.in;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ZoneDistributionDTO {
    private String zoneId;
    private String zoneName;
    private long restaurantCount;
}
