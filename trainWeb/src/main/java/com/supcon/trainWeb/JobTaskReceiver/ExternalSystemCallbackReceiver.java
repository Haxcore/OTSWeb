package com.supcon.trainWeb.JobTaskReceiver;

import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.enumClass.MQEvent;
import com.supcon.commonResource.HttpRequestUtil;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.util.RedisStringUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * RabbitMQ 外部系统的消息回调与发送
 * 
 * @author liyiwei
 *
 */
@Component
public class ExternalSystemCallbackReceiver {

	private final Logger logger = LogManager.getLogger(ExternalSystemCallbackReceiver.class);

	@Autowired
	private BaseDaoNoGenericsImp dao;

	public static String exchangeName = "externalSystemExchange";
	
	@Autowired
	private RedisStringUtil redisStringUtil;

	/**
	 * 消费者接口--循环发送回调信息直到获取消息确认
	 * 
	 * @param paramMap
	 * @param message
	 * @param channel
	 * @throws Exception
	 */
	@RabbitListener(containerFactory = "moreConsumerSimpleRabbitListenerContainerFactory",
			bindings = @QueueBinding(value = @Queue(name = "externalSystemExchange", durable = "true", autoDelete = "false"), 
			exchange = @Exchange(value = "externalSystemExchange", durable = "true", autoDelete = "false", type = ExchangeTypes.FANOUT)))
	@RabbitHandler
	public void externalSystemCallback(org.springframework.messaging.Message<Map<String, Object>> paramMap,
			Message message, Channel channel) throws Exception {

		try (Session session = dao.openSession()) {
			
			//只读方法暂不需要事务
			//Transaction transaction = session.beginTransaction();
			
			JSONObject p = (JSONObject) paramMap.getPayload();
			
			logger.info(LangHelper.getMessage("x_0230") + p.toJSONString());
			
			Object url = p.get("callback");
			
			if (p.get("event") == null || url == null) {
				channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
				return;
			}
			//后期改为延时队列，暂时堵塞线程5s实现
			Thread.sleep(5000);
			
			logger.info(LangHelper.getMessage("x_0231") + "：" + p.toJSONString());
			
			MQEvent e =MQEvent.valueOf(p.getString("event"));
			
			if (e==MQEvent.addVisitor) {
				
				if(redisStringUtil.get(MQEvent.addVisitor.toString()+p.getString("code"))!=null) {
					
					HttpRequestUtil.httpPost(url.toString(), p);
				}else {
					
					channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
					return;
				}

			} else if (e==MQEvent.addCourseVisitor) {
				
				if(redisStringUtil.get(MQEvent.addCourseVisitor.toString()+p.getString("tid"))!=null) {
					
					HttpRequestUtil.httpPost(url.toString(), p);
				}else {
					
					channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
					return;
				}

			} else if (e==MQEvent.addCompany) {
				
				if(redisStringUtil.get(MQEvent.addCompany.toString()+p.getString("code"))!=null) {
					
					HttpRequestUtil.httpPost(url.toString(), p);
				}else {
					
					channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
					return;
				}
			} else if (e==MQEvent.delCompany) {
				
				if(redisStringUtil.get(MQEvent.delCompany.toString()+p.getString("tid"))!=null) {
					
					HttpRequestUtil.httpPost(url.toString(), p);
				}else {
					
					channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
					return;
				}
				
			} else if (e==MQEvent.delCourseVisitor) {
				
				if(redisStringUtil.get(MQEvent.delCourseVisitor.toString()+p.getString("tid"))!=null) {
					
					HttpRequestUtil.httpPost(url.toString(), p);
				}else {
					
					channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
					return;
				}
			} else if (e==MQEvent.delVisitor) {
				
				if(redisStringUtil.get(MQEvent.delVisitor.toString()+p.getString("tid"))!=null) {
					
					HttpRequestUtil.httpPost(url.toString(), p);
				}else {
					
					channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
					return;
				}
			} else if (e==MQEvent.exam) {

				logger.error("MQEVENTEXAM");
				if(redisStringUtil.get(MQEvent.exam.toString()+p.getString("tid"))!=null) {
					logger.error(p.toJSONString());
					JSONObject json=HttpRequestUtil.httpPost("http://172.31.30.224:8080/apps/asb-mule/REST_REST/original/10005000000031/10006", p);
					
					redisStringUtil.delete(MQEvent.exam.toString()+p.getString("tid"));
					channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
					return;
				}else {
					
					channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
					return;
				}
			}
			//塞回队列首部
			channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
			logger.info(LangHelper.getMessage("x_0232"));
		}catch (Exception e) {
			e.printStackTrace();
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
			logger.error("external error"+e.getMessage());
		}
	}
}
