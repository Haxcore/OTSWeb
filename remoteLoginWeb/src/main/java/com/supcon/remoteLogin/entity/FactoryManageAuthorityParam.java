package com.supcon.remoteLogin.entity;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Lob;

import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityObj.Entity.AuthorityParam;
 
 


@Entity
public class FactoryManageAuthorityParam extends AuthorityParam {

	public FactoryManageAuthorityParam()
	{
		
	}
	
	@Lob
	private String param;
	
	@Override
	public void parseJSONObject(JSONObject paramObject) {
		param = (String) paramObject.get("data");
	}

	@Override
	public JSONObject getJSONObject() {
		// TODO Auto-generated method stub
		JSONObject jsonObject = new JSONObject();
		jsonObject.put("data", param);
		return jsonObject;
	}
	
	public String getParam() {
		return param;
	}

	public void setParam(String param) {
		this.param = param;
	}
	

}
