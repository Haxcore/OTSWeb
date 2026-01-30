package com.supcon.trainPano.Websocket;

import com.supcon.commonResource.LangHelper;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;
import java.util.UUID;

@Component
public class SiteStaionInterceptor implements HandshakeInterceptor {

    /**
     * 握手前
     */
    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        
    	//获取sessionId传递,由nginx反向代理时可能获取不到真实ip
    	//主机无法直接与客户机通信
        //String sessionId=getRealIp(request);
    	String sessionId=UUID.randomUUID().toString();
        // 放入属性域,session中的Attributes
        attributes.put("session_id", "OTSHost_"+sessionId);
        
        System.out.println(LangHelper.getMessage("auto_2102") + " session_id " + sessionId + " " + LangHelper.getMessage("Handshake successful") + "！");

        return true;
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