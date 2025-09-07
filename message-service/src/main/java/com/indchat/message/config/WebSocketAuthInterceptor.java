package com.indchat.message.config;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

public class WebSocketAuthInterceptor implements HandshakeInterceptor {

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {

        // Extract userId from query parameter
        String query = request.getURI().getQuery();
        if (query != null) {
            String[] params = query.split("&");
            for (String param : params) {
                String[] keyValue = param.split("=");
                if (keyValue.length == 2 && "userId".equals(keyValue[0])) {
                    attributes.put("userId", keyValue[1]);
                    return true;
                }
            }
        }

        // Extract userId from headers as fallback
        String userIdHeader = request.getHeaders().getFirst("X-User-Id");
        if (userIdHeader != null) {
            attributes.put("userId", userIdHeader);
            return true;
        }

        // For development/testing purposes, allow connections without userId
        // In production, you might want to return false to reject unauthorized connections
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        // No action needed after handshake
    }
}
