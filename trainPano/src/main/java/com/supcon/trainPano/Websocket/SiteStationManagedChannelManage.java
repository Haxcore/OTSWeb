package com.supcon.trainPano.Websocket;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import com.supcon.commonResource.LangHelper;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

public class SiteStationManagedChannelManage {
    /**
     * 保存连接 session 的地方
     */
    private static ConcurrentHashMap<String, ManagedChannel> SESSION_POOL = new ConcurrentHashMap<>();

    /**
     * 添加 session
     *
     * @param key
     */
    public static void add(String key, ManagedChannel session) {
        // 添加 session
        SESSION_POOL.put(key, session);
    }

    /**
     * 删除 session,会返回删除的 session
     *
     * @param key
     * @return
     */
    public static ManagedChannel remove(String key) {
        // 删除 session
        return SESSION_POOL.remove(key);
    }

    /**
     * 删除并同步关闭连接
     *
     * @param key
     */
    public static void removeAndClose(String key) {
    	ManagedChannel session = remove(key);
        if (session != null) {
            try {
                // 关闭连接
            	session.shutdownNow();
            } catch (Exception e) {
                // todo: 关闭出现异常处理
                e.printStackTrace();
            }
        }
    }

    /**
     * 获得 session
     *
     * @param key
     * @return
     */
    public static ManagedChannel get(String key) {
        // 获得 session
        return SESSION_POOL.get(key);
    }
    
    public static int getCount() {
    	return SESSION_POOL.size();
    }
    
    public static ManagedChannel createManagedChannel(String ip,int port, String sessionId) {
    	ManagedChannel channel=null;	
    	if(get(sessionId)==null||get(sessionId).isShutdown()) {
    		
    		channel = ManagedChannelBuilder.forAddress(ip,port)
    			    .usePlaintext()
    			    .build();
    		add(sessionId,channel);
    	}else {
    		channel=get(sessionId);
    	}
		return channel;
    }
}
