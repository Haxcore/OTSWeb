package com.supcon.trainPano.Websocket;

import com.supcon.commonResource.LangHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import com.alibaba.fastjson.JSONObject;
import com.supcon.trainPano.Service.PanoStationService;

import io.grpc.ManagedChannel;



@Component
public class SiteStationHandler extends TextWebSocketHandler {

	public static final Logger log = LoggerFactory.getLogger(SiteStationHandler.class);
	
	@Autowired
	public PanoStationService stationService;
	
	public enum oper_type{
		subscribe,
		unsubscribe,
		push,
		remove,
		start
	}
	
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
        	SiteStationWsSessionManager.add(sessionId.toString(), session);
        } else {
            throw new RuntimeException(LangHelper.getMessage("x_0172") + "!");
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
        if(SiteStationWsSessionManager.get(sessionId)==null) {
        	SiteStationWsSessionManager.add(sessionId, session);
        }
        String remoteIp=session.getRemoteAddress().getHostString();
        log.info(LangHelper.getMessage("x_0173") + " " + sessionId + " " + LangHelper.getMessage("x_0174") + " " + payload);
    	try {
    		JSONObject mes=JSONObject.parseObject(payload);
    		
    		int type= mes.getIntValue("type");
    		
    		mes.put("ip", remoteIp);
    		
    		mes.put("id", sessionId);
    	
    		WebSocketSession forsession=SiteStationWsSessionManager.get(sessionId);
    		
    		//网页客户端不存在返回
    		if(forsession==null) {
    			return;
    		}
    		switch (type) {
    		
				case 0:
					//订阅位号
					ManagedChannel m0=SiteStationManagedChannelManage.createManagedChannel(remoteIp, 33333,sessionId);

					stationService.executeRPCSubscribeTagList(mes,m0);

					//加入连接池	
					break;
				case 1:
					//订阅位号列表
					ManagedChannel m1=SiteStationManagedChannelManage.createManagedChannel(remoteIp, 33333,sessionId);
					
					stationService.executeRPCSubscribe(mes,m1);
						
					break;
				default:
					break;
			}
    		//转发命令到远程
    		//forsession.sendMessage(new TextMessage(mes.toJSONString()));
	        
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
        	SiteStationWsSessionManager.remove(sessionId.toString());
        	//移除RPC 位号连接
        	SiteStationManagedChannelManage.removeAndClose(sessionId.toString());
        }
    }

    
}

