package com.supcon.authorityWeb.Dao.impl;


import java.util.List;

import org.hibernate.query.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.authorityWeb.Dao.AuthorityItemDao;
import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;

import net.bytebuddy.asm.Advice.This;

@Repository(value = "authorityItemDao")
public class AuthorityItemDaoImpl extends BaseDaoImpl<AuthorityItem> implements AuthorityItemDao{

	@Override
	public List queryByHql() {
		// TODO Auto-generated method stub
		Query queryRoleId=this.getSession().createSQLQuery("select rolegroup_id from rolegroup_employee where employee_id=?0");
		queryRoleId.setParameter(0, "");
		List<String> roleIdList=queryRoleId.list();
		Query query=this.getSession().createQuery("from authority left join rolegroup_employee on authority.Role_ID=rolegroup_employee.RoleGroup_id where Role_ID=?0");
		query.setParameter(0, "");
		return queryRoleId.list();
	
	}
	
	@Override
	public List findAllAuthorityItemCode(String hql) {
		@SuppressWarnings("unchecked")
		Query query=this.getSession().createSQLQuery(hql);
		return query.list();
	}

}
