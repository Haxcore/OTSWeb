package com.supcon.mainFrame.config.sinopec;

import com.sinopec.siam.agent.common.ContextHolder;
import com.sinopec.siam.agent.common.SamlSession;
import com.sinopec.siam.agent.opensaml.CredentialFinder;
import com.sinopec.siam.agent.sp.handler.BaseProfileHandler;
import com.sinopec.siam.agent.spi.AuthenticationCallback;
import com.sinopec.siam.agent.spi.ChainAuthenticationCallback;
import com.sinopec.siam.agent.spi.ChainPostAuthenticationCallback;
import com.sinopec.siam.agent.spi.PostAuthenticationCallback;
import com.sinopec.siam.agent.spi.ResponseSecurityPolicy;
import com.sinopec.siam.agent.spi.impl.ResponseSecurityPolicyImpl;
import com.sinopec.siam.agent.web.AccessEnforcer;
import com.sinopec.siam.am.common.profile.ProfileException;
import com.sinopec.siam.am.common.profile.ProfileHandler;
import com.sinopec.siam.apache.log4j.Logger;
import com.sinopec.siam.opensaml.common.SAMLObject;
import com.sinopec.siam.opensaml.common.binding.BasicSAMLMessageContext;
import com.sinopec.siam.opensaml.common.binding.decoding.URIComparator;
import com.sinopec.siam.opensaml.saml2.binding.decoding.HTTPPostDecoder;
import com.sinopec.siam.opensaml.saml2.core.Assertion;
import com.sinopec.siam.opensaml.saml2.core.EncryptedAssertion;
import com.sinopec.siam.opensaml.saml2.core.Response;
import com.sinopec.siam.opensaml.saml2.core.Status;
import com.sinopec.siam.opensaml.saml2.encryption.Decrypter;
import com.sinopec.siam.opensaml.saml2.metadata.EntityDescriptor;
import com.sinopec.siam.opensaml.saml2.metadata.SPSSODescriptor;
import com.sinopec.siam.opensaml.saml2.metadata.provider.MetadataProvider;
import com.sinopec.siam.opensaml.saml2.metadata.provider.MetadataProviderException;
import com.sinopec.siam.opensaml.ws.message.MessageContext;
import com.sinopec.siam.opensaml.ws.message.decoder.MessageDecodingException;
import com.sinopec.siam.opensaml.ws.transport.InTransport;
import com.sinopec.siam.opensaml.ws.transport.OutTransport;
import com.sinopec.siam.opensaml.ws.transport.http.HTTPInTransport;
import com.sinopec.siam.opensaml.ws.transport.http.HTTPOutTransport;
import com.sinopec.siam.opensaml.ws.transport.http.HttpServletRequestAdapter;
import com.sinopec.siam.opensaml.ws.transport.http.HttpServletResponseAdapter;
import com.sinopec.siam.opensaml.xml.XMLObject;
import com.sinopec.siam.opensaml.xml.encryption.DecryptionException;
import com.sinopec.siam.opensaml.xml.security.SecurityException;
import com.sinopec.siam.opensaml.xml.security.credential.Credential;
import com.sinopec.siam.opensaml.xml.security.credential.UsageType;
import com.sinopec.siam.opensaml.xml.signature.SignatureValidator;
import com.sinopec.siam.opensaml.xml.util.XMLHelper;
import com.sinopec.siam.opensaml.xml.validation.ValidationException;
import com.sinopec.siam.utils.StringUtils;
import com.sinopec.siam.w3c.dom.Element;
import com.sinopec.siam.w3c.dom.Node;
import com.sinopec.siam.xml.security.signature.XMLSignatureException;
import java.io.IOException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import com.sinopec.siam.agent.sp.handler.*;

public class MySAML2AuthResponseHandler extends BaseProfileHandler {
  private static Logger log = Logger.getLogger(MySAML2AuthResponseHandler.class);
  
  public MySAML2AuthResponseHandler(ProfileHandler saml2AuthResponseHandler) {
	  this.setSaml2AuthResponseHandler((SAML2AuthResponseHandler)saml2AuthResponseHandler);
  }
  private SAML2AuthResponseHandler saml2AuthResponseHandler;
  public SAML2AuthResponseHandler getSaml2AuthResponseHandler() {
	return saml2AuthResponseHandler;
}

  public void setSaml2AuthResponseHandler(SAML2AuthResponseHandler saml2AuthResponseHandler) {
	  this.saml2AuthResponseHandler = saml2AuthResponseHandler;
  }  
  public DecryptorResolver getDecryptorResolver() {
	  return saml2AuthResponseHandler.getDecryptorResolver();
  }
  
  public void setDecryptorResolver(DecryptorResolver decryptorResolver) {
    this.saml2AuthResponseHandler.setDecryptorResolver(decryptorResolver);
  }
  
  public URIComparator getUriComparator() {
    return this.saml2AuthResponseHandler.getUriComparator();
  }
  
