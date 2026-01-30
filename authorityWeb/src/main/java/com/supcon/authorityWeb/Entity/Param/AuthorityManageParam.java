package com.supcon.authorityWeb.Entity.Param;

import javax.persistence.Entity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityObj.Entity.AuthorityParam;

@Entity
public class AuthorityManageParam extends AuthorityParam{

	boolean hasPermisson;
	@Override
	public void parseJSONObject(JSONObject paramObject) {
		// TODO Auto-generated method stub
		this.hasPermisson=paramObject.getBoolean("hasPermisson");//
	}

	@Override
	public JSONObject getJSONObject() {
		// TODO Auto-generated method stub
		return null;
	}
	
}
