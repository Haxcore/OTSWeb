package com.supcon.remoteLogin.Websocket;

import org.apache.guacamole.GuacamoleException;
import org.apache.guacamole.net.GuacamoleSocket;
import org.apache.guacamole.net.GuacamoleTunnel;
import org.apache.guacamole.net.InetGuacamoleSocket;
import org.apache.guacamole.net.SimpleGuacamoleTunnel;
import org.apache.guacamole.protocol.ConfiguredGuacamoleSocket;
import org.apache.guacamole.protocol.GuacamoleClientInformation;
import org.apache.guacamole.protocol.GuacamoleConfiguration;
import org.apache.guacamole.websocket.GuacamoleWebSocketTunnelEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//import org.javaboy.vhr.model.Hr;
//import org.javaboy.vhr.model.Worker;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

//@ServerEndpoint(value = "/tunnel/ws", subprotocols = "guacamole")
@Component
public class GuacamoleWebSocketTunnel extends GuacamoleWebSocketTunnelEndpoint {
	
	 private static final Logger logger = LoggerFactory.getLogger(GuacamoleWebSocketTunnel.class);
	 
	 /**
	  *返回给定会话的新隧道。如何创建此隧道
	  *或检索到的是依赖于实现的。
	  *
	  *@param session 与活动WebSocket关联的会话连接。
	  *@param endpointConfig 为处理这个单一的连接而创建的端点。
	  *@return 连接的隧道，如果不存在此类隧道，则为null。
	  *@throws GuacamoleException 如果在检索或者如果对隧道的访问被拒绝。
	  */	                        	
    @Override
    protected GuacamoleTunnel createTunnel(Session session, EndpointConfig endpointConfig) throws GuacamoleException {
    	 Map<String, List<String>> map = session.getRequestParameterMap();
    	 System.out.println(("sessionMap:{}"+map));
//    	 System.out.println("nodeIp: "+ String.valueOf(map.get("nodeIp").get(0)));
    	 
        // 通过前端Vue或者其他前端语言请求后端时动态添加参数可使得下方远程windows服务地址动态注入
//        Integer height = Integer.valueOf(session.getRequestParameterMap().get("height").get(0));
//        Integer width = Integer.valueOf(session.getRequestParameterMap().get("width").get(0));
//        GuacamoleClientInformation information = new GuacamoleClientInformation();
//        information.setOptimalScreenHeight(1080);
//        information.setOptimalScreenWidth(1920);
        //guacamole server地址和端口
        String hostname = "10.10.77.130";
        int port = 4822;
        GuacamoleConfiguration configuration = new GuacamoleConfiguration();
        // 远程windows服务的地址
        configuration.setProtocol("rdp");
        configuration.setParameter("hostname", "10.10.77.204");
        configuration.setParameter("port", "3389");
        configuration.setParameter("username", "user");
        configuration.setParameter("password", "supcondcs");
        configuration.setParameter("ignore-cert", "true");
        configuration.setParameter("color-depth","24");
        configuration.setParameter("enable-wallpaper", "true");
        // 设置超时连接时长为30分钟（单位：毫秒）
        session.setMaxIdleTimeout(30 * 60 * 1000);

        GuacamoleSocket socket = new ConfiguredGuacamoleSocket(
                new InetGuacamoleSocket(hostname, port),
                configuration
                 
        );

        return  new SimpleGuacamoleTunnel(socket);       
     }

    public void onOpen(Session session) {
        // 当客户端连接建立时调用
        System.out.println("WebSocket连接已建立");
    }
    public void onMessage(String message, Session session) {
        // 当接收到客户端消息时调用
        System.out.println("接收到消息：" + message);

        // 在这里根据接收到的消息做出相应的处理逻辑
        String response = "服务器已收到消息：" + message;

        // 发送响应消息给客户端
        try {
            session.getBasicRemote().sendText(response);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public void onClose(Session session){
         //判断当前连接是否还在线
        if (session.isOpen()) {
            try {
                // 关闭连接
                CloseReason closeReason = new CloseReason(CloseReason.CloseCodes.NORMAL_CLOSURE, "进行关闭！");
                session.close(closeReason);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }


    private String getNowTime() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }
}