  public void setUriComparator(URIComparator uriComparator) {
    this.saml2AuthResponseHandler.setUriComparator(uriComparator);
  }
  
  public AuthenticationCallback getAuthenticationCallback() {
    return this.saml2AuthResponseHandler.getAuthenticationCallback();
  }
  
  public void setAuthenticationCallback(AuthenticationCallback authenticationCallback) {
    this.saml2AuthResponseHandler.setAuthenticationCallback(authenticationCallback);
  }
  
  public PostAuthenticationCallback getPostAuthenticationCallback() {
    return this.saml2AuthResponseHandler.getPostAuthenticationCallback();
  }
  
  public void setPostAuthenticationCallback(PostAuthenticationCallback postAuthenticationHandler) {
	  this.saml2AuthResponseHandler.setPostAuthenticationCallback(postAuthenticationHandler);
  }
  
  public String getStartPageUrl() {
    return this.saml2AuthResponseHandler.getStartPageUrl();
  }
  
  public void setStartPageUrl(String startPageUrl) {
	  this.saml2AuthResponseHandler.setStartPageUrl(startPageUrl);
  }
  
  public MetadataProvider getSpMetadataProvider() {
    return this.saml2AuthResponseHandler.getSpMetadataProvider();
  }
  
  public void setSpMetadataProvider(MetadataProvider spMetadataProvider) {
    this.saml2AuthResponseHandler.setSpMetadataProvider(spMetadataProvider);
  }
  
  public CredentialFinder getCredentialFinder() {
    return this.saml2AuthResponseHandler.getCredentialFinder();
  }
  
  public void setCredentialFinder(CredentialFinder credentialFinder) {
    this.saml2AuthResponseHandler.setCredentialFinder(credentialFinder);
  }
  
  public ResponseSecurityPolicy getResponseSecurityPolicy() {
    return this.saml2AuthResponseHandler.getResponseSecurityPolicy();
  }
  
  public void setResponseSecurityPolicy(ResponseSecurityPolicy responseSecurityPolicy) {
    this.saml2AuthResponseHandler.setResponseSecurityPolicy(responseSecurityPolicy);
  }
  
  public void processRequest(InTransport inTransport, OutTransport outTransport) throws ProfileException {
    BasicSAMLMessageContext messageContext = new BasicSAMLMessageContext();
 
    messageContext.setInboundMessageTransport(inTransport);
  
    try {
  
      Response response = decodeInboundMessage(messageContext);
      Status status = response.getStatus();
       if (status == null || !"urn:oasis:names:tc:SAML:2.0:status:Success".equals(status.getStatusCode().getValue()))
        throw new ProfileException(StringUtils.format("Authentication fail: SAML response status code: %s", new Object[] { status.getStatusCode().getValue() })); 
      List<Assertion> assertions = null;
       if (!isEncryptAssertion()) {
         assertions = response.getAssertions();
      } else {
         assertions = new ArrayList();
        for (Iterator<EncryptedAssertion> iterator = response.getEncryptedAssertions().iterator(); iterator.hasNext(); ) {
          EncryptedAssertion encryptedAssertion = iterator.next();
          Decrypter decrypter = this.getDecryptorResolver().getDescryptor();
          Assertion assertion = decrypter.decrypt(encryptedAssertion);
          assertion.getConditions().getNotBefore();
          assertions.add(assertion);
        } 
      } 
       this.getResponseSecurityPolicy().securityPolicy(response, assertions);
       if (isSignAssertion(response.getIssuer().getValue())) {
         for (Iterator<Assertion> iterator = assertions.iterator(); iterator.hasNext(); ) {
          Assertion assertion = iterator.next();
          veriftySAMLAssertionSignature(assertion);
          log.info(XMLHelper.prettyPrintXML((Node)assertion.getDOM()));
        } 
      } 
       this.getAuthenticationCallback().handle((HTTPInTransport)inTransport, (HTTPOutTransport)outTransport, response, assertions);
      this.getPostAuthenticationCallback().handle(((HttpServletRequestAdapter)inTransport).getWrappedRequest(), ((HttpServletResponseAdapter)outTransport).getWrappedResponse());
       HttpServletRequest request = ((HttpServletRequestAdapter)inTransport).getWrappedRequest();
      SamlSession samlsession = ContextHolder.getContext();
       String lastAccessURL = (String)samlsession.getAttribute("_LAST_ACCESS_URL");
      if (StringUtils.isEmpty(lastAccessURL)) {
        String msg = StringUtils.format("HttpSession attribute{%s} is %s", new Object[] { "__LAST_ACCESS_URL", lastAccessURL });
        log.debug(msg);
        if (StringUtils.isEmpty(this.getStartPageUrl())) {
          lastAccessURL = (String)samlsession.getAttribute("_LAST_ACCESS_URL");
        } else {
          lastAccessURL = this.getStartPageUrl();
        } 
        
        if(StringUtils.isEmpty(lastAccessURL)) {
        	lastAccessURL="/mainFrame";
        	
        }
      } 
       AccessEnforcer.setIdpEntityID(request, ((HttpServletResponseAdapter)outTransport).getWrappedResponse(), response.getIssuer().getValue());
      ((HttpServletResponseAdapter)outTransport).sendRedirect(lastAccessURL);
       return;
    } catch (MessageDecodingException e) {
      throw new ProfileException("Authentication fail: " + e.getMessage(), e);
    } catch (KeyStoreException e) {
      throw new ProfileException("Authentication fail: " + e.getMessage(), e);
    } catch (NoSuchAlgorithmException e) {
      throw new ProfileException("Authentication fail: " + e.getMessage(), e);
    } catch (CertificateException e) {
      throw new ProfileException("Authentication fail: " + e.getMessage(), e);
    } catch (SecurityException e) {
      throw new ProfileException("Authentication fail: " + e.getMessage(), e);
    } catch (IOException e) {
      throw new ProfileException("Authentication fail: " + e.getMessage(), e);
    } catch (DecryptionException e) {
      throw new ProfileException("Authentication fail: " + e.getMessage(), e);
    } catch (XMLSignatureException e) {
      throw new ProfileException("Authentication fail: " + e.getMessage(), e);
    } 
  }
  
