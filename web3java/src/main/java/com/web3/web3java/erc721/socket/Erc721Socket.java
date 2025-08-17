package com.web3.web3java.erc721.socket;

import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class Erc721Socket  extends TextWebSocketHandler {
    // 线程安全的会话集合
    private static final Set<WebSocketSession> sessions =
            Collections.newSetFromMap(new ConcurrentHashMap<>());
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        System.out.println("新连接建立: " + session.getId());
        // 获取完整查询字符串（?后面的部分）
        String query = session.getUri().getQuery();
        System.out.println("查询参数: " + query);

        // 解析参数（示例：name=value&foo=bar 格式）
        Map<String, String> params = Arrays.stream(query.split("&"))
                .map(p -> p.split("="))
                .collect(Collectors.toMap(
                        arr -> arr[0],
                        arr -> arr.length > 1 ? arr[1] : ""
                ));

        String address = params.get("address");

        session.sendMessage(new TextMessage(address+"地址成功连接上webSocket服务器"));
        sessions.add(session);
        session.sendMessage(new TextMessage("已连接ERC721服务（当前连接数: " + sessions.size() + "）"));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        System.out.println("收到消息: " + message.getPayload());
        session.sendMessage(new TextMessage("服务器收到: " + message.getPayload()));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {

        sessions.remove(session);
        System.out.println("连接关闭: " + session.getId());

    }

    /**
     * 广播消息给所有客户端
     */
    public static void broadcast(String message) {
        sessions.forEach(session -> {
            try {
                if (session.isOpen()) {
                    session.sendMessage(new TextMessage(message));
                }
            } catch (IOException e) {
                System.err.println("广播失败[会话ID: " + session.getId() + "]: " + e.getMessage());
            }
        });
    }


}
