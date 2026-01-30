package com.supcon.trainWeb.Websocket;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.util.MQSender;
import com.supcon.trainWeb.Entity.WebSocketResultMsg;
import com.supcon.trainWeb.Entity.enumClass.WSMsgResult_enum;
import com.supcon.trainWeb.Entity.enumClass.WSMsgType_enum;
import com.supcon.trainWeb.JobTaskReceiver.MatchPracticeMessageReceiver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.HashMap;
import java.util.Map;


/*
 * 
 * 题库中心多人PK的websocket服务处理类
 * */
@Component
public class QRHttpAuthHandler extends TextWebSocketHandler {

	public static final Logger log = LoggerFactory.getLogger(QRHttpAuthHandler.class);
	
	@Autowired
	private BaseDaoNoGenericsImp dao;
	
	@Autowired
	private MQSender mQSender;
	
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
        if(WsSessionManager.getInstance().get(sessionId)==null) {
        	WsSessionManager.getInstance().add(sessionId, session);
        }
		log.info(LangHelper.getMessage("x_0173") + " " + sessionId + " " + LangHelper.getMessage("x_0174") + " " + payload);
    	try {
    		
    		JSONObject mes=JSONObject.parseObject(payload);
    		String type=mes.getString("type");    		
    		 
    		WebSocketSession forsession=WsSessionManager.getInstance().get(sessionId);
    		//网页客户端不存在返回
    		if(forsession==null) {
    			return;
    		}
    		//进入房间，自动分配，四人一组
    		if(type.equals(WSMsgType_enum.pong.toString())) {
    			
    			JSONObject param = new JSONObject();
    			param.put("data", "true");
    			WebSocketResultMsg msg = new WebSocketResultMsg(WSMsgType_enum.pong,WSMsgResult_enum.success,param);
    			if(forsession != null || !forsession.isOpen()){
    				forsession.sendMessage(new TextMessage(msg.toString()));
    			}
    			
    		}else if(type.equals(WSMsgType_enum.enter_room.toString())) {//进入房间，自动分配，四人一组
    			
     			Map<String, Object > data = new HashMap<String, Object>();
    			Map<String, String[] > dataParam= new HashMap<String, String[] >();
    			String userid = mes.getString("userid") ;
    			String qrid = mes.getString("qrid") ;
    			dataParam.put("type", new String[]{WSMsgType_enum.enter_room.toString()});
    			dataParam.put("session_id", new String[]{sessionId});
    			dataParam.put("userid", new String[]{userid});
    			dataParam.put("qrid", new String[]{qrid});    			
    		    data.put("data", dataParam);
    		    //数据库操作消息队列中进行处理
    			this.getmQSender().send(MatchPracticeMessageReceiver.matchPracticeMessageReceiverMsg, "sim", data );
     			
     		}else 	if(type.equals(WSMsgType_enum.submit_question.toString())) {
 
     			Map<String, Object > data = new HashMap<String, Object>();
    			Map<String, String[] > dataParam= new HashMap<String, String[] >();
    			String id = mes.getString("id") ;//题库id
    			String qid = mes.getString("qid") ;//题目
    			String answerData = mes.getString("data") ;//答题信息
    			String roomid = mes.getString("roomid") ;//房间id
    			dataParam.put("type", new String[]{WSMsgType_enum.submit_question.toString()});
    			dataParam.put("session_id", new String[]{sessionId});
    			dataParam.put("id", new String[]{id});
    			dataParam.put("qid", new String[]{qid});    
    			dataParam.put("data", new String[]{answerData});
    			dataParam.put("roomid", new String[]{roomid});
    			
    		    data.put("data", dataParam);
    		    //数据库操作消息队列中进行处理
    			this.getmQSender().send(MatchPracticeMessageReceiver.matchPracticeMessageReceiverMsg, "sim", data );
     		
    		}else if(type.equals(WSMsgType_enum.time_out.toString())) {
    			//答题时间到
    			Map<String, Object > data = new HashMap<String, Object>();
    			Map<String, String[] > dataParam= new HashMap<String, String[] >();
    		
    			String roomid = mes.getString("roomid") ;//房间id
    			dataParam.put("type", new String[]{WSMsgType_enum.time_out.toString()});
    			dataParam.put("session_id", new String[]{sessionId});
    			dataParam.put("roomid", new String[]{roomid});
    		    data.put("data", dataParam);
    		    //数据库操作消息队列中进行处理
    			this.getmQSender().send(MatchPracticeMessageReceiver.matchPracticeMessageReceiverMsg, "sim", data );
    		}else if(type.equals(WSMsgType_enum.exit_room.toString())) {//离开房间
    			
     			Map<String, Object > data = new HashMap<String, Object>();
    			Map<String, String[] > dataParam= new HashMap<String, String[] >();
    			String userid = mes.getString("userid") ;
    			String roomid = mes.getString("roomid") ;
    			dataParam.put("type", new String[]{WSMsgType_enum.exit_room.toString()});
    			dataParam.put("session_id", new String[]{sessionId});
    			dataParam.put("userid", new String[]{userid});
    			dataParam.put("roomid", new String[]{roomid});    			
    		    data.put("data", dataParam);
    		    //数据库操作消息队列中进行处理
    			this.getmQSender().send(MatchPracticeMessageReceiver.matchPracticeMessageReceiverMsg, "sim", data );
     			
     		}
	        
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

        	Map<String, Object > data = new HashMap<String, Object>();
			Map<String, String[] > dataParam= new HashMap<String, String[] >();
 			dataParam.put("type", new String[]{WSMsgType_enum.session_out.toString()});
			dataParam.put("session_id", new String[]{(String) sessionId});
 		    data.put("data", dataParam);
		    //数据库操作消息队列中进行处理
			this.getmQSender().send(MatchPracticeMessageReceiver.matchPracticeMessageReceiverMsg, "sim", data );
			
        	 // 用户退出，移除缓存 
            WsSessionManager.getInstance().remove(sessionId.toString());
        }
    }
   
    public MQSender getmQSender(){
    	return mQSender;
    }
    
}

