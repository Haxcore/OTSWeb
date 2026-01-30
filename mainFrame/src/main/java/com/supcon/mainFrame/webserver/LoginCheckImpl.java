package com.supcon.mainFrame.webserver;


import javax.jws.WebService;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.ContextLoaderListener;

import com.alibaba.fastjson.JSONObject;
import com.supcon.mainFrame.server.MediatorServer;

 
@Service
@WebService(endpointInterface = "com.supcon.mainFrame.webserver.LoginCheck")
public class LoginCheckImpl implements LoginCheck {
 
    @Autowired
    MediatorServer mediatorServer;
    
    
    @Override
    public boolean hasRight(String userName, String rightcode) {
        
        mediatorServer=ContextLoaderListener.getCurrentWebApplicationContext().getBean(MediatorServer.class);
        
        return mediatorServer.hasAuthority(userName, rightcode);
    }
        
    @Override
    public String loginCheck(String userName, String password,String certNumber) {
        //验证客户端发来的账号密码
        mediatorServer=ContextLoaderListener.getCurrentWebApplicationContext().getBean(MediatorServer.class);
        
        String id= null;
        if(StringUtils.isNotBlank(userName) && StringUtils.isNotBlank(password)) {
            id=mediatorServer.CheckUser(userName,password);
        }
        if(StringUtils.isBlank(id) && StringUtils.isNotBlank(userName) && StringUtils.isNotBlank(certNumber)) {
            id=mediatorServer.CheckCertUser(userName,certNumber);
        }
        
        if(id!=null)
        {
            return id;
        }
        return null;
    }
    
    /*@Override
    public String loginCheck(String userName, String password) {
        //验证客户端发来的账号密码
        mediatorServer=ContextLoaderListener.getCurrentWebApplicationContext().getBean(MediatorServer.class);
        
        String id= null;
        if(StringUtils.isNotBlank(userName) && StringUtils.isNotBlank(password)) {
            id=mediatorServer.CheckUser(userName,password);
        }        
        if(id!=null)
        {
            return id;
        }
        return null;
    }*/

	@Override
	public String loginCheckLecture(String userName, String password) {
		mediatorServer=ContextLoaderListener.getCurrentWebApplicationContext().getBean(MediatorServer.class);

		String id= null;
		if(StringUtils.isNotBlank(userName) && StringUtils.isNotBlank(password)) {
			id=mediatorServer.CheckLecturer(userName,password);
		}        
		if(id!=null)
		{
			return id;
		}
		return null;
	}

	@Override
	public String loginCheckByCodeAndPwd(String code, String password) {

		//验证客户端发来的账号密码
		mediatorServer=ContextLoaderListener.getCurrentWebApplicationContext().getBean(MediatorServer.class);

		JSONObject userObj = new JSONObject();
		
		String id= null;
		if(StringUtils.isNotBlank(code) && StringUtils.isNotBlank(password)) {
			userObj=mediatorServer.loginCheckByCodeAndPwd(code,password);
		}
		
		if(userObj !=null)
		{
			return userObj.toJSONString();
		}
		
		return null;

	}
}