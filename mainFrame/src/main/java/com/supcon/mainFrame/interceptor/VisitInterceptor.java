package com.supcon.mainFrame.interceptor;

import java.io.Console;
import java.lang.reflect.Method;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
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
import com.supcon.commonResource.LangHelper;
import com.supcon.mainFrame.annotation.PassToken;
import com.supcon.mainFrame.annotation.UserLoginToken;
import com.supcon.mainFrame.server.MediatorServer;
import com.supcon.organizeEntity.Employee;
import com.supcon.commonResource.util.SessionManagerRedisImpl;


@Component
public class VisitInterceptor implements HandlerInterceptor{
		
	private static Integer  maxSignalRequestNum;//最大单用户并发请求数
  	@Autowired
	private SessionManagerRedisImpl sessionManagerRedisImpl;
  	
	public static final Logger LOGGER = LogManager.getLogger(VisitInterceptor.class);


	//处理请求之前
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object object)
			throws Exception {

		String sessionId = request.getRequestedSessionId();
		if(StringUtils.isNotBlank(sessionId)) {
			int currentNum  = getSessionManagerRedisImpl().getActiveSessionCount(sessionId);
			
			if(getMaxSignalRequestNum() >= currentNum) {
				getSessionManagerRedisImpl().addSession(sessionId);
			}else {

				String desc =LangHelper.getMessage("z_0942")+request.getRequestURI()
				+LangHelper.getMessage("z_0943")+request.getRequestedSessionId()
				+LangHelper.getMessage("z_0944")+currentNum
				+"，Maxinum number of concurrent sessions exceeded";
				LOGGER.error(desc);
				response.sendError(HttpServletResponse.SC_FORBIDDEN,"Maxinum number of concurrent sessions exceeded");
				return false;
			}

		}
		
	
		//登录验证 检查token	
		Object userName=GlobalInfo.getSession().getAttribute("UserName");
		if(userName!=null)
		{
			return true;
		}
		else {
			return true;
			//response.sendRedirect("login");
	
			
			
			//return false;
		}
	}
	//处理请求之后，返回视图之前
	public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
			@Nullable ModelAndView modelAndView) throws Exception {
		//System.out.println("postHandle处理请求之后，返回视图之前");
	}
	//处理请求之后调用，可以用来清理资源
	public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
			@Nullable Exception ex) throws Exception {
 		
		
		  String sessionId = request.getRequestedSessionId();
		  if(StringUtils.isNotBlank(sessionId)) {

			  getSessionManagerRedisImpl().removeSession(sessionId);
		  }
		 
		
		
		
	}
	
	public Integer getMaxSignalRequestNum() {
		if(maxSignalRequestNum == null) {
			maxSignalRequestNum = GlobalInfo.getMaxSingleSession();
		}
		return maxSignalRequestNum;
	}
	public SessionManagerRedisImpl getSessionManagerRedisImpl() {
		return sessionManagerRedisImpl;
	}
	public void setSessionManagerRedisImpl(SessionManagerRedisImpl sessionManagerRedisImpl) {
		this.sessionManagerRedisImpl = sessionManagerRedisImpl;
	}
	
	
	
}
