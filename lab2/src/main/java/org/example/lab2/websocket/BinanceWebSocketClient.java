package org.example.lab2.websocket;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import crypto.Price;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.springframework.stereotype.Component;

import java.net.URI;

@Component
public class BinanceWebSocketClient {

    private final CryptoWebSocketHandler handler;

    public BinanceWebSocketClient(
            CryptoWebSocketHandler handler
    ) {

        this.handler = handler;

        connect();
    }

    public void connect() {

        WebSocketClient client =
                new WebSocketClient(
                        URI.create(
                                "wss://stream.binance.com:9443/stream?streams=btcusdt@trade/ethusdt@trade/solusdt@trade"
                        )
                ) {

                    @Override
                    public void onOpen(
                            ServerHandshake handshakedata
                    ) {

                        System.out.println(
                                "Connected to Binance"
                        );
                    }

                    @Override
                    public void onMessage(String message) {

                        try {

                            ObjectMapper mapper =
                                    new ObjectMapper();

                            JsonNode json =
                                    mapper.readTree(message);

                            JsonNode data =
                                    json.get("data");

                            String symbol =
                                    data.get("s").asText();

                            double price =
                                    data.get("p").asDouble();

                            Price.PriceUpdate protobuf =
                                    Price.PriceUpdate
                                            .newBuilder()
                                            .setSymbol(symbol)
                                            .setPrice(price)
                                            .setTimestamp(System.currentTimeMillis())
                                            .build();

                            handler.broadcast(
                                    symbol,
                                    protobuf.toByteArray()
                            );

                        } catch (Exception e) {

                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onClose(
                            int code,
                            String reason,
                            boolean remote
                    ) {

                        System.out.println(
                                "Binance disconnected"
                        );
                    }

                    @Override
                    public void onError(Exception ex) {

                        ex.printStackTrace();
                    }
                };

        client.connect();
    }
}