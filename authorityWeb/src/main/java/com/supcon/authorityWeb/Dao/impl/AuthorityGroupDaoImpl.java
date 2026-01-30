package com.supcon.authorityWeb.Dao.impl;

import static org.junit.Assert.assertNotNull;

import java.util.List;

import org.hibernate.query.Query;
import org.springframework.stereotype.Repository;

import com.supcon.authorityObj.Entity.AuthorityGroup;

import com.supcon.authorityWeb.Dao.AuthorityGroupDao;

import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;

@Repository(value = "authorityGroupDao")  
public class AuthorityGroupDaoImpl extends BaseDaoImpl<AuthorityGroup> implements AuthorityGroupDao{

	@Override
	public AuthorityGroup findPluginAuthorityGroup(String PluginName) {
		// TODO Auto-generated method stub
	   Query<AuthorityGroup> query=this.getSession().createQuery("from AuthorityGroup where des=?0");//?号作废改为：name或者：index
		
	   query.setParameter(0,PluginName);
	   
	   List<AuthorityGroup> agList=query.list();
	   
	   if(agList.isEmpty())
	   {
		   return null;
	   }
	   
	   return agList.get(0);
	}


}
