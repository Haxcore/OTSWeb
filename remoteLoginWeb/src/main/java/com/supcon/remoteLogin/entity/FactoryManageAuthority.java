package com.supcon.remoteLogin.entity;
import javax.persistence.Entity;
import javax.persistence.Table;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.authorityObj.Entity.AuthorityParam;

@Entity
@Table
public class FactoryManageAuthority extends AuthorityItem {

	@Override
	public AuthorityItem CloneItemObject()  //待子类重写
	{
		return new FactoryManageAuthority();
	}
	
	@Override
	public JSONArray getDataRangeList()
	{
		JSONArray ary = new JSONArray();
		
		JSONObject item = new JSONObject();
		item = new JSONObject();
		item.put("value", "0");
		item.put("name", "x_0004");
		ary.add(item);
		
		item = new JSONObject();
		item.put("value", "5");
		item.put("name", "z_0897");
		item.put("url", "/mainFrame/remoteLoginWeb/userControl/FactoryManageAuthorityParam.jsp");
		ary.add(item);
		return ary;
	}
	
	@Override
    public AuthorityParam AuthorityParamCloneParam(JSONObject json) //待子类重写，用标识符判断子类信息？
	{
	 
		FactoryManageAuthorityParam aParam=new FactoryManageAuthorityParam();
		if(json!=null)
		{
			aParam.parseJSONObject(json);
		}
		//属性赋值?
    	return aParam;//返回子类转换为json返回到界面
	}
	
	
}
