package ordering.domain.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ordering.application.dto.Order.FeeBreakdown;
import ordering.domain.model.value.RestaurantInfo;
import ordering.domain.interfaces.WeatherService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Service
@Slf4j

public class DeliveryFeeCalculator {

    private final WeatherService weatherService;
    private final PayoutConfigService payoutConfigService;
    private final GoogleMapService googleMapService; // Injecting GoogleMapService

    /**
     * Calculates the detailed breakdown of the delivery fee.
     *
     * @param clientLat Latitude of the client.
     * @param clientLon Longitude of the client.
     * @param restaurant The restaurant's information containing latitude and longitude.
     * @return A FeeBreakdown object containing the detailed fee components.
     */
    public FeeBreakdown calculateFeeDetailed(double clientLat, double clientLon, RestaurantInfo restaurant) {
        // Get the distance from Google Maps Distance Matrix API
        String origin = clientLat + "," + clientLon;
        String destination = restaurant.getLatitude() + "," + restaurant.getLongitude();

        // Request distance data
        Map<String, Object> response = googleMapService.getDistanceMatrix(origin, destination);

        // Extract the distance (assuming it is in the response)
        double distance = extractDistanceFromResponse(response);

        // Get dynamic values from the payout config
        var payoutConfig = payoutConfigService.getPayoutConfigById("default")
                .orElseThrow(() -> new IllegalStateException("Default payout configuration not found"));

        // Fee calculations
        double baseFee = payoutConfig.getBaseDeliveryFee();
        double perKmFee = payoutConfig.getCostPerKm();
        double tieredPerKmFee = perKmFee * 1.5;  // Tiered fee example
        double weatherFee = payoutConfig.getWeatherFee();

        // Distance-based fee (tiered)
        double distanceFee = distance <= 5 ? distance * perKmFee :
                (5 * perKmFee) + ((distance - 5) * tieredPerKmFee);

        // Weather fee check
        boolean badWeather = weatherService.isBadWeather(clientLat, clientLon);
        double appliedWeatherFee = badWeather ? weatherFee : 0.0;

        // Total fee calculation
        double total = baseFee + distanceFee + appliedWeatherFee;

        return FeeBreakdown.builder()
                .baseFee(baseFee)
                .distanceFee(Math.round(distanceFee * 100.0) / 100.0)
                .weatherFee(appliedWeatherFee)
                .total(Math.round(total * 100.0) / 100.0)
                .build();
    }

    /**
     * Extracts the distance value from the Google Maps API response.
     * This method assumes that the response follows the typical structure returned by the Google Maps Distance Matrix API.
     */
    private double extractDistanceFromResponse(Map<String, Object> response) {
        // Extract rows from the response
        List<Map<String, Object>> rows = (List<Map<String, Object>>) response.get("rows");

        // Check if rows are not empty
        if (rows != null && !rows.isEmpty()) {
            // Get the first row
            Map<String, Object> firstRow = rows.get(0);

            // Extract elements from the first row
            List<Map<String, Object>> elements = (List<Map<String, Object>>) firstRow.get("elements");

            // Check if elements are not empty
            if (elements != null && !elements.isEmpty()) {
                // Get the first element (distance information for the first destination)
                Map<String, Object> element = elements.get(0);

                // Check if the status is OK
                String status = (String) element.get("status");
                if ("OK".equals(status)) {
                    // Extract the distance information
                    Map<String, Object> distance = (Map<String, Object>) element.get("distance");

                    // Distance is typically in meters, so we convert it to kilometers
                    if (distance != null && distance.containsKey("value")) {
                        double distanceValue = ((Number) distance.get("value")).doubleValue();
                        return distanceValue / 1000.0; // Convert meters to kilometers
                    } else {
                        log.warn("❌ Missing distance value in element: {}", element);
                    }
                } else {
                    log.warn("⚠️ Google Maps response status not OK: {}", status);
                }
            } else {
                log.warn("⚠️ No elements found in Distance Matrix response row");
            }
        } else {
            log.warn("⚠️ Empty 'rows' in Google Maps response");
        }

        // If no valid distance found, return a default value or handle accordingly
        return -1.0;  // You could also throw an exception or handle the error based on your requirements
    }

}
