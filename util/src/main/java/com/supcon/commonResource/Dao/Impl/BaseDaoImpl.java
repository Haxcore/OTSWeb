package com.supcon.commonResource.Dao.Impl;
import java.io.Serializable;  
import java.lang.reflect.ParameterizedType;  
import java.util.List;  
  
import javax.annotation.Resource;  
  
import org.hibernate.query.Query;
import org.hibernate.Session;  
import org.hibernate.SessionFactory;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.supcon.commonResource.Dao.BaseDao;  

  
/** 
 * BaseDaoImpl 定义DAO的通用操作的实现 
 *  
 * @author Monday 
 */  
@SuppressWarnings("unchecked")  
public class BaseDaoImpl<T> implements BaseDao<T> {  
  
    private Class<T> clazz;  
  
    /** 
     * 通过构造方法指定DAO的具体实现类 
     */  
    public BaseDaoImpl() {  
        ParameterizedType type = (ParameterizedType) this.getClass().getGenericSuperclass();  
        clazz = (Class<T>) type.getActualTypeArguments()[0];  
        System.out.println("The real implementation class of DAO is: " + this.clazz.getName());  
    }  
  
    /** 
     * 向DAO层注入SessionFactory 
     */  
    @Resource  
    private SessionFactory sessionFactory;  
  
    /** 
     * 获取当前工作的Session 
     */  
    public Session getSession() {  
        return this.sessionFactory.getCurrentSession();  
    }  
  
    public void save(T entity) {  
    	save(this.getSession() ,entity);  
    }  
  
    public void update(T entity) {  
    	update(this.getSession() ,entity);  
    }  
    
    public void save(Session oSession,T entity) {  
    	oSession.save(entity);  
    }  
  
    public void update(Session oSession,T entity) {  
    	oSession.update(entity);  
    }  
    
    public void delete(T entity) {  
        this.getSession().delete(entity);  
    }  
    
    public void delete(Session oSession,T entity) {  
    	oSession.delete(entity);  
    }  
  
    
  
    public void delete(Serializable id) {  
    	delete(this.getSession(),id);  
    }  
    
    public void delete(Session oSession,Serializable id) {  
    	oSession.delete(this.findById(id));  
    }  
    
    public void saveOrUpdata(T entity) {
    	saveOrUpdata(this.getSession(),entity); 
    }
	
	public void saveOrUpdata(Session oSession,T entity) {
		oSession.saveOrUpdate(entity); 
	}
	
    //@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public T findById(Serializable id) {  
        return (T) this.getSession().get(this.clazz, id);  
    }  
  
    public T findById( Session oSession, Serializable id) {  
        return (T) oSession.get(this.clazz, id);  
    }  
    
    @SuppressWarnings("deprecation")
	public List<T> findByHQL(String hql,int  nStartIndex, int nMaxRows, Object... params) {  
                
        return findByHQL(this.getSession(),hql,nStartIndex,nMaxRows,params);  
    }  
    
    @SuppressWarnings("deprecation")
    public List<T> findByHQL(Session session,String hql,int  nStartIndex, int nMaxRows, Object... params) {  
        Query query = session.createQuery(hql);
        query.setFirstResult(nStartIndex);
        query.setMaxResults(nMaxRows);
        
        for (int i = 0; params != null && i < params.length; i++) {  
            query.setParameter(i, params);  
        }  
        
        
        return query.list();  
    } 
    

 	public List<T> findByHQL(String hql ) {  
          
         return findByHQL(this.getSession(), hql);  
     }  
    
	public List<T> findByHQL(Session session,String hql ) {  
        Query<T> query = session.createQuery(hql);
        return query.list();  
    }  
   
 	
    public Object findCountByHQL(String hql,  Object... params)
    {
    	Query query = this.getSession().createQuery(hql);
       
        
        for (int i = 0; params != null && i < params.length; i++) {  
            query.setParameter(i, params);  
        }  
        
       return query.uniqueResult();
    }

    public T findByHql(String hql,Object... params) {
    	
    	javax.persistence.Query query=this.getSession().createQuery(hql);
    	
    	for (int i = 0; params != null && i < params.length; i++) {  
            query.setParameter(i, params);  
        }
    	List<T> list=query.getResultList();
    	return (list.size()>0)?list.get(0):null;
    }
    public int findCountBySQL(String sql)
    {
    	javax.persistence.Query query = this.getSession().createSQLQuery(sql);
       
       return query.getResultList()==null?0:query.getResultList().size();
    }
    
}  