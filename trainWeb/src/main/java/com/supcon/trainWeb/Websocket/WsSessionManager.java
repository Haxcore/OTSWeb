package com.supcon.trainWeb.Websocket;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import com.supcon.commonResource.LangHelper;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class WsSessionManager {
    /**
     * 保存连接 session 的地方
     */
    private static ConcurrentHashMap<String, WebSocketSession> SESSION_POOL = new ConcurrentHashMap<>();
    
    private static  WsSessionManager cm = new WsSessionManager();//懒汉模式
    
    private static ReentrantLock lock=new ReentrantLock();//保护cacheMap的锁

    // 构造方法
    private WsSessionManager() {
    }

    public static WsSessionManager getInstance() {
    	return cm;
    }
    
    
    /**
     * 添加 session
     *
     * @param key
     */
    public static void add(String key, WebSocketSession session) {
    	
    	try {
    		lock.lock();
    		 // 添加 session
            SESSION_POOL.put(key, session);
    	} catch (Exception e) {
    		e.printStackTrace();
    	} finally{
    		lock.unlock();
    	}
    }

    /**
     * 删除 session,会返回删除的 session
     *
     * @param key
     * @return
     */
    public static WebSocketSession remove(String key) {
    	try {
    		lock.lock();
    		 // 删除 session
            return SESSION_POOL.remove(key);
    	} catch (Exception e) {
    		e.printStackTrace();
    	} finally{
    		lock.unlock();
    	}
       return null;
    }

    /**
     * 删除并同步关闭连接
     *
     * @param key
     */
    public static void removeAndClose(String key) {
        WebSocketSession session = remove(key);
        if (session != null) {
            try {
                // 关闭连接
                session.close();
            } catch (IOException e) {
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
    public static WebSocketSession get(String key) {
    	try {
    		lock.lock();
    		 // 获得 session
            return SESSION_POOL.get(key);
    	} catch (Exception e) {
    		e.printStackTrace();
    	} finally{
    		lock.unlock();
    	}
    	return null;
    }
    public static int getCount() {
    	return SESSION_POOL.size();
    }

	public static boolean localServerAlive(String remoteAddr) {
		
		String tag=remoteAddr+HttpAuthHandler.localClient;
		if(SESSION_POOL.get(tag)!=null) {
			return true;
		}
		return false;
	}
	
    /**
     * 指定客户端发送自定义消息
     * */
    public static void sendInfo(String sid,String message) throws IOException {
    	System.out.println(""+LangHelper.getMessage("auto_1371")+":"+message);
		String tag=sid+HttpAuthHandler.webClient;
		WebSocketSession session=SESSION_POOL.get(tag);
		if(session !=null) {
			session.sendMessage(new TextMessage(message));		
		}
    }
	
}
