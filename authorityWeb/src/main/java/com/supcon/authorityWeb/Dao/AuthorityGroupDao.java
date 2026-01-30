package com.supcon.authorityWeb.Dao;

import com.supcon.authorityObj.Entity.AuthorityGroup;
import com.supcon.commonResource.Dao.BaseDao;

public interface  AuthorityGroupDao extends BaseDao<AuthorityGroup>  {


	AuthorityGroup findPluginAuthorityGroup(String PluginName);

}
