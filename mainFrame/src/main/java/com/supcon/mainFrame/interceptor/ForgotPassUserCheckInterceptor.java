package com.supcon.mainFrame.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.web.servlet.ModelAndView;

import com.supcon.commonResource.GlobalInfo;
import com.supcon.mainFrame.server.MediatorServer;

public class ForgotPassUserCheckInterceptor {
	//服务实例
	@Autowired
	MediatorServer mServer;
	//处理请求之前
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object object)
			throws Exception {	
		//验证用户名是否存在	
		return true;
	}
	//处理请求之后，返回视图之前
	public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
			@Nullable ModelAndView modelAndView) throws Exception {
//		System.out.println("postHandle处理请求之后，返回视图之前");
	}
	//处理请求之后调用，可以用来清理资源
	public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
			@Nullable Exception ex) throws Exception {
//		System.out.println("afterCompletion处理请求之后调用，可以用来清理资源");
	}
}
