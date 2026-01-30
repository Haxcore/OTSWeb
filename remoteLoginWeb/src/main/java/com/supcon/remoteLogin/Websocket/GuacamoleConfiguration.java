package com.supcon.remoteLogin.Websocket;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

@Configuration
public class GuacamoleConfiguration {

    @Bean
    public GuacamoleWebSocketTunnel guacamoleWebSocketTunnel() {
        return new GuacamoleWebSocketTunnel();
    }

    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }
}
