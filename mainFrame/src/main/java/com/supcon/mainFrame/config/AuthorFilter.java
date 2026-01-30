package com.supcon.mainFrame.config;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.DistributionBase;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.util.RedisStringUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.multipart.commons.CommonsMultipartResolver;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.text.SimpleDateFormat;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Component
@WebFilter(value= {"/*"})
public class AuthorFilter implements Filter {

	public static final Logger LOGGER = LogManager.getLogger(AuthorFilter.class);
	
	@Override
	public void init(FilterConfig f) {

	}

	public boolean needToken(HttpServletRequest req)
	{
		
		if (req.getRequestURI().indexOf(".js") > 0 || req.getRequestURI().indexOf(".css") > 0
				|| req.getRequestURI().indexOf(".jsp") > 0 || req.getRequestURI().indexOf(".html") > 0
				|| req.getRequestURI().indexOf(".htm") > 0) {
			
			return false;
		}

		boolean isAjaxRequest = false;
		if (!(req.getHeader("x-requested-with") == null || req.getHeader("x-requested-with").isEmpty())
				&& req.getHeader("x-requested-with").equals("XMLHttpRequest")
		// &&

		// (req.getMethod() != null && req.getMethod().equals("POST"))

		) {
			isAjaxRequest = true;
		}
		if (req.getServletPath().equals("/home") 
				|| (req.getServletPath().equals("/login") && StringUtils.isEmpty(req.getHeader("userCode")))
				|| req.getServletPath().equals("/msc/fusionsite-are-basic/v1/app/login/account")
				|| req.getServletPath().equals("/getLoalApkCode") || req.getServletPath().equals("/checkNameExist")
				|| req.getServletPath().equals("/CommonResource/checkWebVersion")
				|| req.getServletPath().equals("/Organize/registerEmployee")
				|| req.getServletPath().equals("/Organize/queryDepartment")
				|| req.getServletPath().equals("/Organize/queryquarters")
				|| req.getServletPath().equals("/Organize/querypositionsystem")
				|| req.getServletPath().equals("/trainWeb/Course/gainStudentOTSTrainResult")
				|| req.getServletPath().equals("/trainWeb/Course/synGainStudentOTSScore")				
				|| req.getServletPath().equals("/Organize/getUserInfoByKey")
				|| req.getServletPath().equals("/OtsWeb/querySynOTSScore")
				|| req.getServletPath().equals("/OtsWeb/pushOTSScore")
				|| req.getServletPath().equals("/Organize/saasVerifyCheckToken")
				|| req.getServletPath().equals("/Organize/saasVerifyRefreshToken")				
				|| req.getServletPath().equals("/Organize/saasLogout")
				|| req.getServletPath().equals("/getLoginQRcode")
				|| req.getServletPath().equals("/qrCodeLoginPC")
				|| req.getServletPath().equals("/sendVerifyCode")
				|| req.getServletPath().equals("/inputVerifyCode")
				|| req.getServletPath().equals("/authorityWeb/getTaskNavAuthority")
				|| req.getServletPath().equals("/Organize/ysyVerifyCheckToken")
				) {
			return false;
		}
		return (isAjaxRequest);
		 
	}
	
	
	/**
	 * filter多线程，一个线程应答一个浏览器，与servlet同一线程
	 */
	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
	 
		JSONObject json=new JSONObject();
//
//		GlobalInfo.threadLocal.set(json);
		 
		WebApplicationContext wc = (WebApplicationContext) request.getServletContext()
				.getAttribute(WebApplicationContext.ROOT_WEB_APPLICATION_CONTEXT_ATTRIBUTE);
		
		HttpServletRequest req = (HttpServletRequest) request;
 
		HttpServletResponse rep = (HttpServletResponse)response;
		
