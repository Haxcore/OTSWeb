package com.supcon.trainWeb.Websocket;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;


@Configuration
@EnableWebSocket
public class WebsocketConfig implements WebSocketConfigurer {
    
    @Autowired
    private HttpAuthHandler httpAuthHandler;
    @Autowired
    private OTSInterceptor myInterceptor;
    
    @Autowired
    private QRHttpAuthHandler qrHttpAuthHandler;
    
    @Autowired
    private QRHttpInterceptor qrHttpInterceptor;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        
    	registry.addHandler(httpAuthHandler, "/OTS")
                .addInterceptors(myInterceptor)
                .setAllowedOrigins("*");
    	
    	registry.addHandler(qrHttpAuthHandler, "/webQuesResposityPK")
        .addInterceptors(qrHttpInterceptor)
        .setAllowedOrigins("*");
    	
    }

}