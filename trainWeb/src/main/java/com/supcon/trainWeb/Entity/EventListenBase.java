package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;

public class EventListenBase {

	public void run(WebReportEvent e, JSONObject p) {
		// TODO Auto-generated method stub
		
	}
	public EventListenBase(BaseDaoNoGenericsImp dao) {
		 this.dao = dao;
	 
	}
	protected BaseDaoNoGenericsImp dao;
}
