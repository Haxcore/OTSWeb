package com.supcon.mainFrame.webserver;
import java.io.IOException;
import java.util.concurrent.CopyOnWriteArraySet;

import javax.websocket.OnClose;
import javax.websocket.OnError;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.supcon.commonResource.LangHelper;


/**
 * @author liyiwei
 * 用uuid登录websocket作为唯一标识
 */
//@ServerEndpoint("/otsSocket/{sid}")
@Component
public class WebSocketServer {
	
    //静态变量，用来记录当前在线连接数。应该把它设计成线程安全的。
    private static int onlineCount = 0;
    //concurrent包的线程安全Set，用来存放每个客户端对应的MyWebSocket对象。
    private static CopyOnWriteArraySet<WebSocketServer> webSocketSet = new CopyOnWriteArraySet<WebSocketServer>();

    //与某个客户端的连接会话，需要通过它来给客户端发送数据
    private Session session;

    //接收sid
    private String sid="";
    /**
     * 连接建立成功调用的方法*/
    @OnOpen
    public void onOpen(Session session,@PathParam("sid") String sid) {
        this.session = session;
        webSocketSet.add(this);     //加入set中
        addOnlineCount();           //在线 数加1
        System.out.println(""+LangHelper.getMessage("auto_1363")+":"+sid+","+LangHelper.getMessage("auto_1364")+"" + getOnlineCount());
        this.sid=sid;
        try {
        	 sendMessage(""+LangHelper.getMessage("auto_1365")+"");
        } catch (IOException e) {
        	System.out.println("websocket IO"+LangHelper.getMessage("auto_1366")+"");
        }
    }

    /**
     * 连接关闭调用的方法
     */
    @OnClose
    public void onClose() {
        webSocketSet.remove(this);  //从set中删除
        subOnlineCount();           //在线数减1
        System.out.println(""+LangHelper.getMessage("auto_1367")+"" + getOnlineCount());
    }

    /**
     * 收到客户端消息后调用的方法
     * 多人联机
     * @param message 客户端发送过来的消息*/
    @OnMessage
    public void onMessage(String message, Session session) {
    	System.out.println(""+LangHelper.getMessage("auto_1368")+""+sid+""+LangHelper.getMessage("auto_1369")+":"+message);
        //群发消息
        for (WebSocketServer item : webSocketSet) {
            try {
                item.sendMessage(message);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

	/**
	 * 
	 * @param session
	 * @param error
	 */
    @OnError
    public void onError(Session session, Throwable error) {
    	System.out.println(""+LangHelper.getMessage("auto_1370")+"");
        error.printStackTrace();
    }
	/**
	 * 实现服务器主动推送
	 */
    public void sendMessage(String message) throws IOException {
    	//推送从OTS服务器返回的数据到前端页面
    	System.out.println("fuckingBitch");
        this.session.getBasicRemote().sendText(message);
    }
    /**
     * 服务器循环读取OTS服务器数据 推送给web客户端 
     * @param fixedRate=1000*1 每秒推送一次
     * @throws IOException
     */
    static int i=0;
    @Scheduled(fixedRate = 1000*2)
    public void sendMessageScheduled() throws IOException {
    	//从OTS服务器获取数据
    	//将数据处理推送给web客户端
    	boolean isConnection=false;
    	i++;
    	if(isConnection) {
            for (WebSocketServer item : webSocketSet) {
                try {
                    item.sendMessage(""); 
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
    	}

    }
    

    /**
     * 群发自定义消息
     * */
    public static void sendInfo(String message) throws IOException {
    	System.out.println(""+LangHelper.getMessage("auto_1371")+":"+message);
        /*for (WebSocketServer item : webSocketSet) {
            try {
            	//这里可以设定只推送给这个sid的，为null则全部推送
            	if(sid==null) {
            		item.sendMessage(message);
            	}else if(item.sid.equals(sid)){
            		item.sendMessage(message);
            	}
            } catch (IOException e) {
                continue;
            }
        }*/
    }

    public static synchronized int getOnlineCount() {
        return onlineCount;
    }

    public static synchronized void addOnlineCount() {
        WebSocketServer.onlineCount++;
    }

    public static synchronized void subOnlineCount() {
        WebSocketServer.onlineCount--;
    }
}