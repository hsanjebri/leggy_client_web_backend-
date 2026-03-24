package ordering.adapters.rest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ordering.domain.model.Order;
import ordering.domain.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/notifications")
public class NotificationRedisController {

    private final StringRedisTemplate redisTemplate;
    private final OrderRepository orderRepository;

    public NotificationRedisController(@Qualifier("countRedisTemplate") StringRedisTemplate redisTemplate,
                                       OrderRepository orderRepository) {
        this.redisTemplate = redisTemplate;
        this.orderRepository = orderRepository;
    }

    @GetMapping("/{scope}/{targetId}")
    public ResponseEntity<List<Map<String, Object>>> getNotifications(
            @PathVariable String scope,
            @PathVariable String targetId
    ) {
        try {
            String pattern = String.format("notif:%s:%s:order:*", scope, targetId);
            Set<String> keys = redisTemplate.keys(pattern);

            if (keys == null || keys.isEmpty()) {
                return ResponseEntity.noContent().build();
            }

            List<Map<String, Object>> enrichedNotifications = keys.stream()
                    .map(key -> {
                        String message = redisTemplate.opsForValue().get(key);
                        String orderId = key.substring(key.lastIndexOf(":") + 1);

                        Optional<Order> orderOpt = orderRepository.findById(orderId);
                        if (orderOpt.isPresent()) {
                            Map<String, Object> result = new HashMap<>();
                            result.put("order", orderOpt.get());
                            result.put("message", message);
                            return result;
                        } else {
                            log.warn("❗ Order {} not found in DB, skipping...", orderId);
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(enrichedNotifications);
        } catch (Exception e) {
            log.error("❌ Failed to fetch full order notifications for {} {}: {}", scope, targetId, e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
}
