    package user.adapters.rest;

    import lombok.extern.slf4j.Slf4j;
    import org.slf4j.Logger;
    import org.slf4j.LoggerFactory;
    import org.springframework.beans.factory.annotation.Qualifier;
    import org.springframework.data.redis.core.RedisTemplate;
    import org.springframework.messaging.handler.annotation.MessageMapping;
    import org.springframework.messaging.handler.annotation.Payload;
    import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
    import org.springframework.messaging.simp.SimpMessagingTemplate;
    import org.springframework.stereotype.Controller;
    import org.springframework.util.StringUtils;
    import shared.config.security.JwtUtil;
    import user.domain.value.LivreurLocationDTO;
    import java.time.Duration;
    import java.util.Set;

    @Slf4j
    @Controller
    public class LivreurWebSocketController {

        private static final Logger logger = LoggerFactory.getLogger(LivreurWebSocketController.class);

        private final RedisTemplate<String, String> redisTemplate;
        private final SimpMessagingTemplate messagingTemplate;
        private final JwtUtil jwtUtil;

        public LivreurWebSocketController(
                @Qualifier("connectedRedisTemplate") RedisTemplate<String, String> redisTemplate,
                SimpMessagingTemplate messagingTemplate,
                JwtUtil jwtUtil
        ) {
            this.redisTemplate = redisTemplate;
            this.messagingTemplate = messagingTemplate;
            this.jwtUtil = jwtUtil;
        }
        @MessageMapping("/livreur/update-location")
        public void handleLivreurLocationUpdate(
                @Payload LivreurLocationDTO message,
                SimpMessageHeaderAccessor headerAccessor
        ) {
            String token = (String) headerAccessor.getSessionAttributes().get("jwt");
            if (token == null) {
                logger.warn("❌ JWT manquant dans session WebSocket (livreur)");
                return;
            }

            String livreurId;
            try {
                livreurId = jwtUtil.extractUserIdFromAccessToken(token);
            } catch (Exception e) {
                logger.error("❌ Erreur JWT (livreur): {}", e.getMessage());
                return;
            }

            if (!StringUtils.hasText(livreurId)) {
                logger.warn("⚠️ livreurId vide");
                return;
            }

            String latitude = StringUtils.trimWhitespace(message.getLatitude());
            String longitude = StringUtils.trimWhitespace(message.getLongitude());

            if (!StringUtils.hasText(latitude) || !StringUtils.hasText(longitude)) {
                logger.warn("⚠️ Coordonnées invalides pour livreur {}", livreurId);
                return;
            }

            logger.info("📍 [livreur:{}] → {},{}", livreurId, latitude, longitude);

            try {
                String redisKey = String.format("livreur:%s:location", livreurId);
                redisTemplate.opsForValue().set(redisKey, latitude + "," + longitude, Duration.ofMinutes(10));

                LivreurLocationDTO broadcastMessage = new LivreurLocationDTO(livreurId, latitude, longitude, null);

                // 🔵 Envoi standard pour debug ou tracking par livreurId
                messagingTemplate.convertAndSend("/topic/livreurs/" + livreurId + "/location", broadcastMessage);

                // 🔁 Récupérer toutes les commandes en cours associées à ce livreur
                Set<String> keys = redisTemplate.keys("order:*:livreur");
                if (keys != null) {
                    for (String key : keys) {
                        String assignedLivreurId = redisTemplate.opsForValue().get(key);
                        if (livreurId.equals(assignedLivreurId)) {
                            String orderId = key.split(":")[1]; // key: order:{orderId}:livreur
                            messagingTemplate.convertAndSend("/topic/orders/" + orderId + "/location", broadcastMessage);
                            logger.info("📦 [order:{}] ← position de livreur: {}", orderId, livreurId);
                        }
                    }
                }

            } catch (Exception e) {
                logger.error("❌ Redis fail (livreur:{}): {}", livreurId, e.getMessage());
            }
        }
    }