  private Response decodeInboundMessage(BasicSAMLMessageContext messageContext) throws MessageDecodingException, SecurityException {
     HTTPPostDecoder decoder = new HTTPPostDecoder();
     decoder.setURIComparator(this.getUriComparator());
     decoder.decode((MessageContext)messageContext);
    SAMLObject smlObject = messageContext.getInboundSAMLMessage();
     Element dom = smlObject.getDOM();
    log.debug(XMLHelper.prettyPrintXML((Node)dom));
    if (smlObject instanceof Response) {
      Response response = (Response)smlObject;
       return response;
    } 
    throw new MessageDecodingException(StringUtils.format("Failure to case SAMLObject to Response, unkown SAMLObject type", new Object[] { smlObject.getClass() }));
  }
  
  private boolean isSignAssertion(String idpEntityId) {
    return (isWantAssertionsSigned() && isSignAssertionCert(idpEntityId));
  }
  
  private boolean isWantAssertionsSigned() {
    XMLObject xmlObj;
    try {
      xmlObj = this.getSpMetadataProvider().getMetadata();
    } catch (MetadataProviderException e) {
      log.error("Get SP metadata exception: ", (Throwable)e);
      return false;
    } 
    EntityDescriptor entityDescriptor = (EntityDescriptor)xmlObj;
    SPSSODescriptor spSSODescriptor = entityDescriptor.getSPSSODescriptor("urn:oasis:names:tc:SAML:2.0:protocol");
    return spSSODescriptor.getWantAssertionsSigned().booleanValue();
  }
  
  private boolean isSignAssertionCert(String idpEntityId) {
    List credentials = this.getCredentialFinder().getIDPCredentialsByEntityId(idpEntityId);
    for (Iterator<Credential> iterator = credentials.iterator(); iterator.hasNext(); ) {
      Credential credential = iterator.next();
      if (credential.getUsageType() == UsageType.SIGNING || credential.getUsageType() == UsageType.UNSPECIFIED)
        return true; 
    } 
    return false;
  }
  
  private boolean isEncryptAssertion() {
    XMLObject xmlObj;
    try {
      xmlObj = this.getSpMetadataProvider().getMetadata();
     } catch (MetadataProviderException e) {
      log.error("Get SP metadata exception: ", (Throwable)e);
      return false;
    } 
    EntityDescriptor entityDescriptor = (EntityDescriptor)xmlObj;
    String spEntityID = entityDescriptor.getEntityID();
    List credentials = this.getCredentialFinder().getSPCredentialsByEntityId(spEntityID);
     for (Iterator<Credential> iterator = credentials.iterator(); iterator.hasNext(); ) {
      Credential credential = iterator.next();
      if (credential.getUsageType() == UsageType.ENCRYPTION || credential.getUsageType() == UsageType.UNSPECIFIED) {
         return true;
      } 
    } 
    return false;
  }
  
  private void veriftySAMLAssertionSignature(Assertion assertion) throws XMLSignatureException {
    boolean signatual = false;
    List credentials = this.getCredentialFinder().getIDPCredentialsByEntityId(assertion.getIssuer().getValue());
    for (Iterator<Credential> iterator = credentials.iterator(); iterator.hasNext(); ) {
      Credential credential = iterator.next();
      if (credential.getUsageType() == UsageType.SIGNING || credential.getUsageType() == UsageType.UNSPECIFIED) {
        SignatureValidator signatualValidator = new SignatureValidator(credential);
        try {
          signatualValidator.validate((XMLObject)assertion.getSignature());
          signatual = true;
          break;
        } catch (ValidationException e) {
          signatual = false;
          log.error("assertion signatual failed.", (Throwable)e);
        } 
      } 
    } 
    if (!signatual)
      throw new XMLSignatureException("Signature did not validate against the credential's key"); 
  }
}
