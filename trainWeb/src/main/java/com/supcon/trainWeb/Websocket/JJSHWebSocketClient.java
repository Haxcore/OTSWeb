package com.supcon.trainWeb.Websocket;

import java.net.URI;
import javax.websocket.*;

import org.apache.commons.lang3.StringUtils;

import com.alibaba.fastjson.JSONObject;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;

/**
 * 
 * @author chenzhuo
 *websocket客户端
 */
@ClientEndpoint
public class JJSHWebSocketClient {

	private Session userSession = null;
	private String lastMessage;
    private static ConcurrentHashMap<String, CountDownLatch> latchMap = new ConcurrentHashMap<>();

	
	public JJSHWebSocketClient(URI endpointURI) {
		try {
			WebSocketContainer container = ContainerProvider.getWebSocketContainer();
			container.connectToServer(this, endpointURI);
		} catch (Exception e) {
			System.out.println("Error connecting to WebSocket: " + e.getMessage());
		}
	}
	
	public Session getSession(){
		return this.userSession;
	}
	

	@OnOpen
	public void onOpen(Session userSession) {
		this.userSession = userSession;
	}

	@OnMessage
	public void onMessage(String message) {
		// 处理收到的消息
		System.out.println("Received message: " + message);
		if(StringUtils.isNotBlank(message)){

			String flag = getFlagFromMessage(message); //获取到Flag
			if(flag ==null){
				return ;
			}
	        CountDownLatch latch = latchMap.get(flag);
 			
			this.lastMessage = message; // 保存最后收到的消息
//			if(StringUtils.isNotBlank(message) && message.contains("queryMalfunctionTree") ){
//				
//			}
			if(latch != null){
				latch.countDown();
			}
		}
			
		
	}

	@OnClose
	public void onClose(Session userSession, CloseReason closeReason) {
		this.userSession = null;
	}

	// 发送消息并等待响应
	public String sendMessageAndWait(String message ) {
		if (this.userSession != null) {

			String flag = getFlagFromMessage(message); //获取到Flag
			if(flag ==null){
				return null;
			}
			CountDownLatch latch = new CountDownLatch(1);
			latchMap.put(flag, latch); // 将请求ID和latch关联
			
			this.userSession.getAsyncRemote().sendText(message);		
			
			try {
				latch.await(); // 等待响应
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				latch.countDown(); // 释放等待
			}
			return lastMessage; // 返回最后收到的消息
		}
		return null;
	}
	
	public void closeConnection() {
	    if (this.userSession != null && this.userSession.isOpen()) {
	        try {
	            this.userSession.close(); // 主动关闭连接
	            System.out.println("WebSocket connection closed.");
	        } catch (Exception e) {
	            System.out.println("Error while closing WebSocket: " + e.getMessage());
	        } finally {
	            this.userSession = null; // 清空会话以便再次连接
	        }
	    } else {
	        System.out.println("WebSocket connection is already closed or not open.");
	    }
	}
 
	
	public String getFlagFromMessage(String message){
		JSONObject msgObj = JSONObject.parseObject(message);
		if(msgObj != null ){
			return msgObj.getString("flag") ;
		}
		return null;
	}
	
	
	
}