		rep.setHeader("X-Content-Type-Options", "nosniff");//通知浏览器不要执行 MIME 类型嗅探（MIME sniffing），确保浏览器严格遵循服务器返回的内容类型
		rep.setHeader("X-XSS-Protection", "1; mode=block");//告诉浏览器启用内置的跨站脚本（XSS）过滤器，并在检测到有可能的 XSS 攻击时，阻止页面加载
		rep.setHeader("Server", ""); // 移除 Server 响应头,隐藏服务器端信息，使得潜在的攻击者难以确定服务器的具体类型和版本信息
		rep.addHeader("Content-Security-Policy","object-src 'self'");//只允许从同一源加载对象,减少潜在的跨站脚本攻击等安全风险，限制浏览器加载资源的来源，提高网站的安全性
		rep.addHeader("Referer-Policy","origin");//指示浏览器仅在请求的来源和目标站点相同时才发送 Referer 头部，而在跨源请求时不会包含完整 URL 路径,保护用户的隐私并减少信息泄露的风险
		rep.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");//适用于所有子域名，强制浏览器对所有同一主域下的请求都使用 HTTPS
		
		rep.setHeader("X-Permitted-Cross-Domain-Policies", "master-only");//用于控制 Flash 在加载跨域策略文件时的行为,只有主跨域策略文件会被加载
		rep.addHeader("X-Download-Options","noopen"); //禁止通过下载文件直接打开
		if(GlobalInfo.getSAMEORIGIN()){
			rep.setHeader("X-Frame-Options", "SAMEORIGIN");//表示只允许页面被嵌套在相同域名下的 frame 或 iframe 中
		}
		rep.addHeader("Access-Control-Allow-Origin","*"); //允许跨域请求
		
