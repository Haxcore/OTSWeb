package com.supcon.mainFrame.interceptor;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.tomcat.jni.Local;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.http.HttpRequest;
import org.springframework.lang.Nullable;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.DispatcherServlet;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;
import org.springframework.web.servlet.support.RequestContext;
import org.springframework.web.servlet.support.RequestContextUtils;

import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;



/**
 * 语言拦截器

 *
 */

public class CustomReloadableResourceBundleMessageSource  extends ReloadableResourceBundleMessageSource{
	
	@Autowired
	private LocaleResolver localeResolver;
	
	public void setLocaleResolver(LocaleResolver localeResolver) {
		this.localeResolver= localeResolver;
	}
 
	@Override
	@Nullable
	protected String getMessageInternal(@Nullable String code, @Nullable Object[] args, @Nullable Locale locale) {

 		String still=GlobalInfo.getLocal();
		if(StringUtils.isNotBlank(still) && !still.equals("null")){
			still =  still.equals("CN") ||  still.equals("zh")  ? "zh": "en";
		}else {
			String languageType=GlobalInfo.getLanguageType();
			still = "zh";
			if(StringUtils.isNotBlank(languageType) ) {
				if(languageType.equalsIgnoreCase("CN")) {
					still = "zh";
				}else {
					still = "en";
				}
			}			
		}
		locale = new Locale(still); 

		return super.getMessageInternal(code, args,locale);		

	}
	 

	
}
