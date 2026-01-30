package com.supcon.mainFrame.interceptor;

import java.util.Locale;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.tomcat.jni.Local;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;
import org.springframework.web.servlet.support.RequestContextUtils;

import com.supcon.commonResource.CustomRequest;



/**
 * 语言拦截器

 *
 */

public class CustomLocaleChangeInterceptor  extends LocaleChangeInterceptor{
	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
			throws ServletException {
		
//		Locale newLocale=request.getLocale();
//		Locale newLocale = (Locale) request.getSession().getAttribute(SessionLocaleResolver.LOCALE_SESSION_ATTRIBUTE_NAME); 
//
//		
//        LocaleResolver localeResolver =   RequestContextUtils.getLocaleResolver(request);
//        
//        if(newLocale!=null) 
//        {
//          localeResolver.setLocale(request, response, newLocale);
//
//        }
				
		return super.preHandle(request, response, handler);
	}
	
	
}
