package com.supcon.mainFrame.config;

import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.boot.autoconfigure.amqp.SimpleRabbitListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.ImportResource;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.annotation.PropertySources;
import org.springframework.web.client.RestTemplate;


@ImportResource("classpath:applicationContext.xml")
@Configuration
@ComponentScan(basePackages="com.supcon.")
@PropertySources({@PropertySource("file:${catalina.home}/conf/config.properties"),@PropertySource("classpath:dictionnary.properties")})
public class RunConfig {
	@Bean(name="moreConsumerSimpleRabbitListenerContainerFactory")
	  
	public SimpleRabbitListenerContainerFactory moreConsumerSimpleRabbitListenerContainerFactory(SimpleRabbitListenerContainerFactoryConfigurer  configurer, org.springframework.amqp.rabbit.connection.ConnectionFactory connectionFactory) {
		
	 //	org.springframework.amqp.rabbit.listener.RabbitListenerContainerFactory
		
		SimpleRabbitListenerContainerFactory factory = new com.supcon.commonResource.util.MoreConsumerSimpleRabbitListenerContainerFactory();
       
        configurer.configure(factory, connectionFactory); 
		
		return factory;
		
	 
		 
	}
	
	@Bean(name="oneConsumerSImpleRabbitListenerContainerFactory")
	  
	public SimpleRabbitListenerContainerFactory oneConsumerSImpleRabbitListenerContainerFactory(SimpleRabbitListenerContainerFactoryConfigurer  configurer, org.springframework.amqp.rabbit.connection.ConnectionFactory connectionFactory) {
		
	 //	org.springframework.amqp.rabbit.listener.RabbitListenerContainerFactory
		
		SimpleRabbitListenerContainerFactory factory = new com.supcon.commonResource.util.OneConsumerSImpleRabbitListenerContainerFactory();
       
        configurer.configure(factory, connectionFactory); 
		
		return factory;
		
	 
		 
	}
	@Bean
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}
	
}
