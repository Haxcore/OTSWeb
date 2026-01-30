package com.supcon.mainFrame.config.sinopec;

import com.sinopec.siam.agent.common.ContextHolder;
import com.sinopec.siam.agent.common.CookieUtils;
import com.sinopec.siam.agent.common.SamlSession;
import com.sinopec.siam.agent.common.WebUtils;
import com.sinopec.siam.agent.sp.config.SysConfig;
import com.sinopec.siam.agent.sp.handler.SAML2AuthResponseHandler;
import com.sinopec.siam.agent.sp.handler.SAML2GlobalLogoutRequestHandler;
import com.sinopec.siam.agent.sp.handler.SAML2LocalLogoutRequestHandler;
import com.sinopec.siam.agent.sp.handler.SPProfileHandlerManager;
import com.sinopec.siam.agent.spi.NeedReAuthenticationException;
import com.sinopec.siam.agent.web.AccessEnforcer;
import com.sinopec.siam.agent.web.WebApplicationContextUtils;
import com.sinopec.siam.am.common.profile.AbstractErrorHandler;
import com.sinopec.siam.am.common.profile.ProfileHandler;
import com.sinopec.siam.apache.log4j.Logger;
import com.sinopec.siam.opensaml.ws.transport.InTransport;
import com.sinopec.siam.opensaml.ws.transport.OutTransport;
import com.sinopec.siam.opensaml.ws.transport.http.HttpServletRequestAdapter;
import com.sinopec.siam.opensaml.ws.transport.http.HttpServletResponseAdapter;
import com.sinopec.siam.utils.StringUtils;
import java.io.IOException;
import java.util.Date;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class MyIDESAMLProfileFilter implements Filter {
  private static Logger log = Logger.getLogger(MyIDESAMLProfileFilter.class);
  
  private FilterConfig filterConfig;
  
  private String sp = null;
  
  public void init(FilterConfig fConfig) throws ServletException {
    this.filterConfig = fConfig;
    this.sp = this.filterConfig.getInitParameter("sp");
  }
  
  public void destroy() {}
  
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
    Date start = null;
    Date end = null;
    start = new Date();
    log.info("+++++++++++++++++++++ SP+++++++++++++++++++++");
    HttpServletRequest httpRequest = (HttpServletRequest)request;
    HttpServletResponse httpResponse = (HttpServletResponse)response;
    WebUtils.debuggerwriteparam(httpRequest, httpResponse);
    if (!"true".equals(SysConfig.session_local)) {
      String saml_session_id = CookieUtils.getCookie(httpRequest, "saml_sp_id");
      if (StringUtils.isEmpty(saml_session_id)) {
        ContextHolder.refreshSamlSessionId();
      } else {
        ContextHolder.setSamlSessionId(saml_session_id);
      } 
      CookieUtils.setCookie(httpResponse, "saml_sp_id", ContextHolder.getSamlSessionId(), true);
    } 
    SamlSession samlsession = AccessEnforcer.contextRepository.getContext(httpRequest);
    ContextHolder.setContext(samlsession);
    samlsession.WriteSessionInfo();
    SPProfileHandlerManager handlerManager = (SPProfileHandlerManager)WebApplicationContextUtils.getBean("siam.sp.handler.manager");
    ProfileHandler profileHandler = handlerManager.getProfileHandler(request);
     if (profileHandler == null) {
      chain.doFilter(request, response);
      AccessEnforcer.contextRepository.saveContext(httpRequest, ContextHolder.getContext());
      ContextHolder.clearContext();
      return;
    } 
    HttpServletRequestAdapter httpServletRequestAdapter = new HttpServletRequestAdapter(httpRequest);
    HttpServletResponseAdapter httpServletResponseAdapter = new HttpServletResponseAdapter(httpResponse, httpRequest.isSecure());
     try {
    	 if(profileHandler instanceof SAML2GlobalLogoutRequestHandler) {
    		 (new MySAML2GlobalLogoutRequestHandler(profileHandler)).processRequest((InTransport)httpServletRequestAdapter, (OutTransport)httpServletResponseAdapter);
    	 }else if(profileHandler instanceof SAML2AuthResponseHandler) {
    		 (new MySAML2AuthResponseHandler(profileHandler)).processRequest((InTransport)httpServletRequestAdapter, (OutTransport)httpServletResponseAdapter);
    	 }else if(profileHandler instanceof SAML2LocalLogoutRequestHandler) {
    		 (new MySAML2LocalLogoutRequestHandler(profileHandler)).processRequest((InTransport)httpServletRequestAdapter, (OutTransport)httpServletResponseAdapter);
    	 }
    	 
    	 
    	 else {
    		 profileHandler.processRequest((InTransport)httpServletRequestAdapter, (OutTransport)httpServletResponseAdapter);
    	 }
      end = new Date();
      long time = (start == null) ? 0L : (end.getTime() - start.getTime());
      log.info("+++++++++++++++++++++ SP: " + time + " +++++++++++++++++++++");
      if (profileHandler instanceof com.sinopec.siam.agent.sp.handler.SAML2LocalLogoutRequestHandler && "1".equals(this.sp))
        chain.doFilter(request, response); 
      AccessEnforcer.contextRepository.saveContext(httpRequest, ContextHolder.getContext());
      ContextHolder.clearContext();
      if (profileHandler instanceof com.sinopec.siam.agent.sp.handler.SAML2LocalLogoutRequestHandler && !"true".equals(SysConfig.session_local))
        CookieUtils.setCookie(httpResponse, "saml_sp_id", ContextHolder.getSamlSessionId(), 0, true); 
      return;
    } catch (NeedReAuthenticationException e) {
      String msg = StringUtils.format("Need reauthentication : [%s]", new Object[] { e.getMessage() });
      log.info(msg);
      String themeOfIdPLoginPage = AccessEnforcer.getRequiredTheme();
      log.info(StringUtils.format("Required authentication theme of Idp Login Page:[%s].", new Object[] { themeOfIdPLoginPage }));
      AccessEnforcer.sendAuthenticationRequest(httpRequest, httpResponse, handlerManager, e.getRequireAuthenticationMethod(), e.isNeedReauthentication(), themeOfIdPLoginPage);
      AccessEnforcer.contextRepository.saveContext(httpRequest, ContextHolder.getContext());
      ContextHolder.clearContext();
      return;
    } catch (Exception e) {
      request.setAttribute("error", e);
      log.error("Failure to process http request, cause: " + e.getMessage(), e);
      StringBuffer str = new StringBuffer();
      for (int i = 0; i < (e.getStackTrace()).length; i++)
        str.append(e.getStackTrace()[i]); 
      request.setAttribute("SSOErrorMessage", e + "\n" + str.toString());
    } catch (Throwable throwable) {
      request.setAttribute("error", throwable);
      log.error("Failure to process http request, cause: " + throwable.getMessage(), throwable);
    } 
    AbstractErrorHandler errorHandler = handlerManager.getErrorHandler();
    errorHandler.processRequest((InTransport)httpServletRequestAdapter, (OutTransport)httpServletResponseAdapter);
    AccessEnforcer.contextRepository.saveContext(httpRequest, ContextHolder.getContext());
    ContextHolder.clearContext();
  }
}
