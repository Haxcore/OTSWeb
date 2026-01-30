package com.supcon.mainFrame.config;


import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.ViewResolverRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.supcon.mainFrame.interceptor.AuthorInterceptor;
import com.supcon.mainFrame.interceptor.VisitInterceptor;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
@Configuration
//@EnableWebMvc
@ComponentScan({"com.supcon.*.control", "com.supcon.*.Control", "com.supcon.*.Controller","springfox.documentation.swagger.web"})
@EnableAspectJAutoProxy(proxyTargetClass = true) //开启了spring对aspect的支持
public class WebConfig  implements WebMvcConfigurer {
	//配置视图解析
	public void configureViewResolvers(ViewResolverRegistry registry) {
		registry.jsp("/", ".jsp");
		
	}
	//添加拦截器
	public void addInterceptors(InterceptorRegistry registry) {
		//用visitInterceotir拦截所有该地址进行验证
		registry.addInterceptor(visitInterceptor()).					addPathPatterns("/**").
					//addPathPatterns("").
					excludePathPatterns("/login").
					excludePathPatterns("/home").excludePathPatterns("/checkNameExist");
		registry.addInterceptor(authorInterceptor()).addPathPatterns("/**").excludePathPatterns("/checkNameExist").excludePathPatterns("/home");
	} 
	
	@Bean
	public VisitInterceptor visitInterceptor()
	{
		return new VisitInterceptor();
	}
	
	@Bean
	public AuthorInterceptor authorInterceptor()
	{
		return new AuthorInterceptor();
	}
	//页面跳转统一在这边，不需要在控制层写方法
	public void addViewControllers(ViewControllerRegistry registry) {
		//页面跳转相当于控制层，拦截器会拦截
		registry.addViewController("/toHome").setViewName("mainFrame/login");
		registry.addViewController("/toIndex").setViewName("index");
		registry.addViewController("/").setViewName("mainFrame/login");
		registry.addViewController("/profile").setViewName("mainFrame/profile");
		registry.addViewController("/404").setViewName("mainFrame/404");
		registry.addViewController("/index").setViewName("index");
		registry.addViewController("/workCenter").setViewName("mainFrame/workCenter");
	}
}
