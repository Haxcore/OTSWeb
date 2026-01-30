package com.supcon.authorityWeb.Dao;

import java.io.Serializable;
import java.util.List;

import org.hibernate.Session;

import com.supcon.authorityObj.Entity.Authority;
import com.supcon.authorityObj.Entity.AuthorityGroup;
import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.commonResource.Dao.BaseDao;


public interface AuthorityDao  extends BaseDao<Authority> {

	AuthorityItem findAuthorityItemById(String string);

	AuthorityGroup findAuthoityGroupByName();

	Authority findAuthorityByRoleIDandItemID(String itemId,String RoleId);

	List<Authority> getAuthorityIdList(String roleId);

	 List queryAuthorityBySQL(String hql, Object... params);
	 
	 AuthorityItem findAuthorityItemById(Session oSession,String string);
	 
	 void save(Session session,Authority entity);  
	 
	 Authority findAuthorityByRoleIDandItemID(Session oSession,String itemId,String RoleId);
	 
	 void saveOrUpdata(Session oSession,Authority entity); 
	 
	 List<Authority> getAuthorityIdList(Session oSession,String roleId);

	 void delete(Session oSession,Serializable id); 
}