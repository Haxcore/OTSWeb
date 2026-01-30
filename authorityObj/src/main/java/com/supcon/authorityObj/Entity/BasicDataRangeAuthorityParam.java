package com.supcon.authorityObj.Entity;

import javax.persistence.Entity;
import javax.persistence.Lob;
import javax.persistence.Table;

import com.alibaba.fastjson.JSONObject;

@Entity
@Table
public class BasicDataRangeAuthorityParam extends AuthorityParam {

	@Lob
	private String param;
	public String getOriginalParam()
	{
		return param;
	}
	@Override
	public void parseJSONObject(JSONObject paramObject) {
		// TODO Auto-generated method stub
		param  = (String) paramObject.get("data")  ;
	}
	@Override 
	public void parseParmeAndGetEmployeeRange(int dataRange, JSONObject ob)
	{
		
	}
	@Override
	public JSONObject getJSONObject() {
		// TODO Auto-generated method stub
		JSONObject jsonObject = new JSONObject();
		 
		jsonObject.put("data", param);
		return jsonObject;
	}

}
