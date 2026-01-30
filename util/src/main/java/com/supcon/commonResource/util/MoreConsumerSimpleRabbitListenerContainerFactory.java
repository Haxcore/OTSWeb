 package com.supcon.commonResource.util;

import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.stereotype.Component;

 
public class MoreConsumerSimpleRabbitListenerContainerFactory extends SimpleRabbitListenerContainerFactory {
	@Override
	protected SimpleMessageListenerContainer createContainerInstance() {
		SimpleMessageListenerContainer container = new SimpleMessageListenerContainer( );
		// container.setQueues(queue()); // 处理多个队列里面的信息：container.setQueues(queueA(),queueB(),queueC());
		//container.setExposeListenerChannel(true);
		 container.setMaxConcurrentConsumers(20); // 最大的並發消費者數量
		 container.setConcurrentConsumers(1); // 最小的並發消費者數量
		//container.setPrefetchCount(250); //每個消費者每次拿到的消息數量\
		
		
		container.setAcknowledgeMode(AcknowledgeMode.MANUAL); // 手工確認
		return container;
	}
}
