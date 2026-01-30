package com.supcon.authorityWeb.Entity.Param;

import javax.persistence.Entity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityObj.Entity.AuthorityParam;
@Entity
public class MemberManageParam extends AuthorityParam{

	String departmentName;
	String employeeName;
	@Override
	public void parseJSONObject(JSONObject paramObject) {
		// TODO Auto-generated method stub
		this.departmentName=paramObject.getString("departmentName");//
		this.employeeName=paramObject.getString("employeeName");//
	}

	@Override
	public JSONObject getJSONObject() {
		// TODO Auto-generated method stub
		// TODO Auto-generated method stub
		JSONObject json=new JSONObject();
		json.put("departmentName",departmentName);
		json.put("employeeName",employeeName);
		return json;
	}

}
