package com.supcon.authorityWeb.Server;

import java.util.Map;

import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.rabbitmq.client.Channel;
import org.springframework.transaction.TransactionStatus;

@Component
public class AuthorityEventListener {
	
	@Autowired
	private
	AuthorityServer authorityServer;
	public static String Event_reBuildAllAuthorityCache = "reBuildAllAuthorityCache";
	
	public static String AuthorityEventTopic = "AuthorityEventTopic";
	
	@RabbitListener( containerFactory="oneConsumerSImpleRabbitListenerContainerFactory" , bindings = @QueueBinding(  value = @Queue(name="processEvent"  , durable = "true", autoDelete = "false"), 
			exchange = @Exchange(value = "AuthorityEventTopic", durable = "true", autoDelete = "false",
			type = ExchangeTypes.FANOUT)))
 
	@RabbitHandler
	public void process(org.springframework.messaging.Message< Map<String, Object>> paramMap, Message message,  Channel channel ) throws Exception 
		{
		
		 
			if(paramMap.getPayload().get("type").equals(Event_reBuildAllAuthorityCache))
			{
				try{
					getAuthorityServer().reBuildAllAuthorityCacheImpl();
				}catch (Exception e) {
					channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
					return;
 				}
				
			}
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
		}

	public AuthorityServer getAuthorityServer() {
		return authorityServer;
	}

	public void setAuthorityServer(AuthorityServer authorityServer) {
		this.authorityServer = authorityServer;
	}
}
