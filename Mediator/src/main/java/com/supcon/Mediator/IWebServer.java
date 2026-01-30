package com.supcon.Mediator;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import com.alibaba.fastjson.JSONArray;
import com.supcon.authorityObj.Entity.AuthorityGroup;

public interface IWebServer {

	void getLeftMenu(HttpServletRequest request,JSONArray oJSONArray);
	AuthorityGroup init();//插件初始化返回权限组
	List<Object> initDictionary();
	Object initJobTask();//调度任务，返回任务集合
}

 
