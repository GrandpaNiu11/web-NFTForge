package com.web3.web3java.erc721.config;

import com.web3.web3java.erc721.socket.Erc721Socket;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(new Erc721Socket(), "/wsErc721")
                .setAllowedOrigins("*"); // 允许所有来源，生产环境需指定域名
    }

}
