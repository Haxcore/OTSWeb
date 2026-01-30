package com.supcon.organizeEntity;

import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityObj.Entity.AuthorityParam;;

@Entity
@Table
public class DegreeAuthorityParam extends AuthorityParam{

	@Override
	public void parseJSONObject(JSONObject paramObject) {
		// TODO Auto-generated method stub
		param = (String) paramObject.get("data")  ;
	}

	@Override
	public void parseParmeAndGetEmployeeRange(int dataRange, JSONObject ob)
	{
		
	}
	@Override
	public String getOriginalParam( )
	{
		return param;
	}
	
	@Override
	public JSONObject getJSONObject() {
		
		JSONObject jsonObject = new JSONObject();
		
		jsonObject.put("data", param);
		
		return jsonObject;
	}
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="DegreeParam_ID")
	@OrderColumn(name="DegreeParamIndex")
	private List<Employee> canOperaRangeList;
	
	@Lob
	private String param;
	
	public String getParam() {
		return param;
	}

	public void setParam(String param) {
		this.param = param;
	}
}
