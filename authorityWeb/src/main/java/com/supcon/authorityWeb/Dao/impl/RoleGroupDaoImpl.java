	package com.supcon.authorityWeb.Dao.impl;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.query.Query;
import javax.servlet.http.HttpServletRequest;

import org.hibernate.Session;
import org.springframework.stereotype.Repository;


import com.supcon.authorityWeb.Dao.RoleGroupDao;
import com.supcon.organizeEntity.RoleGroup;
import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeWeb.dao.DepartmentDao;

    @Repository(value = "roleGroupDao")
public class RoleGroupDaoImpl extends BaseDaoImpl<RoleGroup> implements RoleGroupDao{

	
	@Override
	public RoleGroup getRoot(HttpServletRequest request) {
		 return getRoot(this.getSession(),request);
	}

	@Override
	public List<RoleGroup> findRoleByUserID(String userId) {
		return findRoleByUserID(this.getSession(),userId);
	}

	@Override
	public Integer findCountBySql(String sql, Object... params) {
		return findCountBySql(this.getSession(),sql, params);
	}
	@Override
	public List<String> queryListByHql(String emId) {
		return queryListByHql(this.getSession(),emId);
	}

	@Override
	public List<RoleGroup> findRoleByDepID(String depId) {
		return findRoleByDepID(this.getSession(),depId);
	}

	@Override
	public List<RoleGroup> queryListByHql(Employee emp) {
		return queryListByHql(this.getSession(),emp);
	}

	@Override
	public RoleGroup getRoot(Session oSession, HttpServletRequest request) {
		RoleGroup oRoot = oSession.get(RoleGroup.class, RoleGroupDao.RootId);
		if(oRoot == null)
		{
			oRoot = new RoleGroup();
			oRoot.setId(DepartmentDao.RootId);
			oRoot.setName("auto_594");
			oRoot.setCode("");
			oSession.save(oRoot);
			
		}
		return oRoot;
	}

	@Override
	public List<RoleGroup> findRoleByUserID(Session oSession, String userId) {
		List<String> roleId=oSession.createSQLQuery("select RoleGroup_id from rolegroup_employee where employee_id=?0").setParameter(0, userId).list();
		List<RoleGroup> roleGroups=new ArrayList<>();
		for (String rid : roleId) {
			RoleGroup rg=oSession.get(RoleGroup.class, rid);
			roleGroups.add(rg);
		}
		return roleGroups;
	}
	@Override
	public List<String> findRoleIDSByUserID(Session oSession, String userId) {

		return oSession.createSQLQuery("select RoleGroup_id from rolegroup_employee where employee_id=?0").setParameter(0, userId).getResultList();
	}

	@Override
	public Integer findCountBySql(Session oSession, String string, Object... params) {

		Query query = oSession.createSQLQuery(string);
		for (int i = 0; params != null && i < params.length; i++) {  
			query.setParameter(i, params[i].toString());  
		}  
		String cString= query.getSingleResult().toString();
		int count=Integer.parseInt(cString);
		return count;
	}

	@Override
	public List queryListByHql(Session oSession, String emId) {
		@SuppressWarnings("unchecked")
		Query<String> query=oSession.createSQLQuery("Select RoleGroup_id from rolegroup_employee where employee_id=?0");
		query.setParameter(0, emId);
		return query.list();
	}

	@Override
	public List<RoleGroup> findRoleByDepID(Session oSession, String depId) {
		@SuppressWarnings("unchecked")
		/*List<String> rgsDepIdList=	this.getSession().createSQLQuery("select RoleGroup_id from rolegroup_department where department_id=?0").setParameter(0, depId).list();
		List<RoleGroup> roleGroups=new ArrayList<>();
		for (String rid : rgsDepIdList) {
			//RoleGroup rg=this.getSession().get(RoleGroup.class, rid);
			List<RoleGroup> query=this.getSession().createQuery("from RoleGroup as Rg where Rg.id=\'"+rid+"\'").list();
			roleGroups.add(query.get(0));
		}				*/
		List<RoleGroup> roleGroups=oSession.createQuery("Select Rg  from RoleGroup  Rg  left join Rg.departmentList dep where dep.id=\'"+depId+"\'").list();
		return roleGroups;
	}

