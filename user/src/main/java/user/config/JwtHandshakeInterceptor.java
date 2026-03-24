package user.config;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import user.infrastructure.security.JwtUtilImpl;

import java.net.URI;
import java.util.List;
import java.util.Map;

public class JwtHandshakeInterceptor implements HandshakeInterceptor {

    private final JwtUtilImpl jwtUtil;

    public JwtHandshakeInterceptor(JwtUtilImpl jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean beforeHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes) throws Exception {

        String token = getToken(request);

        if (token != null && jwtUtil.validateAccessToken(token)) {
            String userId = jwtUtil.extractUserIdFromAccessToken(token);
            String role = jwtUtil.extractRole(token); // Make sure role is normalized (e.g., "client")

            attributes.put("userId", userId);
            attributes.put("role", role);
        }

        return true; // Proceed regardless of token validation (you can change this if needed)
    }

    @Override
    public void afterHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Exception exception) {
        // Optional: no operation after handshake
    }

    private String getToken(ServerHttpRequest request) {
        // 1. From Authorization header
        List<String> authHeaders = request.getHeaders().get("Authorization");
        if (authHeaders != null && !authHeaders.isEmpty()) {
            String header = authHeaders.get(0);
            if (header.startsWith("Bearer ")) {
                return header.substring(7);
            }
        }

        // 2. From query parameters (e.g., ws://.../ws?token=xyz)
        URI uri = request.getURI();
        String query = uri.getQuery();
        if (query != null) {
            for (String param : query.split("&")) {
                if (param.startsWith("token=")) {
                    return param.substring(6);
                }
            }
        }

        return null;
    }
}
