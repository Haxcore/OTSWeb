package com.supcon.authorityObj.Entity;

import javax.persistence.Entity;
import javax.persistence.Table;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
 
@Entity
@Table
public class BasicDataRangeAuthorityItem extends AuthorityItem {
	@Override
	public JSONArray getDataRangeList()
	{
		 
		JSONArray ret = new JSONArray();
		super.insertBasicDepRange(ret);
		return ret;
	}
	
	@Override
    public AuthorityParam AuthorityParamCloneParam(JSONObject json) //待子类重写，用标识符判断子类信息？
	{
	 
		BasicDataRangeAuthorityParam aParam=new BasicDataRangeAuthorityParam();
		if(json!=null)
		{
			aParam.parseJSONObject(json);
		}
		//属性赋值?
    	return aParam;//返回子类转换为json返回到界面
	}
	
	
}