	@Override
	public List<RoleGroup> queryListByHql(Session oSession, Employee emp) {

		
		String userId=emp.getId();
		String depId=emp.getDepartment().getId();
		//String positionId=emp.getQuarters().getId();
/*		List<RoleGroup> roleGroups=this.getSession().createQuery("Select distinct Rg from RoleGroup Rg,Department D,Employee E,Visitor V,VisitorCompany VC,Quarters Q where "
				+ "((E.id=\'"+userId+"\' and E in elements(Rg.employeeList)) or (D in elements(Rg.departmentList) and D.id=\'"+depId+"\' ))"
				+ "or (( V in elements(Rg.visitorList) and V.id=\'"+userId+"\' ) or (VC in elements(Rg.visitorCompanyList) and VC.id=\'"+depId+"\' )) "
				+ "or (Q in elements(Rg.quarterList) and  Q.id=\'"+positionId+"\' )").list();*/
		
		String hql="Select distinct Rg  from RoleGroup  Rg ";
		if(emp.getQuarters()!=null) {
			hql+="left join Rg.employeeList e ";
			hql+="left join Rg.departmentList dep ";
			hql+="left join Rg.quarterList q ";
			hql+="where e.id=\'"+userId+"\' or dep.id=\'"+depId+"\' or q.id=\'"+emp.getQuarters().getId()+"\'";
		}else {
			hql+="left join Rg.visitorList e  ";
			hql+="left join Rg.visitorCompanyList dep ";
			hql+="where e.id=\'"+userId+"\' or dep.id=\'"+depId+"\'";
		}
		List<RoleGroup> roleGroups=oSession.createQuery(hql).list();
		/*
		 * List<RoleGroup> roleGroups1=this.getSession().
		 * createQuery("Select distinct Rg from RoleGroup Rg,Department D,Employee E,Visitor V,VisitorCompany VC,Quarters Q where "
		 * + "(E.id=\'"+userId+"\' and E in elements(Rg.employeeList))").list();
		 * findRoleByDepID(String depId); List<RoleGroup> roleGroups2=this.getSession().
		 * createQuery("Select distinct Rg from RoleGroup Rg,Department D,Employee E,Visitor V,VisitorCompany VC,Quarters Q where "
		 * + "(D.id=\'"+depId+"\' and D in elements(Rg.departmentList))").list();
		 * List<RoleGroup> roleGroups3=this.getSession().
		 * createQuery("Select distinct Rg from RoleGroup Rg,Department D,Employee E,Visitor V,VisitorCompany VC,Quarters Q where "
		 * + "(V.id=\'"+userId+"\' and V in elements(Rg.visitorList))").list();
		 * List<RoleGroup> roleGroups4=this.getSession().
		 * createQuery("Select distinct Rg from RoleGroup Rg,Department D,Employee E,Visitor V,VisitorCompany VC,Quarters Q where "
		 * + "(VC.id=\'"+depId+"\' and VC in elements(Rg.visitorCompanyList))").list();
		 * List<RoleGroup> roleGroups5=this.getSession().
		 * createQuery("Select distinct Rg from RoleGroup Rg,Department D,Employee E,Visitor V,VisitorCompany VC,Quarters Q where "
		 * + "(Q.id=\'"+positionId+"\' and Q in elements(Rg.quarterList))").list();
		 */
		return roleGroups;
	}
	
	@Override
	public void delete( Session oSession, RoleGroup entity) {
		super.delete(oSession,entity);
	}
	
	@Override
	public RoleGroup findById( Session oSession, Serializable id) {
		return super.findById(oSession,id);
	}

	@Override
	public void save(Session oSession, RoleGroup entity) {
		 super.save(oSession,entity);
	}

	@Override
	public void update(Session oSession, RoleGroup entity) {
		 super.update(oSession,entity);
	}
	
	@Override
	public List<RoleGroup> findByHQL(Session session,String hql){
       return super.findByHQL(session, hql);
	}

	@Override
	public void saveOrUpdata(Session oSession, RoleGroup entity) {
		 super.save(oSession, entity);
	}


}
