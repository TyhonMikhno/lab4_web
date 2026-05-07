package org.example.lab2.websocket;

import org.example.lab2.validateToken;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.BinaryWebSocketHandler;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class CryptoWebSocketHandler extends BinaryWebSocketHandler {

    private final Map<String, List<WebSocketSession>> subscriptions =
            new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session)
            throws Exception {

        String query = session.getUri().getQuery();

        if (query == null || !query.startsWith("token=")) {
            session.close();
            return;
        }

        String token = query.substring(6);

        try {

            validateToken.validateToken(token);

            System.out.println("Authenticated");

        } catch (Exception e) {

            System.out.println("Invalid token");

            session.close();
        }
    }

    @Override
    protected void handleTextMessage(
            WebSocketSession session,
            TextMessage message
    ) {

        String symbol =
                message.getPayload().toUpperCase();

        subscriptions
                .computeIfAbsent(
                        symbol,
                        k -> new ArrayList<>()
                )
                .add(session);

        System.out.println(
                "Subscribed to " + symbol
        );
    }

    public void broadcast(
            String symbol,
            byte[] protobufData
    ) throws Exception {

        List<WebSocketSession> sessions =
                subscriptions.get(symbol);

        if (sessions == null) return;

        for (WebSocketSession session : sessions) {

            if (session.isOpen()) {

                session.sendMessage(
                        new BinaryMessage(protobufData)
                );
            }
        }
    }
}