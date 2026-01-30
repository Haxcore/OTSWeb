package com.supcon.mainFrame.interceptor;

import java.io.Console;
import java.lang.reflect.Method;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import com.alibaba.fastjson.JSONObject;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.commonResource.util.TokenUtil;
import com.supcon.mainFrame.annotation.PassToken;
import com.supcon.mainFrame.annotation.UserLoginToken;
import com.supcon.mainFrame.server.MediatorServer;
import com.supcon.organizeEntity.Employee;

import net.bytebuddy.agent.builder.AgentBuilder.CircularityLock.Global;


@Component
public class AuthorInterceptor implements HandlerInterceptor{
	
	//服务实例
	@Autowired
	MediatorServer mServer;
	
	@Autowired
	private RedisStringUtil redisStringUtil;
	
	//处理请求之前
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object object)
			throws Exception {	
			//登录验证 检查token 移动端第一次登陆无sessionId，第二次请求发送回sessionId进行再次存储注册
		
		 
			 
			return true;
		 
			 
	}
	//处理请求之后，返回视图之前
	public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
			@Nullable ModelAndView modelAndView) throws Exception {
		
	}
	//处理请求之后调用，可以用来清理资源
	public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
			@Nullable Exception ex) throws Exception {
	}
	public RedisStringUtil getRedisStringUtil() {
		return redisStringUtil;
	}
	public void setRedisStringUtil(RedisStringUtil redisStringUtil) {
		this.redisStringUtil = redisStringUtil;
	}
}

