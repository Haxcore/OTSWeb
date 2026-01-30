package com.supcon.trainWeb.Websocket;

import com.supcon.commonResource.LangHelper;
import org.apache.logging.log4j.util.Strings;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;
import java.util.UUID;

/*
 * http消息处理拦截器
 * */
@Component
public class QRHttpInterceptor implements HandshakeInterceptor {

    /**
     * 握手前
     */
    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        
    	//获取sessionId传递,由nginx反向代理时可能获取不到真实ip
    	//主机无法直接与客户机通信
    	String requestip=getRealIp(request);
        String sessionId=requestip+"_"+UUID.randomUUID().toString();
        
        if (Strings.isNotBlank(sessionId)) {
            // 放入属性域,session中的Attributes
            attributes.put("session_id", sessionId);
            System.out.println(LangHelper.getMessage("auto_2102") + " session_id " + sessionId + " " + LangHelper.getMessage("x_0170") + "！");
            return true;
        }
        System.out.println(LangHelper.getMessage("x_0271"));
        return false;
    }

    /**
     * 握手后
     */
    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Exception exception) {
        System.out.println(LangHelper.getMessage("x_0171"));
    }
    
    public String getRealIp(ServerHttpRequest request) {
    	
    	if(request.getHeaders().get("x-forwarded-for")==null) {
    		
    		return request.getRemoteAddress().getHostString();
    	}
    	return request.getHeaders().get("x-forwarded-for").toString();
    }

}