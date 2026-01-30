package com.supcon.commonResource.util;

import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;

public class OneConsumerSImpleRabbitListenerContainerFactory extends SimpleRabbitListenerContainerFactory {
	@Override
	protected SimpleMessageListenerContainer createContainerInstance() {
		SimpleMessageListenerContainer container = new SimpleMessageListenerContainer( );
		// container.setQueues(queue()); // 处理多个队列里面的信息：container.setQueues(queueA(),queueB(),queueC());
		//container.setExposeListenerChannel(true);
		 container.setMaxConcurrentConsumers(1); // 最大的並發消費者數量
		 container.setConcurrentConsumers(1); // 最小的並發消費者數量
		 container.setPrefetchCount(1); //每個消費者每次拿到的消息數量\
		
		
		container.setAcknowledgeMode(AcknowledgeMode.MANUAL); // 手工確認
		return container;
	}
}
