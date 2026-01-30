package com.supcon.mainFrame.config.sinopec;

import com.sinopec.siam.agent.common.ContextHolder;
import com.sinopec.siam.agent.common.SSOPrincipal;
import com.sinopec.siam.agent.common.SamlSession;
import com.sinopec.siam.agent.sp.handler.BaseProfileHandler;
import com.sinopec.siam.agent.sp.handler.SAML2GlobalLogoutRequestHandler;
import com.sinopec.siam.agent.web.AccessEnforcer;
import com.sinopec.siam.am.common.profile.ProfileException;
import com.sinopec.siam.am.common.profile.ProfileHandler;
import com.sinopec.siam.apache.log4j.Logger;
import com.sinopec.siam.opensaml.saml2.metadata.EntityDescriptor;
import com.sinopec.siam.opensaml.saml2.metadata.IDPSSODescriptor;
import com.sinopec.siam.opensaml.saml2.metadata.SingleLogoutService;
import com.sinopec.siam.opensaml.saml2.metadata.provider.MetadataProvider;
import com.sinopec.siam.opensaml.saml2.metadata.provider.MetadataProviderException;
import com.sinopec.siam.opensaml.ws.transport.InTransport;
import com.sinopec.siam.opensaml.ws.transport.OutTransport;
import com.sinopec.siam.opensaml.ws.transport.http.HttpServletRequestAdapter;
import com.sinopec.siam.opensaml.ws.transport.http.HttpServletResponseAdapter;
import com.sinopec.siam.opensaml.xml.XMLObject;
import com.sinopec.siam.utils.StringUtils;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import javax.servlet.http.HttpServletRequest;

public class MySAML2GlobalLogoutRequestHandler {
	private static Logger log = Logger.getLogger(MySAML2GlobalLogoutRequestHandler.class);

	private  SAML2GlobalLogoutRequestHandler samHanlder;

	public MySAML2GlobalLogoutRequestHandler(ProfileHandler samHanlder){
		setSamHanlder((SAML2GlobalLogoutRequestHandler)samHanlder);
	}


	public SAML2GlobalLogoutRequestHandler getSamHanlder() {
		return samHanlder;
	}

	public void setSamHanlder(SAML2GlobalLogoutRequestHandler samHanlder) {
		this.samHanlder = samHanlder;
	}


	private boolean redirectToLogin = true;

	public MetadataProvider getIdpMetadataProvider() {
		return getSamHanlder().getIdpMetadataProvider();
	}

	public void setIdpMetadataProvider(MetadataProvider idpMetadataProvider) {
		getSamHanlder().setIdpMetadataProvider(idpMetadataProvider);
	}

	public MetadataProvider getSpMetadataProvider() {
		return getSamHanlder().getSpMetadataProvider();
	}

	public void setSpMetadataProvider(MetadataProvider spMetadataProvider) {
		getSamHanlder().setSpMetadataProvider(spMetadataProvider);
	}

	public void processRequest(InTransport inTransport, OutTransport outTransport) throws ProfileException {
		String IDPGlobalLogoutRequestUrl;
		log.info("+++++++++++++++++++++ IDP+++++++++++++++++++++");
		HttpServletRequest request = ((HttpServletRequestAdapter)inTransport).getWrappedRequest();
		String idpEntityID = AccessEnforcer.getIdpEntityID(request);
		if (StringUtils.isEmpty(idpEntityID))
			idpEntityID = AccessEnforcer.getIdpEntityIdByCookie(request); 
		log.debug(StringUtils.format("idpEntityID is: %s", new Object[] { idpEntityID }));
		String binding = "urn:oasis:names:tc:SAML:2.0:bindings:HTTP-Redirect";
		try {
			IDPGlobalLogoutRequestUrl = getIDPGlobalLogoutRequestUrl(this.getIdpMetadataProvider(), idpEntityID, binding);
		} catch (MetadataProviderException e) {
			log.error("Could not get IDP GlobalLogoutRequestUrl, please check configuration.", (Throwable)e);
			throw new ProfileException("Could not get IDP GlobalLogoutRequestUrl, please check configuration.");
		} 
		((HttpServletResponseAdapter)outTransport).sendRedirect(IDPGlobalLogoutRequestUrl);
		SamlSession samlsession = ContextHolder.getContext();
		samlsession.WriteSessionInfo();
		if (samlsession != null && samlsession.getAttribute("_SSO_USER_PRINCIPAL_") != null) {
			SSOPrincipal ssoPrincipal = (SSOPrincipal)samlsession.getAttribute("_SSO_USER_PRINCIPAL_");
			ContextHolder.clearContext();
		} 
		log.info("+++++++++++++++++++++ IDP+++++++++++++++++++++");
	}

	private String getIDPGlobalLogoutRequestUrl(MetadataProvider idpMetadataProvider, String entityID, String binding) throws MetadataProviderException {
		if (idpMetadataProvider != null) {
			List gloServices;
			String redirectBindingUri = null;
			try {
				EntityDescriptor entityDescriptor = idpMetadataProvider.getEntityDescriptor(entityID);
				IDPSSODescriptor idpSSODescriptor = entityDescriptor.getIDPSSODescriptor("urn:oasis:names:tc:SAML:2.0:protocol");
				gloServices = idpSSODescriptor.getSingleLogoutServices();
			} catch (Exception e) {
				throw new MetadataProviderException("Could not get IDPSSODescriptor, please check configuration.");
			} 
			for (Iterator<SingleLogoutService> iterator = gloServices.iterator(); iterator.hasNext(); ) {
				SingleLogoutService service = iterator.next();
				String location = service.getLocation();
				if (service.getBinding().equals(binding)) {
					redirectBindingUri = location;
					break;
				} 
			} 
			StringBuffer buf = new StringBuffer();
			buf.append(redirectBindingUri);
			if (redirectBindingUri.indexOf('?') > 0) {
				buf.append('&');
			} else {
				buf.append('?');
			} 
			buf.append(StringUtils.format("redirectToLogin=%s", new Object[] { new Boolean(this.redirectToLogin) }));
			XMLObject xmlObj = this.getSpMetadataProvider().getMetadata();
			EntityDescriptor spEntity = (EntityDescriptor)xmlObj;
			try {
				buf.append(StringUtils.format("&entityID=%s", new Object[] { URLEncoder.encode(spEntity.getEntityID(), "UTF-8") }));
			} catch (UnsupportedEncodingException e) {
				throw new MetadataProviderException("failure to handle logout request.", e);
			} 
			return buf.toString();
		} 
		return null;
	}

	public boolean isRedirectToLogin() {
		return this.redirectToLogin;
	}

	public void setRedirectToLogin(boolean redirectToLogin) {
		this.redirectToLogin = redirectToLogin;
	}
}
