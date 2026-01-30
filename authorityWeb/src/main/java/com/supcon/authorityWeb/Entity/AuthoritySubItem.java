package com.supcon.authorityWeb.Entity;

import javax.persistence.Entity;
import javax.persistence.Table;

import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.authorityObj.Entity.AuthorityParam;
import com.supcon.authorityWeb.Entity.Param.AddParam;


@Entity
@Table
public class AuthoritySubItem extends AuthorityItem{
	
	@Override
	public AuthorityItem CloneItemObject()  //待子类重写
	{
		return new AuthoritySubItem();
	}
	@Override
    public AuthorityParam AuthorityParamCloneParam(JSONObject json) //待子类重写，用标识符判断子类信息？
	{
		System.out.println("subItem");
		AddParam aParam=new AddParam();
		if(json!=null)
		{
			aParam.parseJSONObject(json);
		}
		//属性赋值?
    	return aParam;//返回子类转换为json返回到界面
	}
}
