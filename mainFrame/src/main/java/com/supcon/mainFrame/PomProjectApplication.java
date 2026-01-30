package com.supcon.mainFrame;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

//打包为war包，并使用外部容器运行，无法进入main函数，需要继承servletInit
@SpringBootApplication //,exclude = DataSourceAutoConfiguration.class)//,exclude = HibernateJpaAutoConfiguration.class)//()//启动并不自动配置数据库
@EnableScheduling
@EnableCaching
public class PomProjectApplication {
	public static void main(String[] args) {
		SpringApplication.run(PomProjectApplication.class, args);
	}
}
 