		String  acceptLanguage= req.getHeader("Ots-tpt-language");//zh-CN /en-US
		if(StringUtils.isNotBlank(acceptLanguage) && !acceptLanguage.equals("undefined") ){
			//中文
			if(acceptLanguage.equalsIgnoreCase("zh-CN") || acceptLanguage.equalsIgnoreCase("CN")){
				json.put("local", "CN" );
			}else{
				json.put("local", "EN" );
			}
			GlobalInfo.updateThreadLocal(json);
		}else{//全部请求都要设置cookie中的local//if(req.getRequestURI().indexOf(".jsp")>0)
			Cookie[] cookies = req.getCookies(); // 获取所有的Cookie数组

	        if (cookies != null) {
	            for (Cookie cookie : cookies) {
	                if ("local".equals(cookie.getName())) {
	                    String localValue = cookie.getValue(); // 获取名称为"local"的Cookie的值
	                    if(StringUtils.isNotBlank(localValue) &&  !localValue.equals("null")){
	                    	json.put("local", localValue );
		        			GlobalInfo.updateThreadLocal(json);
	                    }
	                    break;
	                }
	            }
	        }
		}
		//if(req.getParameter("_file") != null)//默认参数表示，该示该求求为文档访问请求，因此此处需要先从文件存储服务中下载文件
		{
			if (req.getRequestURI().indexOf(".pdf") > 0 || req.getRequestURI().indexOf(".mp4") > 0
					|| req.getRequestURI().indexOf(".m4v") > 0 || req.getRequestURI().indexOf(".avi") > 0
					|| req.getRequestURI().indexOf(".mov") > 0

					|| req.getRequestURI().indexOf(".pjp") > 0 || req.getRequestURI().indexOf(".pjpeg") > 0
					|| req.getRequestURI().indexOf(".jpg") > 0 || req.getRequestURI().indexOf(".jpeg") > 0
					|| req.getRequestURI().indexOf(".jfif") > 0 || req.getRequestURI().indexOf(".png") > 0
					|| req.getRequestURI().indexOf(".bmp") > 0

			) {

				try {
					if (wc.containsBean("distributionMinio")) {
						((DistributionBase) wc.getBean("distributionMinio"))
								.download(req.getRequestURI().replace("/mainFrame/Resource", ""));

					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
		if(req.getRequestURI().contains("accessToken")||req.getRequestURI().contains("accessSinOpecToken")) {
		    chain.doFilter(request, response);
		    return;
		}		

		//九江石化现场
		if(req.getServletPath().equals("/login")) {
			
			Enumeration<String> headerNames = req.getHeaderNames();
			Map<String,String> setHeaderMap = new HashMap<String,String>();
			while(headerNames.hasMoreElements()) {
				String key = headerNames.nextElement();
				String value = req.getHeader(key);
				setHeaderMap.put(key, value);
			}
			
			SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS");
			String exportExaminationReportTime = formatter.format(CommonHelper.getNew().getTime());
			String text=LangHelper.getMessage("z_0763")+exportExaminationReportTime+",";
	    	LOGGER.warn("-----test----"+text+" servlet Path is "+req.getServletPath()+", All messages in header of request is "+ setHeaderMap.toString());
	    	
			String usercode = setHeaderMap.get("usercode");
	    	if(StringUtils.isNotEmpty(usercode)) {
	    		//根据用户CODE返回token
				rep.sendRedirect("./mainFrame/login.jsp?jjshUserCode="+usercode);
				return;
	    	}		
			
		}
				
		String strKey = request.getParameter("token");
 
		if (strKey == null) {
		 
			try
			{
				CommonsMultipartResolver c =(CommonsMultipartResolver)wc.getBean("multipartResolver");
				
				if(c.isMultipart(req))
				{
				 	c.setDefaultEncoding("UTF-8");
				    c.setResolveLazily(true);
					MultipartHttpServletRequest mu = c.resolveMultipart(req);
					strKey = mu.getParameter("token");
					 
					request  = mu;
				}
				 
			}
			catch(Exception ep)
			{
				chain.doFilter(request, response);
				return;
			}
		}
		 
		if (StringUtils.isNotBlank(strKey)) {
			String ret = ((RedisStringUtil) wc.getBean("redisStringUtil")).get(strKey);

			if (ret != null) {
				JSONObject param = JSONObject.parseObject(ret);
				GlobalInfo.updateThreadLocal(param);
			} else {
				if(needToken(req))
				{
					//((HttpServletResponse) response).sendRedirect(((HttpServletRequest) request).getContextPath() + "/login");
					PrintWriter writer = null;
					OutputStreamWriter osw = null; 
					JSONObject errorJson=new JSONObject();
					errorJson.put("result", "Failed");
					errorJson.put("param", "Invalid Token");
					errorJson.put("error", "701");
	                try {
	                    osw = new OutputStreamWriter(response.getOutputStream(), "UTF-8");
	                    writer = new PrintWriter(osw, true);
	                    String jsonStr = errorJson.toJSONString();
	                    writer.write(jsonStr);
	                    writer.flush();
	                    writer.close();
	                    osw.close();
	                } catch (UnsupportedEncodingException e) {
	                	LOGGER.error(LangHelper.getMessage("z_0914"));
	                } catch (IOException e) {
	                	LOGGER.error(LangHelper.getMessage("z_0915"));
	                } finally { 
	                	if (null != writer) {
	                        writer.close();
	                    } if (null != osw) {
	                        osw.close();
	                    }
	                } 
	                return;
				}
				else
				{
					chain.doFilter(request, response);
				}
				
				return;
			}
			chain.doFilter(request, response);
		} else {
			if(needToken(req))
			{
				//((HttpServletResponse) response).sendRedirect(((HttpServletRequest) request).getContextPath() + "/login");
				PrintWriter writer = null;
				OutputStreamWriter osw = null; 
				JSONObject errorJson=new JSONObject();
				errorJson.put("result", "Failed");
				errorJson.put("param", "Token missing");
				errorJson.put("error", "701");
                try {
                    osw = new OutputStreamWriter(response.getOutputStream(), "UTF-8");
                    writer = new PrintWriter(osw, true);
                    String jsonStr = errorJson.toJSONString();
                    writer.write(jsonStr);
                    writer.flush();
                    writer.close();
                    osw.close();
                } catch (UnsupportedEncodingException e) {
                	LOGGER.error(LangHelper.getMessage("z_0914"));
                } catch (IOException e) {
                	LOGGER.error(LangHelper.getMessage("z_0915"));
                } finally { 
                	if (null != writer) {
                        writer.close();
                    } if (null != osw) {
                        osw.close();
                    }
                } 
			}
			else
			{
				chain.doFilter(request, response);
			}
			return;
		}

	}

}
