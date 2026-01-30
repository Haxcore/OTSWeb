package com.supcon.authorityWeb.Entity.Param;

import javax.persistence.Entity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityObj.Entity.AuthorityParam;

@Entity
public class AddParam extends AuthorityParam{

	
	boolean addEnable;
	
	@Override
	public void parseJSONObject(JSONObject paramObject) {
		// TODO Auto-generated method stub
		this.addEnable=paramObject.getBoolean("addEnable");//
	}

	@Override
	public JSONObject getJSONObject() {
		// TODO Auto-generated method stub
		JSONObject json=new JSONObject();
		json.put("addEnable",addEnable);
		return json;
	}
	
}
