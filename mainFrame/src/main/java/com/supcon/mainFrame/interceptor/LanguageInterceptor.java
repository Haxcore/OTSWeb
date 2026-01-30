package com.supcon.mainFrame.interceptor;

import java.util.Locale;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;
import org.springframework.web.servlet.support.RequestContextUtils;



/**
 * 语言拦截器

 *
 */

public class LanguageInterceptor  extends HandlerInterceptorAdapter{
	/**
     * Default name of the locale specification parameter: "locale".
     */
    public static final String DEFAULT_PARAM_NAME = "locale";
    private String paramName = DEFAULT_PARAM_NAME;
    
    public void setParamName(String paramName) {
        this.paramName = paramName;
    }
    public String getParamName() {
        return this.paramName;
    }

    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
    	//Locale newLocale = getLocale(request.getParameter(getParamName()));
    	Locale newLocale=request.getLocale();
        LocaleResolver localeResolver =   RequestContextUtils.getLocaleResolver(request);
        
        if(newLocale!=null) 
        {
          localeResolver.setLocale(request, response, newLocale);
        }
        
        return true;
    }
    

    //根据language 获取Locale
    public static Locale getLocale(String language){
    	if(language==null) {
    		return new Locale("en", "US");
    	}
    	Locale locale=(language=="zh")?new Locale("zh", "CN"):new Locale("en", "US");
        return locale;
    }
}
/*
 
 从国际化资源配置文件中根据key获取value  方法一
     * @param request
     * @param key
     * @return
     
    public static String getMessage(HttpServletRequest request, String key){
        Locale currentLocale = RequestContextUtils.getLocale(request);
        String lang = currentLocale.getLanguage();
        ResourceBundle bundle = ResourceBundle.getBundle("messages_"+lang, currentLocale);
        return bundle.getString(key);
    }
    /**
     从国际化资源配置文件中根据key获取value  方法二
     * @param request
     * @param key
     * @return
    
    public static String getMessage2(HttpServletRequest request, String key){
        RequestContext requestContext = new RequestContext(request);
        String value = requestContext.getMessage(key);
        return value;
    }
    
    
    @RequestMapping("/user")
    public ModelAndView getUsers(HttpServletRequest request){
        List<VoUser> userList = userService.getUsers();
        
         ModelAndView mv =  new ModelAndView();
         
         //从message中获取文字
         //String showUserInfo = getMessage(request, "showUserInfo");
         String showUserInfo = getMessage2(request, "showUserInfo");
         
         mv.addObject("showUserInfo", showUserInfo);
         mv.addObject("userList", userList);
         mv.setViewName("user");
         return mv;
    }
 
 */