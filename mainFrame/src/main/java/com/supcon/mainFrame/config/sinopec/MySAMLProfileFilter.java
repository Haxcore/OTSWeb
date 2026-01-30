package com.supcon.mainFrame.config.sinopec;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;

import com.sinopec.siam.agent.web.SAMLProfileFilter;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;

/*
 * 
 *继承海南SAMLProfileFilter，用于适配不同现场
 * 
 * */

@Component
public class MySAMLProfileFilter extends MyIDESAMLProfileFilter {
    private boolean isEnabled;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 读取属性值
        isEnabled = GlobalInfo.getOpenSinopecFilter();
        super.init(filterConfig);
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) {
    	try {
    		if (isEnabled && CommonHelper.getServerScheme((HttpServletRequest)request).equals("https")) {
    			// 调用外部 JAR 包中的过滤器逻辑
    			super.doFilter(request, response, chain);
    			    		    
    		    String tulr = ((HttpServletRequest)request).getRequestURI();
    		    System.out.println("sso request is "+tulr);
//    		    if(tulr.contains("SSO/GLO/Redirect")) {
//    		    	HttpServletResponse hresponse= (HttpServletResponse)response;
//    		    	hresponse.sendRedirect("/mainFrame");
//    		    }
    		    
    		} else {
    			// 跳过过滤器
    			chain.doFilter(request, response);
    		}
    	}catch( IOException e) {
    		e.printStackTrace();
    	} catch (ServletException e) {
			e.printStackTrace();
		}
    }

    @Override
    public void destroy() {
        super.destroy();
    }
}
