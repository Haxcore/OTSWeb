package com.supcon.mainFrame.webserver;

import javax.jws.WebService;

/*
 * 注意：webservice 不能存在重名的接口
 * */
@WebService
public interface LoginCheck {
    boolean hasRight(String username,String rightcode);
	String loginCheck(String userName, String password, String certNumber);//新版本学员身份认证使用的接口
//  String loginCheck(String userName, String password);//旧版本的学员身份认证使用的接口
    String loginCheckLecture(String userName, String password);
    String loginCheckByCodeAndPwd(String code, String password);//登录接口
}
