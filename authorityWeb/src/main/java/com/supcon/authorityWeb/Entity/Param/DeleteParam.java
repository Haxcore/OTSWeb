package com.supcon.authorityWeb.Entity.Param;

import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityObj.Entity.AuthorityParam;

public class DeleteParam extends AuthorityParam{

	@Override
	public void parseJSONObject(JSONObject paramObject) {
		// TODO Auto-generated method stub
		  deleteEnable=paramObject.getBoolean("deleteEnable");
	}
	
	boolean deleteEnable;

	@Override
	public JSONObject getJSONObject() {
		// TODO Auto-generated method stub
		return null;
	}
}
