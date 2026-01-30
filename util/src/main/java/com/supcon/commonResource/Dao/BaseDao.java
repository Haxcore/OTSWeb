package com.supcon.commonResource.Dao;
import java.io.Serializable;  
import java.util.List;  
  
/** 
 * BaseDAO 定义DAO的通用操作 
 *  
 * @author Monday 
 */  
public interface BaseDao<T> {  
  
    public void save(T entity);  
  
    public void update(T entity);  
    public void delete(T entity);  
    public void delete(Serializable id);  
  
    public T findById(Serializable id);  
  
    public void saveOrUpdata(T entity); 
	public List<T> findByHQL(String hql,int  nStartIndex, int nMaxRows, Object... params);
	public   Object findCountByHQL(String hql,  Object... params);
	public T findByHql(String hql,Object... params);
	public List<T> findByHQL(String hql);
	public int findCountBySQL(String sql);
}  