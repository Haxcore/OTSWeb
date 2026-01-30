package com.supcon.authorityWeb.Service.impl;

import java.util.List;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jackson.JsonObjectDeserializer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.authorityObj.Entity.AuthorityGroup;
import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.authorityObj.Entity.AuthorityParam;
import com.supcon.authorityWeb.Dao.AuthorityDao;
import com.supcon.authorityWeb.Dao.AuthorityItemDao;
import com.supcon.authorityWeb.Entity.AuthoritySubItem;
import com.supcon.authorityWeb.Server.AuthorityServer;
import com.supcon.authorityWeb.Service.AuthorityCfgService;
import com.supcon.authorityWeb.Service.AuthorityMgrService;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.Dao.BaseDao;

@Service(value = "authorityCfgService")  
@Transactional  
public class AuthorityCfgServiceImpl extends BaseServiceImpl<Authority> implements AuthorityCfgService{

	@Autowired
	private AuthorityDao authoritydao;
	@Autowired
	private AuthorityItemDao authorityItemdao;
	@Autowired
	AuthorityMgrService authorityMgrService;
	
	@Resource(name="authorityDao")
	public void setDao(BaseDao<Authority> dao) {
		super.setDao(dao); 
	}

	
	@Override
	public void updateAuthrityCfg(AuthorityGroup authrity) {
		// TODO Auto-generated method stub
	}

	/**
	 *	创建权限
	 *  param id 权限项ID
	 */
	@Override
	public Authority createAuthority(HttpServletRequest request,String id) {
		//根据权限项id创建权限
		//String itemId=request.getParameter("id");
		//权限项赋值
		AuthorityItem aItem=authoritydao.findAuthorityItemById(id);
		if(aItem==null)
		{
		// TODO: handle exception
			return null;
		}
		Authority authority=aItem.createAuthority(null);//为authority中的authorityItem与Param赋值
		return authority;
	}
	/**
	 *	查询参数
	 */
	@Override
	public JSONObject queryParamData(HttpServletRequest request) {
		//解析传入的json参数获取param
		String itemID=request.getParameter("itemId");
		
	 
		String roleID=request.getParameter("roleId");
		//多表联合查询获取Authority对象
		Authority authority=authoritydao.findAuthorityByRoleIDandItemID(itemID,roleID);
		
		if(authority == null)
		{
		return	OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_595")+"");
			
		}
		AuthorityParam aParam=authority.getoAuthorityParam();
		JSONObject jsonObject = new JSONObject();
		if(aParam==null) { 
			return jsonObject;
			};
		jsonObject=aParam.getJSONObject();
	    return jsonObject;
	}


	@Override
	public Authority createAuthority(Session session, HttpServletRequest request, String id) {
		//权限项赋值
		AuthorityItem aItem=authoritydao.findAuthorityItemById(session,id);
		if(aItem==null)
		{
		// TODO: handle exception
			return null;
		}
		Authority authority=aItem.createAuthority(null);//为authority中的authorityItem与Param赋值
		return authority;
	}
}
