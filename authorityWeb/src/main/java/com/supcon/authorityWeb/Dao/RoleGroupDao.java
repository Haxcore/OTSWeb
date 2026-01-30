package com.supcon.authorityWeb.Dao;



import java.io.Serializable;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.hibernate.Session;

import com.supcon.organizeEntity.RoleGroup;
import com.supcon.commonResource.Dao.BaseDao;
import com.supcon.organizeEntity.Employee;


public interface RoleGroupDao  extends BaseDao<RoleGroup> {

	public static String RootId="root";

	RoleGroup getRoot(HttpServletRequest request);

	List<RoleGroup> findRoleByUserID(String userId);

    Session getSession();

	Integer findCountBySql(String string, Object... params);

	List queryListByHql(String emId);
	
	List<RoleGroup> findRoleByDepID(String depId);

	List<RoleGroup> queryListByHql(Employee emp);
	
	
	RoleGroup getRoot(Session oSession,HttpServletRequest request);

	List<RoleGroup> findRoleByUserID(Session oSession,String userId);

	List<String> findRoleIDSByUserID(Session oSession, String userId);

	Integer findCountBySql(Session oSession, String string, Object... params);

	List queryListByHql(Session oSession,String emId);
	
	List<RoleGroup> findRoleByDepID(Session oSession,String depId);

	List<RoleGroup> queryListByHql(Session oSession,Employee emp);
	
	RoleGroup findById( Session oSession, Serializable id);
	
    void save(Session oSession,RoleGroup entity); 
    
    void delete(Session oSession,RoleGroup entity);  
    
    void update(Session oSession,RoleGroup entity);  
    
    List<RoleGroup> findByHQL(Session session,String hql);
    
    void saveOrUpdata(Session session,RoleGroup  entity); 
}
/*
 * public interface AuthorityMgr extends JpaRepository<Authority,Integer> {
 * 
 * 
 * 
 * }
 */
