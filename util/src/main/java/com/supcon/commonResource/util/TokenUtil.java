package com.supcon.commonResource.util;

import java.util.Date;
import java.util.List;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;

/* 
TokenUtil
*/
public class TokenUtil {
	
	private static final String TOKEN_SECRET = "SupconOTSWeb";  // 设置签名私钥
	
	//生成token返回给客户端
	/**
	 *  iss (issuer)：发布者
	 *  sub (subject)：主题
	 *	iat (Issued At)：生成签名的时间
	 *	exp (expiration time)：签名过期时间
	 *	aud (audience)：观众，相当于接受者
	 *	nbf (Not Before)：生效时间
	 *	jti (JWT ID)：编号
	 * @param id
	 * @return
	 */
	public static String getToken(String id) {
		Date start = new Date();
		long currentTime = System.currentTimeMillis() + 24*60*60*30*1000;//一天有效时间
		Date end = new Date(currentTime);
		String token = "";
		
		token = JWT.create().withAudience(id).withIssuedAt(start).withExpiresAt(end)
				.withClaim("userName", id)
				.sign(Algorithm.HMAC256(TOKEN_SECRET));
		return token;
	}
	//token验证 验证不通过报错返回false
	public static Boolean checkToken(String token) {
		try {
			JWT.require(Algorithm.HMAC256(TOKEN_SECRET)).build().verify(token);
			return true;
		} catch (Exception e) {
			throw e;
		}
	}
	public static String getAudience(String token) {
		
		String audiParam=null;
		List<String> params=JWT.decode(token).getAudience();
		
		if(params.size()>0) {
			audiParam=params.get(0);
		}
		return audiParam;
	}
	public static String getTokenUserId() {
		String token = getToken();// 从 http 请求头中取出 token
		String userId = JWT.decode(token).getAudience().get(0);
		return userId;
	}
	
	//获取请求中的token
	public static String getToken() {
 		Cookie[] cook=getRequest().getCookies();
		if(cook==null) {
			return "";
		}
		String token="";
		for (Cookie cookie : cook) {
			if(cookie.getName().equals("token") && cookie.getValue() != null && !cookie.getValue().isEmpty() ) {
				token=cookie.getValue();
			}
			if(cookie.getName().equals("refreshToken") && cookie.getValue() != null && !cookie.getValue().isEmpty() ) {
				token=cookie.getValue();
			}
		}
		return token;
	}

	/**
	 * 获取request
	 * 
	 * @return
	 */
	public static HttpServletRequest getRequest() {
		ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder
				.getRequestAttributes();
		return requestAttributes == null ? null : requestAttributes.getRequest();
	}
}