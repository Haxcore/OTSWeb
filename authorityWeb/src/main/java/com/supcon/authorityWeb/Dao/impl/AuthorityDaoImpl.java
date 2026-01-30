package com.supcon.authorityWeb.Dao.impl;


import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.query.Query;
import org.springframework.stereotype.Repository;

import com.supcon.authorityObj.Entity.Authority;
import com.supcon.authorityObj.Entity.AuthorityGroup;
import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.authorityWeb.Dao.AuthorityDao;
import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;

@Repository(value= "authorityDao")  
public class AuthorityDaoImpl extends BaseDaoImpl<Authority> implements AuthorityDao{

	@Override
	public AuthorityItem findAuthorityItemById(String id) {
		 return findAuthorityItemById(this.getSession(),id);
	}

	@Override
	public AuthorityGroup findAuthoityGroupByName() {
		// TODO Auto-generated method stub
		return null;//(AuthorityGroup) this.getSession().get( AuthorityItem.class, id);  
	}

	@Override
	public Authority findAuthorityByRoleIDandItemID(String itemId,String RoleId) {
		return findAuthorityByRoleIDandItemID(this.getSession(),itemId,RoleId);
	}

	@Override
	public List<Authority> getAuthorityIdList(String roleId) {
		
		return getAuthorityIdList(this.getSession(),roleId);
		
	}
	@Override
	public  List queryAuthorityBySQL(String sql, Object... objects) {
		@SuppressWarnings("unchecked")
		Query query=this.getSession().createSQLQuery(sql);
		//Query<Authority> query=this.getSession().createQuery("from authority left join rolegroup_employee on authority.Role_ID=rolegroup_employee.RoleGroup_id where Role_ID=?0");
		for (int i = 0; i < objects.length; i++) {
			query.setParameter(i,objects[i]);
		}
		return query.list();
	}

	@Override
	public AuthorityItem findAuthorityItemById(Session oSession, String id) {
		  return (AuthorityItem) oSession.get(AuthorityItem.class, id);  
	}

	@Override
	public  void save(Session session,Authority entity){
		 super.save(session, entity);
	 }

	@Override
	public Authority findAuthorityByRoleIDandItemID(Session oSession, String itemId, String RoleId) {

		// TODO Auto-generated method stub
		String hql="from Authority where AuthorityItem_ID=?0 and Role_ID=?1";
		
		Query<Authority> query=oSession.createQuery(hql);
		
		query.setParameter(0, itemId);
		query.setParameter(1, RoleId);

		List<Authority> aList=query.list();
		
		if(aList.size() == 0)
		{
			return null;
		}
		Authority auto=aList.get(0);  
		
		return (auto==null)?null:auto;
	}

	@Override
	public void saveOrUpdata(Session oSession, Authority entity) {

		super.saveOrUpdata(oSession,entity);

	}

	@Override
	public List<Authority> getAuthorityIdList(Session oSession, String roleId) {
		
 		String hqlString="from Authority where Role_ID=?0";
		Query<Authority> query=oSession.createQuery(hqlString);
		query.setParameter(0, roleId);
		List<Authority> authoList=query.list();
		return authoList;
	}
	
	@Override
	public void delete(Session oSession,Serializable id){
		super.delete(oSession, id);
	}


}
