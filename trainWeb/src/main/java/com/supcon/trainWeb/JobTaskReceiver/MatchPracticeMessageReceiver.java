package com.supcon.trainWeb.JobTaskReceiver;

 
import java.io.IOException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
 
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.amqp.core.Message;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.CustomRequest;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.ParameterRequestWrapper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.CourseTaskBase;
import com.supcon.trainWeb.Entity.MactchPracticeRoom;
import com.supcon.trainWeb.Entity.MatchPractice;
import com.supcon.trainWeb.Entity.MatchPracticeMember;
import com.supcon.trainWeb.Entity.QuestionRepository;
import com.supcon.trainWeb.Entity.WebSocketResultMsg;
import com.supcon.trainWeb.Entity.enumClass.MatchRoomState_Enum;
import com.supcon.trainWeb.Entity.enumClass.WSMsgResult_enum;
import com.supcon.trainWeb.Entity.enumClass.WSMsgType_enum;
import com.supcon.trainWeb.Server.PracticeServer;
import com.supcon.trainWeb.Server.TrainWebServer;
import com.supcon.trainWeb.Websocket.WsSessionManager;

/**
 * pk练习消息队列处理 
 * */
@Component
public class MatchPracticeMessageReceiver {
	

	public static String matchPracticeMessageReceiverMsg = "matchPracticeMessageReceiverMsg";
	
	@Autowired
	private BaseDaoNoGenericsImp dao;
	
	@Autowired
	private PracticeServer practiceServer;
	
	@Autowired
	private RedisStringUtil redisStringUtil;	
	
	public BaseDaoNoGenericsImp getDao() {
		return dao;
	}

	public void setDao(BaseDaoNoGenericsImp dao) {
		this.dao = dao;
	}
	
	
	@RabbitListener( containerFactory="moreConsumerSimpleRabbitListenerContainerFactory" , bindings = @QueueBinding(  value = @Queue(name="matchPracticeMessageReceiverMsg"  , durable = "true", autoDelete = "false"), 
			exchange = @Exchange(value = "matchPracticeMessageReceiverMsg", durable = "true", autoDelete = "false",	type = ExchangeTypes.FANOUT)))
 
	@RabbitHandler
	public void processCourseTask(org.springframework.messaging.Message< Map<String, Object>> paramMap, Message message,  Channel channel ) throws Exception {

		Map<String, String[] > data =  (Map<String, String[] >) paramMap.getPayload().get("data");
		
		String type = CommonHelper.getParam(data,"type")  != null ? CommonHelper.getParam(data,"type") : "";
		String sessionId = CommonHelper.getParam(data,"session_id") ;

		try (Session oSession = getDao().openSession()) {

			Transaction transaction = oSession.beginTransaction();

			//进入房间
			if(type.equals(WSMsgType_enum.enter_room.toString())){
				
				String userid = CommonHelper.getParam(data,"userid") ;
				String qrid = CommonHelper.getParam(data,"qrid") ;
				
				//还需要判断该人员是否已经在PK战
				if( StringUtils.isEmpty(userid) ||   StringUtils.isEmpty(qrid)){
					JSONObject result = new JSONObject();
					result.put("param", "userid or qid is null ");
					WebSocketResultMsg msg = new WebSocketResultMsg(WSMsgType_enum.enter_room,WSMsgResult_enum.Failed,result);
					sendWSMsg(sessionId, msg.toString());
					channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);//可能是传输参数的问题，取消投递
					return;
				}

				Employee employee = dao.findById(oSession,userid, Employee.class);
				QuestionRepository  reposity = dao.findById(oSession,qrid, QuestionRepository.class);

				if( employee == null ||  reposity == null){ 

					JSONObject result = new JSONObject();
					result.put("param", "employee  or reposity  is null ");
					WebSocketResultMsg msg = new WebSocketResultMsg(WSMsgType_enum.enter_room,WSMsgResult_enum.Failed,result);
					sendWSMsg(sessionId, msg.toString());					
					channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);//可能是传输参数的问题，取消投递
					return;
				}

				//查询是否存在空闲状态的PK房间，不存在则创建一个
				MactchPracticeRoom room  = new MactchPracticeRoom().getCurrentRoom(dao,oSession,reposity,employee,sessionId);
				if(room == null){					
					JSONObject result = new JSONObject();
					result.put("param", "size of questions is too small ");
					WebSocketResultMsg msg = new WebSocketResultMsg(WSMsgType_enum.enter_room,WSMsgResult_enum.Failed,result);
					sendWSMsg(sessionId, msg.toString());						
					channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);//可能是传输参数的问题，取消投递
					return;
				}


