package com.supcon.mainFrame.config.sinopec;

import com.sinopec.siam.agent.common.ContextHolder;
import com.sinopec.siam.agent.common.SSOPrincipal;
import com.sinopec.siam.agent.common.SamlSession;
import com.sinopec.siam.agent.sp.handler.BaseProfileHandler;
import com.sinopec.siam.agent.sp.handler.SAML2GlobalLogoutRequestHandler;
import com.sinopec.siam.agent.sp.handler.SAML2LocalLogoutRequestHandler;
import com.sinopec.siam.am.common.profile.ProfileException;
import com.sinopec.siam.am.common.profile.ProfileHandler;
import com.sinopec.siam.apache.log4j.Logger;
import com.sinopec.siam.opensaml.ws.transport.InTransport;
import com.sinopec.siam.opensaml.ws.transport.OutTransport;
import com.sinopec.siam.opensaml.ws.transport.http.HttpServletRequestAdapter;
import com.sinopec.siam.opensaml.ws.transport.http.HttpServletResponseAdapter;
import com.sinopec.siam.utils.StringUtils;
import com.supcon.commonResource.LangHelper;

import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;
import java.util.ResourceBundle;
import javax.servlet.http.HttpServletRequest;

public class MySAML2LocalLogoutRequestHandler extends BaseProfileHandler {
  private static Logger log = Logger.getLogger(MySAML2LocalLogoutRequestHandler.class);
  
  private String returnValueName = "SP.LLO.RETURN";
  
  private String i18NPath = null;
  
  private String imagePath = null;
  
  
  
  private  SAML2LocalLogoutRequestHandler samHanlder;

	public MySAML2LocalLogoutRequestHandler(ProfileHandler samHanlder){
		setSamHanlder((SAML2LocalLogoutRequestHandler)samHanlder);
	}


	public SAML2LocalLogoutRequestHandler getSamHanlder() {
		return samHanlder;
	}

	public void setSamHanlder(SAML2LocalLogoutRequestHandler samHanlder) {
		this.samHanlder = samHanlder;
	}
  
  
  private String getDisplayValue(String returnvalue, Locale locale) {
    ResourceBundle bundle = ResourceBundle.getBundle(this.i18NPath, locale);
    return bundle.getString(returnvalue);
  }
  
  public void processRequest(InTransport inTransport, OutTransport outTransport) throws ProfileException {
    log.info("+++++++++++++++++++++ +++++++++++++++++++++");
    HttpServletRequest request = ((HttpServletRequestAdapter)inTransport).getWrappedRequest();
    SamlSession samlsession = ContextHolder.getContext();
    String imgUrl = null;
    String returnvalue = null;  
	imgUrl = "data:image/jpeg;base64,/9j/4AAQSkZJRgABAQAAAQABAAD/2wBDAAkGBwgHBgkIBwgKCgkLDRYPDQwMDRsUFRAWIB0iIiAdHx8kKDQsJCYxJx8fLT0tMTU3Ojo6Iys/RD84QzQ5Ojf/2wBDAQoKCg0MDRoPDxo3JR8lNzc3Nzc3Nzc3Nzc3Nzc3Nzc3Nzc3Nzc3Nzc3Nzc3Nzc3Nzc3Nzc3Nzc3Nzc3Nzc3Nzf/wAARCAAOAA4DASIAAhEBAxEB/8QAFwAAAwEAAAAAAAAAAAAAAAAAAgQFB//EACQQAAIBAwQABwAAAAAAAAAAAAIDAQQFEQAhMUESExQiUWFx/8QAFAEBAAAAAAAAAAAAAAAAAAAABP/EABgRAQADAQAAAAAAAAAAAAAAAAEAESEx/9oADAMBAAIRAxEAPwDUaSKGtH1N0NbnMX54pbORUrrA8ccz86Ri6za6Ya9FM1dA8vAtBlnrMEO+0TETt+aG+KpbcKU3FZtphPKDTODEZnMgUTtI9c6pUtOF+UuoqVgNEI4QiN5zt7i256iI+9D1aOw+rR2f/9k=";
    
    
    if (samlsession != null) {
      /*if (log.isDebugEnabled()) {
    	  log.debug(((SSOPrincipal)samlsession.getAttribute("_SSO_USER_PRINCIPAL_")).getUid());
      } else if (log.isInfoEnabled()) {
        log.info(((SSOPrincipal)samlsession.getAttribute("_SSO_USER_PRINCIPAL_")).getUid());
      } */
//      SSOPrincipal ssoPrincipal = (SSOPrincipal)samlsession.getAttribute("_SSO_USER_PRINCIPAL_");
      ContextHolder.clearContext();
//      if (log.isInfoEnabled())
//        log.info(String.valueOf(ssoPrincipal.getCn()) + ","+ ssoPrincipal.getUid() + ","+ Arrays.toString((Object[])ssoPrincipal.getAppAccount())); 
    } 
    try {
      Locale locale = request.getLocale();
      if (locale == null)
        locale = Locale.getDefault(); 
      returnvalue = LangHelper.getMessage("z_0916");//getDisplayValue(this.returnValueName, locale);
    } catch (Exception e) {
      log.error(StringUtils.format("Local logout error : Could not get I18N files[[%s]]", new Object[] { e.getMessage() }));
      throw new ProfileException("Could not get I18N files.");
    } 
    try {
      ((HttpServletResponseAdapter)outTransport).getWrappedResponse().setContentType("text/html;charset=UTF-8");
		
		  
      String responsetext = "<HTML> <HEAD><style> html, body,iframe{ border: 0 none; overflow:hidden; margin: 0; padding: 0;  font-size:10.5px; color: #686868;}</style></HEAD> <BODY><div style='float:right;'>" + returnvalue + " <img src='" + imgUrl +  "'> </div></BODY></HTML>";
		  
       ((HttpServletResponseAdapter)outTransport).getOutgoingStream()
        .write((
          new String(responsetext.getBytes("GBK"), "GBK")).getBytes("UTF-8"));
      if (log.isDebugEnabled())
        log.debug("Local logout successfully"); 
    } catch (IOException e) {
      log.error(StringUtils.format("Local logout error : Could not write getOutgoingStream() function [[%s]]", new Object[] { e.getMessage() }));
      throw new ProfileException("Could not write getOutgoingStream() function.");
    } 
    if (log.isDebugEnabled()) {
      log.debug("+++++++++++++++++++++ +++++++++++++++++++++");
    } else if (log.isInfoEnabled()) {
      log.info("+++++++++++++++++++++ +++++++++++++++++++++");
    } 
  }
  
  public String getI18NPath() {
    return this.i18NPath;
  }
  
  public void setI18NPath(String i18nPath) {
    this.i18NPath = i18nPath;
  }
  
  public String getImagePath() {
    return this.imagePath;
  }
  
  public void setImagePath(String imagePath) {
    this.imagePath = imagePath;
  }
}
