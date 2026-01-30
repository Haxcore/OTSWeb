package com.supcon.trainWeb.Websocket;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.LangHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.net.InetAddress;


@Component
public class HttpAuthHandler extends TextWebSocketHandler {

	public static final Logger log = LoggerFactory.getLogger(HttpAuthHandler.class);
	public static String webClient="webClient";
	public static String localClient="localClient";
	public static String StudentStation="StudentStation";
	public static String downloadOTS="downloadOTS";//下载OTS软件
	public static String downloadOTSConfiguration="downloadOTSConfiguration";//下载组态
	public static String openClient="openClient";//打开学员站命令
	public static String backLocalInfo="backLocalInfo";//学员站登录回调信息
	public static String detectOTSConfiguration="detectOTSConfiguration";//组态信息检测
	
    /**
     * socket 建立成功事件
     *
     * @param session
     * @throws Exception
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Object sessionId = session.getAttributes().get("session_id");
        if (sessionId != null) {
            // 用户连接成功，放入在线用户缓存
            WsSessionManager.getInstance().add(sessionId.toString(), session);
        } else {
            throw new RuntimeException(LangHelper.getMessage("x_0172"));
        }
    }

    /**
     * 接收消息事件
     *
     * @param session
     * @param message
     * @throws Exception
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        // 获得客户端传来的消息
    	String payload = message.getPayload();
        String sessionId = session.getAttributes().get("session_id").toString();
        if(WsSessionManager.getInstance().get(sessionId)==null) {
        	WsSessionManager.getInstance().add(sessionId, session);
        }
        log.info(LangHelper.getMessage("x_0173") + " " + sessionId + " " + LangHelper.getMessage("x_0174") + " " + payload);
    	try {
    		
    		JSONObject mes=JSONObject.parseObject(payload);
    		
    		String type=mes.getString("type");
    		String host=mes.getString("host");
    		
    		String localServerSerssionId="";
    		
    		//判断是webClient还是localClient
    		if(host.equals(localClient)) {
    			
    			localServerSerssionId=sessionId.replace(host,webClient);
    		}else {
    			
    			localServerSerssionId=sessionId.replace(host,localClient);
    		}
    		WebSocketSession forsession=WsSessionManager.getInstance().get(localServerSerssionId);
    		
    		//网页客户端不存在返回
    		if(forsession==null) {
    			return;
    		}
    		
    		//实现三个方法，下载组态，下载软件，打开软件
    		if(type.equals(downloadOTS)) {
    			//发送下载软件命令
    		}
    		else if(type.equals(downloadOTSConfiguration)) {
    			//发送下载组态命令，发送命令远程客户端进行主动模式FTP下载
    		}
    		else if(type.equals(openClient)) {
    			
    			//发送服务器地址
    			InetAddress localhost = InetAddress.getLocalHost();
    			String ipAddress = localhost.getHostAddress();
    			mes.put("serverIp", ipAddress);
    		}
    		else if(type.equals(detectOTSConfiguration)) {
    			
    			System.out.println("");
    		}
    		//转发命令到远程
    		forsession.sendMessage(new TextMessage(mes.toJSONString()));
	        
		} catch (Exception e) {
			log.error(e.getMessage());
		}
    }

    /**
     * socket 断开连接时
     *
     * @param session
     * @param status
     * @throws Exception
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Object sessionId = session.getAttributes().get("session_id");
        if (sessionId != null) {
            // 用户退出，移除缓存
            WsSessionManager.getInstance().remove(sessionId.toString());
        }
    }

    
}

