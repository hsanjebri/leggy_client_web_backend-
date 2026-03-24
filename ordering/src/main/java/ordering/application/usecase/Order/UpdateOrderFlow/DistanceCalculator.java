package ordering.application.usecase.Order.UpdateOrderFlow;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ordering.domain.model.Order;
import ordering.domain.service.GoogleMapService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class DistanceCalculator {

    private final GoogleMapService googleMapsService;

    public record DistanceResult(double km, String eta, int etaMinutes) {}

    public DistanceResult calculateDistance(Order order) {
        final String clientLoc = order.getClient().getLatitude() + "," + order.getClient().getLongitude();
        final String restLoc = order.getRestaurant().getLatitude() + "," + order.getRestaurant().getLongitude();

        if (clientLoc.equals(restLoc)) {
            log.warn("⚠️ Client and Restaurant have identical coordinates: {}. Forcing fallback values.", clientLoc);
            return new DistanceResult(0.0, "1 min", 1);
        }

        log.info("🧭 Querying Google Maps Distance Matrix: {} → {}", clientLoc, restLoc);
        Map<String, Object> mapResp = googleMapsService.getDistanceMatrix(clientLoc, restLoc);
        log.debug("🌐 Google Maps API raw response: {}", mapResp);

        if (mapResp == null || !mapResp.containsKey("rows")) {
            log.warn("❌ No 'rows' in Distance Matrix response or response is null");
            return new DistanceResult(-1, "unknown", -1);
        }

        List<Map<String, Object>> rows = castToListOfMaps(mapResp.get("rows"));
        if (rows.isEmpty()) {
            log.warn("⚠️ Empty 'rows' in Google Maps response");
            return new DistanceResult(-1, "unknown", -1);
        }

        List<Map<String, Object>> elements = castToListOfMaps(rows.getFirst().get("elements"));
        if (elements.isEmpty()) {
            log.warn("⚠️ No elements found in Distance Matrix response row");
            return new DistanceResult(-1, "unknown", -1);
        }

        Map<String, Object> elem = elements.getFirst();
        String status = (String) elem.get("status");
        log.info("🧪 Element status: {}", status);

        if (!"OK".equals(status)) {
            log.warn("⚠️ Google Maps element status not OK: {}", status);
            return new DistanceResult(-1, "unknown", -1);
        }

        Map<String, Object> distance = castToMap(elem.get("distance"));
        Map<String, Object> duration = castToMap(elem.get("duration"));
        if (distance == null || duration == null) {
            log.warn("❌ Missing distance or duration in element: {}", elem);
            return new DistanceResult(-1, "unknown", -1);
        }

        double km = ((Number) distance.get("value")).doubleValue() / 1000.0;
        String eta = (String) duration.get("text");
        int etaMinutes = parseEtaToMinutes(eta);

        if (km == 0.0) {
            log.warn("⚠️ Google Maps returned 0 km despite distinct locations. Fallback: 0.5 km");
            km = 0.5;
        }

        log.info("📍 Client → Restaurant distance: {} km (ETA: {}) (etaMinutes: {})", km, eta, etaMinutes);
        return new DistanceResult(km, eta, etaMinutes);
    }

    private int parseEtaToMinutes(String eta) {
        if (eta == null || eta.isBlank()) {
            return -1;
        }

        eta = eta.toLowerCase();
        int minutes = 0;

        if (eta.contains("hour")) {
            String[] parts = eta.split(" ");
            for (int i = 0; i < parts.length; i++) {
                if (parts[i].contains("hour") && i > 0) {
                    try {
                        minutes += Integer.parseInt(parts[i - 1]) * 60;
                    } catch (NumberFormatException ignored) {}
                } else if (parts[i].contains("min") && i > 0) {
                    try {
                        minutes += Integer.parseInt(parts[i - 1]);
                    } catch (NumberFormatException ignored) {}
                }
            }
        } else if (eta.contains("min")) {
            try {
                minutes += Integer.parseInt(eta.replaceAll("[^0-9]", ""));
            } catch (NumberFormatException ignored) {}
        }

        return minutes;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> castToListOfMaps(Object obj) {
        if (obj instanceof List<?>) {
            return (List<Map<String, Object>>) obj;
        }
        return List.of();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> castToMap(Object obj) {
        if (obj instanceof Map<?, ?>) {
            return (Map<String, Object>) obj;
        }
        return null;
    }
}
