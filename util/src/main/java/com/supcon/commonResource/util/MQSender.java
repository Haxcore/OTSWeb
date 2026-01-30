package com.supcon.commonResource.util;

import java.util.Map;

import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.stereotype.Component;

import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;

import org.springframework.beans.factory.annotation.Autowired;

@Component
public class MQSender {
	    @Autowired 
		private AmqpTemplate rabbitTemplate;

		public AmqpTemplate getRabbitTemplate() {
			return rabbitTemplate;
		}

		public void setRabbitTemplate(AmqpTemplate rabbitTemplate) {
			this.rabbitTemplate = rabbitTemplate;
		}
		 
		@Autowired
		public BaseDaoNoGenericsImp dao;
		
		
		public void send(String exchange, String title,  Map<String, Object > message)
		{
			
			this.getRabbitTemplate().convertAndSend(exchange, title, message);
		}

		public String sendAndReceive(String exchange, String title, Map<String, Object> message) {
			Object response = this.getRabbitTemplate().convertSendAndReceive(exchange, title, message);
			if (response != null) {
				return response.toString();
			}

			return "";
		}
}
