package com.supcon.trainWeb.JobTaskReceiver;

import java.util.Map;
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
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.trainWeb.Server.TrainWebServer;

@Component
public class VideoWmMessageReceiver {
	
	public static String addVideoWatermarkLog = "addVideoWatermarkLog";
	
	@Autowired
	private TrainWebServer trainWebServer;
	
	@Autowired
	private RedisStringUtil redisStringUtil;
	
	public TrainWebServer getTrainWebServer() {
		return trainWebServer;
	}
	public void setTrainWebServer(TrainWebServer trainWebServer) {
		this.trainWebServer = trainWebServer;
	}
	
	@RabbitListener(containerFactory = "moreConsumerSimpleRabbitListenerContainerFactory", bindings = @QueueBinding(value = @Queue(name = "addVideoWatermarkLog", durable = "true", autoDelete = "false"), 
			exchange = @Exchange(value = "addVideoWatermarkLog", durable = "true", autoDelete = "false", type = ExchangeTypes.FANOUT)))
	@RabbitHandler
	public void processCourseTask(org.springframework.messaging.Message<Map<String, Object>> paramMap, Message message, Channel channel) throws Exception {
		Map<String, String[]> data = (Map<String, String[]>) paramMap.getPayload().get("data");
		try {
			DistributionBaseMgr.addVideoWatermarkFile(CommonHelper.getParam(data, "inputFile"), CommonHelper.getParam(data, "outputFile"), CommonHelper.getParam(data, "text"));
			// 处理完毕清除缓存
			redisStringUtil.delete(CommonHelper.getParam(data, "outputFile"));
		} catch (Exception e) {
			// 重新投递
 			channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
			return;
		}
		// 消费
		channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
	}
	
	
	
}
