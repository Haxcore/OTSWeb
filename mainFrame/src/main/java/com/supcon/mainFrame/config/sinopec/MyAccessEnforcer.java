package com.supcon.mainFrame.config.sinopec;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Component;

import com.sinopec.siam.agent.web.AccessEnforcer;
import com.sinopec.siam.opensaml.ws.transport.http.HttpServletRequestAdapter;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;

/*
 * 
 *继承海南AccessEnforcer，用于适配不同现场
 * 
 * */

@Component
public class MyAccessEnforcer extends AccessEnforcer {
    private boolean isEnabled;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 读取属性值
        isEnabled = GlobalInfo.getOpenSinopecFilter();
        super.init(filterConfig);
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
    	
    	HttpServletRequest httpReuqest=(HttpServletRequest)request;
    	boolean fromHttpRequest=CommonHelper.getServerScheme(httpReuqest).equals("http");//nginx代理的请求传递过来是https,这样就解决了ots学员验证和心跳包的问题
    	
    	if (isEnabled && !fromHttpRequest) {
    		 
    		// 调用外部 JAR 包中的过滤器逻辑
    		super.doFilter(request, response, chain);

    	} else {
    		// 跳过过滤器
    		chain.doFilter(request, response);
    	}
    }

    @Override
    public void destroy() {
        super.destroy();
    }
    
  
    
}
