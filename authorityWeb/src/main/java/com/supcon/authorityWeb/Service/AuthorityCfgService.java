package com.supcon.authorityWeb.Service;


import javax.servlet.http.HttpServletRequest;

import org.hibernate.Session;

import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.authorityObj.Entity.AuthorityGroup;
import com.supcon.authorityWeb.Dao.AuthorityDao;


public interface AuthorityCfgService extends BaseService<Authority>{

	/*
	 * @Autowired AuthorityItem authorityItem;
	 */
	public void updateAuthrityCfg(AuthorityGroup authrity);

	public Authority createAuthority(HttpServletRequest request,String data);

	public JSONObject queryParamData(HttpServletRequest request);

	public Authority createAuthority(Session session,HttpServletRequest request,String data);

}
