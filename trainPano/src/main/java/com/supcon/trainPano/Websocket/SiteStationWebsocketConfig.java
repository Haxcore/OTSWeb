package com.supcon.trainPano.Websocket;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;


@Configuration
@EnableWebSocket
public class SiteStationWebsocketConfig implements WebSocketConfigurer {
    
    @Autowired
    private SiteStationHandler httpAuthHandler;
    @Autowired
    private SiteStaionInterceptor myInterceptor;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        
    	registry.addHandler(httpAuthHandler, "/SiteStation")
                .addInterceptors(myInterceptor)
                .setAllowedOrigins("*");
    	
    }

}