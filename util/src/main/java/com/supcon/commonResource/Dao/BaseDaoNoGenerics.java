package com.supcon.commonResource.Dao;

import java.io.Serializable;
import java.util.List;

import org.hibernate.Session;

public interface BaseDaoNoGenerics {
	
    public <T> void save(T entity);    
    public <T> void update(T entity);  
    public <T> void delete(T entity);  
	public <T> List<T> findByHQL(String hql,Class<T> entity);
    public <T> T findById(Serializable id,Class<T> entity);
	Object findCountByHQL(String hql, Object[] params);
	
	public <T> void save(Session session,T entity);    
	public <T> void update(Session session,T entity);  
	public <T> void delete(Session session,T entity);  
	public <T> List<T> findByHQL(Session session,String hql,Class<T> entity);
	public <T> T findById(Session session,Serializable id,Class<T> entity);
	Object findCountByHQL(Session session,String hql, Object... params);
	public <T> List<T> findByHQL(Session session, String hql, Class<T> entity, Object... params);
	public <T> List<T> findBySQL(Session session, String sql, Class<T> entity, Object... params);
	public <T> T findByPrimaryParamater(Session session, String hql, Class<T> entity, Object... params);
	public int executeSQL(Session session, String sql);
	public <T> List<T> findPartPageByHQL(Session session, String hql, Class<T> entity, int nStartIndex, int nMaxRows, Object... params);
	public int getMaxColumnCode(Session session, String sql);
	public int findCount(String hql, Object[] params);
	public Session  getSession();
}
