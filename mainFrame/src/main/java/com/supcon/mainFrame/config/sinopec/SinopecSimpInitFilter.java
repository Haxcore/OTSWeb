package com.supcon.mainFrame.config.sinopec;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

import org.springframework.context.ApplicationContext;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import com.sinopec.siam.provisioning.timer.ProvisioningEventSubscriberTimer;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.sinopec.siam.apache.log4j.Logger;

public class SinopecSimpInitFilter implements Filter{
	/** Class logger. */
    private final Logger log = Logger.getLogger(SinopecSimpInitFilter.class);
    
    private BaseDaoNoGenericsImp dao;
    
	public void init(FilterConfig filterConfig) throws ServletException {
		
		if(!GlobalInfo.getOpenSinopecFilter()) {
			return;
		}
		try{
			//未经spring管理的过滤器中，无法自动注入获取依赖对象，这里手动获取所需要的依赖对象
			ApplicationContext context =WebApplicationContextUtils.getRequiredWebApplicationContext(filterConfig.getServletContext());
			dao= context.getBean(BaseDaoNoGenericsImp.class);

			// TODO Auto-generated method stub
			log.info("================>[Filter]"+LangHelper.getMessage("z_0925"));
			ProvisioningEventSubscriberTimer provisioningEventSubscriberTimer=ProvisioningEventSubscriberTimer.getInstance(new SimpleProvisioningEventListener(dao));

			provisioningEventSubscriberTimer.start();
			log.info("================>[Filter]"+LangHelper.getMessage("z_0926"));
		}catch(IllegalThreadStateException e){
		}
	}

	public void doFilter(ServletRequest request, ServletResponse response,
			FilterChain chain) throws IOException, ServletException {
		// TODO Auto-generated method stub
		
	}

	public void destroy() {
		// TODO Auto-generated method stub
		
	}

}
