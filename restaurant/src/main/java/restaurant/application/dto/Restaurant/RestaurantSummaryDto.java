package restaurant.application.dto.Restaurant;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RestaurantSummaryDto {
    private String id;
    private String nom;
    private String specialite;
    private double commission;
    private double revenueTotalCommission;
}