				//获取到房间，准备开始
				if(room.getMemberSet().size() < GlobalInfo.getMatchPracticeMemberCount()){//未凑齐人数，等待其他人员加入
					JSONObject result = new JSONObject();
					result.put("param", "waiting for others to join");
					WebSocketResultMsg msg = new WebSocketResultMsg(WSMsgType_enum.enter_room,WSMsgResult_enum.Failed,result);
					sendWSMsg(sessionId, msg.toString());	//给当前学员发送消息
					
					updateRoomInfoToMembers(room,WSMsgType_enum.update_room_info);				

				}else if(room.getMemberSet().size()  ==  GlobalInfo.getMatchPracticeMemberCount()){//人数已凑齐，准备答题
					
					room.setState(MatchRoomState_Enum.starting);
					room.setOpenTime(CommonHelper.getNew());
					
					JSONObject result = new JSONObject();
					result.put("data", practiceServer.practiceInfo(room.getQuestionList()));
					JSONObject roomInfo =new JSONObject();
					result.put("roomInfo",roomInfo);
					List<WebSocketSession> wsSessionList = new ArrayList<WebSocketSession>();
					room.getMemberJSON(roomInfo,wsSessionList);

					WebSocketResultMsg msg = new WebSocketResultMsg(WSMsgType_enum.enter_room,WSMsgResult_enum.success,result);
					for(WebSocketSession userSession: wsSessionList){
						sendWSMsg(userSession,msg.toString());
					}
					
				}

			}else 	if(type.equals(WSMsgType_enum.submit_question.toString())){//提交问题
				
				String roomId = CommonHelper.getParam(data,"roomid");
				MactchPracticeRoom room  = dao.findById(oSession, roomId, MactchPracticeRoom.class);
				
 				Map<String, Object> requestMap=new HashMap<String, Object>();
 				requestMap.put("id",  CommonHelper.getParam(data,"id"));//题库id
				requestMap.put("type",  "forMatchExam");
				requestMap.put("index",  0);
				requestMap.put("qid",   CommonHelper.getParam(data,"qid"));//题目id
				requestMap.put("data",  JSONObject.parseObject(CommonHelper.getParam(data,"data")));
				requestMap.put("roomid",  roomId);//题目id
				
		 		HttpServletRequest request = new ParameterRequestWrapper(new CustomRequest(), requestMap);
 				JSONObject subResult =practiceServer.resultReportInner(request,oSession);
 				//判断是否完成
 				Boolean isPass = subResult.getBoolean("pass");
 				if(isPass){
 					JSONObject result = new JSONObject();
					result.put("param",subResult);
					WebSocketResultMsg msg = new WebSocketResultMsg(WSMsgType_enum.submit_pass,WSMsgResult_enum.success,result);
					sendWSMsg(sessionId, msg.toString());	//给当前学员发送消息
					room.setState(MatchRoomState_Enum.end);
					updateRoomInfoToMembers(room,WSMsgType_enum.update_room_info);
 					
 				}else{
 					JSONObject result = new JSONObject();
					result.put("param",subResult);
					WebSocketResultMsg msg = new WebSocketResultMsg(WSMsgType_enum.submit_no_pass,WSMsgResult_enum.success,result);
					sendWSMsg(sessionId, msg.toString());	//给当前学员发送消息
					
					updateRoomInfoToMembers(room,WSMsgType_enum.update_room_info);
 				}
				
				
			}else 	if(type.equals(WSMsgType_enum.time_out.toString())){//超时
			
				String roomId = CommonHelper.getParam(data,"roomid");
				MactchPracticeRoom room  = dao.findById(oSession, roomId, MactchPracticeRoom.class);
				room.setState(MatchRoomState_Enum.end);

				JSONObject result = new JSONObject();
				result.put("param","time_out");
				WebSocketResultMsg msg = new WebSocketResultMsg(WSMsgType_enum.time_out,WSMsgResult_enum.success,result);
 				updateRoomInfoToMembers(room,WSMsgType_enum.time_out);
				
 			 
		 	 
			}else 	if(type.equals(WSMsgType_enum.session_out.toString())){//会话断开
						
				String hql = "from MactchPracticeRoom as M ";		
				List<MactchPracticeRoom> roomList = dao.findByHQL(oSession, hql , MactchPracticeRoom.class);
				if(!roomList.isEmpty()){
					for(MactchPracticeRoom mroom :  roomList){//有会话断开，则遍历全部房间是否全部断开，重置房间状态
						if((mroom.getState().equals(MatchRoomState_Enum.notstart )  || mroom.getState().equals(MatchRoomState_Enum.starting ) ) && !mroom.hasMemberOnline()){
							mroom.setState(MatchRoomState_Enum.end);
						}
					 		
					}
				}		 	 
			}else if(type.equals(WSMsgType_enum.exit_room.toString())){//离开房间
				
				String userid = CommonHelper.getParam(data,"userid") ;
				String roomid = CommonHelper.getParam(data,"roomid") ;
				
				if( StringUtils.isEmpty(userid) ||   StringUtils.isEmpty(roomid)){
					JSONObject result = new JSONObject();
					result.put("param", "userid or roomid is null ");
					WebSocketResultMsg msg = new WebSocketResultMsg(WSMsgType_enum.exit_room,WSMsgResult_enum.Failed,result);
					sendWSMsg(sessionId, msg.toString());
					channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);//可能是传输参数的问题，取消投递
					return;
				}

				Employee employee = dao.findById(oSession,userid, Employee.class);
				MactchPracticeRoom room = dao.findById(oSession,roomid, MactchPracticeRoom.class);

				if( employee == null ||  room == null){ 

					JSONObject result = new JSONObject();
					result.put("param", "employee  or room  is null ");
					WebSocketResultMsg msg = new WebSocketResultMsg(WSMsgType_enum.exit_room,WSMsgResult_enum.Failed,result);
					sendWSMsg(sessionId, msg.toString());					
					channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);//可能是传输参数的问题，取消投递
					return;
				}

				if(!room.getState().equals(MatchRoomState_Enum.notstart)){

					JSONObject result = new JSONObject();
					result.put("param", "room is starting exam ");//房间已开始考试
					WebSocketResultMsg msg = new WebSocketResultMsg(WSMsgType_enum.exit_room,WSMsgResult_enum.Failed,result);
					sendWSMsg(sessionId, msg.toString());					
					channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);//可能是传输参数的问题，取消投递
					return;
				}
				
				MatchPracticeMember member= room.hasMember(employee);
				
				if(member == null){
					JSONObject result = new JSONObject();
					result.put("param", "member is not in room ");
					WebSocketResultMsg msg = new WebSocketResultMsg(WSMsgType_enum.exit_room,WSMsgResult_enum.Failed,result);
					sendWSMsg(sessionId, msg.toString());					
					channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);//可能是传输参数的问题，取消投递
					return;
				}
				
				member.setUser(null);
				MatchPractice matchPractice = dao.findById(oSession, member.getPractice().getId(), MatchPractice.class);
				member.setPractice(null);
				member.setRoom(null);
				matchPractice.getMemberRecords().remove(member);
				room.getMemberSet().remove(member);
				dao.delete(oSession, member);
				dao.update(oSession, matchPractice);
				dao.update(oSession, room);

				//发送给当前成员
				JSONObject result = new JSONObject();
				result.put("param","suceess");
				WebSocketResultMsg msg = new WebSocketResultMsg(WSMsgType_enum.exit_room,WSMsgResult_enum.success,result);
				sendWSMsg(sessionId, msg.toString());	//给当前学员发送消息
				
				//发送给其他成员
				updateRoomInfoToMembers(room,WSMsgType_enum.update_room_info);

				
			  

			}

			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();
				channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);  // 事务提交有误，重新投递
			}

		}catch(Exception e){
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);//总体提交有误，可能是传输参数的问题，取消投递
		}
		// 确认接收并处理消息
        channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
	}
	
	public void sendWSMsg(String sessionId, String result) throws IOException{
		WebSocketSession forsession = WsSessionManager.getInstance().get(sessionId);
		if(forsession != null && forsession.isOpen()){
			forsession.sendMessage(new TextMessage(result));
		}

	}
	
	public void sendWSMsg(WebSocketSession forsession, String result) throws IOException{
		if(forsession != null || !forsession.isOpen()){
			forsession.sendMessage(new TextMessage(result));
		}
	}
	
	//更新房间消息到各个成员
	public void updateRoomInfoToMembers(MactchPracticeRoom room,WSMsgType_enum update_room_info) throws IOException{
		JSONObject result =new JSONObject();
		JSONObject roomInfo =new JSONObject();
		result.put("roomInfo",roomInfo);
		List<WebSocketSession> wsSessionList = new ArrayList<WebSocketSession>();
		room.getMemberJSON(roomInfo,wsSessionList);	
		WebSocketResultMsg msg = new WebSocketResultMsg(update_room_info,WSMsgResult_enum.success,result);

		for(WebSocketSession userSession: wsSessionList){
			sendWSMsg(userSession,msg.toString());
		}
	}
	
}
