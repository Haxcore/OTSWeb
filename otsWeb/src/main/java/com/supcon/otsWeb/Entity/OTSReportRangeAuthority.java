package com.supcon.otsWeb.Entity;

import javax.persistence.Entity;
import javax.persistence.Table;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.authorityObj.Entity.AuthorityParam;
 

@Entity
@Table
public class OTSReportRangeAuthority extends AuthorityItem {

	@Override
	public JSONArray getDataRangeList()
	{
		JSONArray ary = new JSONArray();
		
		JSONObject item = new JSONObject();
		item = new JSONObject();
		item.put("value", "0");
		item.put("name", "4000_08");
		ary.add(item);
		
		item = new JSONObject();
		item.put("value", "5");
		item.put("name", "z_0897");
		item.put("url", "/mainFrame/otsWeb/userControl/otsProjectRange.jsp");
		ary.add(item);
		return ary;
	}
	
	@Override
	public AuthorityItem CloneItemObject()  //待子类重写
	{
		return new OTSReportRangeAuthority();
	}
	
	@Override
    public AuthorityParam AuthorityParamCloneParam(JSONObject json) //待子类重写，用标识符判断子类信息？
	{
	 
		OTSReportRangeAuthorityParam aParam=new OTSReportRangeAuthorityParam();
		if(json!=null)
		{
			aParam.parseJSONObject(json);
		}
		//属性赋值?
    	return aParam;//返回子类转换为json返回到界面
	}
	
	
}
