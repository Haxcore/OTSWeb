package com.supcon.trainWeb.JobTaskReceiver;

 
import java.sql.Timestamp;
import java.util.Map;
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
import org.springframework.amqp.core.Message;

import com.alibaba.fastjson.JSONArray;
import com.rabbitmq.client.Channel;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.trainWeb.Entity.CourseTaskBase;
import com.supcon.trainWeb.Server.TrainWebServer;

@Component
public class SystemLogMessageReceiver {
	

	public static String subTaskSystemLog = "subTaskSystemLog";
	
	@Autowired
	private BaseDaoNoGenericsImp dao;
	
	@Autowired
	private TrainWebServer trainWebServer;
	
	@Autowired
	private RedisStringUtil redisStringUtil;	
	
	public BaseDaoNoGenericsImp getDao() {
		return dao;
	}

	public void setDao(BaseDaoNoGenericsImp dao) {
		this.dao = dao;
	}
	
	public TrainWebServer getTrainWebServer() {
		return trainWebServer;
	}
	public void setTrainWebServer(TrainWebServer trainWebServer) {
		this.trainWebServer = trainWebServer;
	}
	
	@RabbitListener( containerFactory="moreConsumerSimpleRabbitListenerContainerFactory" , bindings = @QueueBinding(  value = @Queue(name="subTaskSystemLog"  , durable = "true", autoDelete = "false"), 
			exchange = @Exchange(value = "subTaskSystemLog", durable = "true", autoDelete = "false",	type = ExchangeTypes.FANOUT)))
 
	@RabbitHandler
	public void processCourseTask(org.springframework.messaging.Message< Map<String, Object>> paramMap, Message message,  Channel channel ) throws Exception {
		
 		Map<String, String[] > data =  (Map<String, String[] >) paramMap.getPayload().get("data");

		try (Session session = getDao().openSession()) {

			Transaction transaction = session.beginTransaction();
			
			CourseTaskBase CourseTask =dao.findById(session, CommonHelper.getParam(data,"taskID"), CourseTaskBase.class)  ;
			
			if(CourseTask == null) {
				channel.basicAck(message.getMessageProperties().getDeliveryTag(),false );		
				return;
			}
			
			//课程任务提交操作日志
			JSONArray logArray=new JSONArray();
			logArray.add("4000_43" + ":"+CourseTask.getOwner().getCode());
			logArray.add("auto_2028" + ":"+CourseTask.getOwner().getName());
			logArray.add("auto_2089" + ":"+CourseTask.getTitle());
			logArray.add("auto_2078" + ":"+CourseTask.getTypeText());
			logArray.add("auto_1409" + ":"+CommonHelper.formatTimestampToDate(new Timestamp(System.currentTimeMillis()), "yyyy-MM-dd HH:mm:ss"));
			
			this.getTrainWebServer().getMediator().addLogWithIP(session, CommonHelper.getParam(data,"IP"), CommonHelper.getParam(data,"userID"), CommonHelper.getParam(data,"operDesc"),logArray.toJSONString());
			try {
				transaction.commit();				
				 
				 
			} catch (Exception e) {
				transaction.rollback();
				channel.basicNack(message.getMessageProperties().getDeliveryTag(),false,false);
			 
				return;
			}
			
		}
		channel.basicAck(message.getMessageProperties().getDeliveryTag(),false );		
	}
	
	
	
}
