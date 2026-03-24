package user.domain.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import shared.config.security.JwtUtil;
import user.domain.value.LivreurLocationDTO;

@Component
public class LivreurPresenceTracker {

    private static final Logger logger = LoggerFactory.getLogger(LivreurPresenceTracker.class);
    private static final String LIVREUR_SET = "connected_livreurs";
    private static final String LIVREUR_STATUS_PREFIX = "livreur:";
    private static final String LIVREUR_LOCATION_SUFFIX = ":location";
    private static final String LIVREUR_STATUS_SUFFIX = ":status";

    private final RedisTemplate<String, String> redisTemplate;
    private final SimpMessagingTemplate messagingTemplate;
    private final JwtUtil jwtUtil;

    public LivreurPresenceTracker(
            @Qualifier("connectedRedisTemplate") RedisTemplate<String, String> redisTemplate,
            SimpMessagingTemplate messagingTemplate,
            JwtUtil jwtUtil
    ) {
        this.redisTemplate = redisTemplate;
        this.messagingTemplate = messagingTemplate;
        this.jwtUtil = jwtUtil;
    }

    @EventListener
    public void handleConnect(SessionConnectEvent event) {
        StompHeaderAccessor sha = StompHeaderAccessor.wrap(event.getMessage());

        if (sha.getCommand() != StompCommand.CONNECT) return;

        String authHeader = sha.getFirstNativeHeader("Authorization");
        String livreurId = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                livreurId = jwtUtil.extractUserIdFromAccessToken(token);
                sha.getSessionAttributes().put("jwt", token);
                logger.info("🔐 Livreur authentifié via JWT: {}", livreurId);
            } catch (Exception e) {
                logger.error("❌ Échec de l'extraction du livreurId depuis le token", e);
                return;
            }
        } else {
            // Pas de token : essaie de récupérer directement l'idLivreur
            livreurId = sha.getFirstNativeHeader("livreurId");
            if (livreurId == null || livreurId.isBlank()) {
                logger.warn("❌ Aucun Authorization ou livreurId fourni dans la connexion WebSocket");
                return;
            }
            logger.info("🟡 Connexion sans token pour le livreur {}", livreurId);
        }

        // Enregistrer la présence
        redisTemplate.opsForSet().add(LIVREUR_SET, livreurId);
        redisTemplate.opsForValue().set(LIVREUR_STATUS_PREFIX + livreurId + LIVREUR_STATUS_SUFFIX, "FREE");
        logger.info("✅ Livreur connecté: {}", livreurId);

        // Gestion de la localisation
        String latitude = sha.getFirstNativeHeader("latitude");
        String longitude = sha.getFirstNativeHeader("longitude");

        if (latitude != null && longitude != null) {
            String locationKey = LIVREUR_STATUS_PREFIX + livreurId + LIVREUR_LOCATION_SUFFIX;
            String newLocation = latitude + "," + longitude;
            String previousLocation = redisTemplate.opsForValue().get(locationKey);

            if (previousLocation == null || !previousLocation.equals(newLocation)) {
                redisTemplate.opsForValue().set(locationKey, newLocation);
                logger.info("📍 Nouvelle position pour le livreur {} → {}", livreurId, newLocation);

                messagingTemplate.convertAndSend(
                        "/topic/livreurs/connected",
                        new LivreurLocationDTO(livreurId, latitude, longitude)
                );
            } else {
                logger.info("🔁 Position inchangée pour le livreur {} → {}", livreurId, newLocation);
            }
        } else {
            logger.warn("⚠️ Latitude/Longitude non fournie pour le livreur {}", livreurId);
        }
    }

    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event) {
        logger.info("🔌 Déconnexion détectée (non traitée pour l’instant).");
    }
}
