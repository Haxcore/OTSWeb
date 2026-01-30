package com.supcon.commonResource.Dao.Impl;

import java.io.Serializable;
import java.lang.reflect.ParameterizedType;
import java.util.List;

import javax.annotation.Resource;

import org.hibernate.query.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.util.MQSender;
import com.supcon.commonResource.util.RedisStringUtil;

 
@Component
public class BaseDaoNoGenericsImp implements BaseDaoNoGenerics {

    /** 
     * 向DAO层注入SessionFactory 
     */  
    @Resource  
    private SessionFactory sessionFactory;  
  
	@Autowired
	private RedisStringUtil redisStringUtil;
	
	@Autowired
	private MQSender mqSend;
	
    public int a ;
    /** 
     * 获取当前工作的Session 
     */  
    @Override
    public Session getSession() {  
        return this.sessionFactory.getCurrentSession();  
    }  
    public Session openSession() {  
        return this.sessionFactory.openSession();
    }
    
	@Override
	public <T> void save(T entity) {
		// TODO Auto-generated method stub
		  this.getSession().save(entity);  
	}
	@Override
	public <T> void save(Session session,T entity) {
		
		 if(session == null)
		 {
			 save(entity);
			 return;
		 }
		
		// TODO Auto-generated method stub
		  session.save(entity);  
	}
	
	public <T> void saveOrUpdate(T entity) {
		// TODO Auto-generated method stub
		  this.getSession().saveOrUpdate(entity);  
	}
	public <T> void saveOrUpdate(Session session, T entity) {
		// TODO Auto-generated method stub
		session.saveOrUpdate(entity);  
	}
	

	@Override
	public <T> void update(T entity) {
		// TODO Auto-generated method stub
		this.getSession().update(entity);  
	}
	@Override
	public <T> void update(Session session,T entity) {
		// TODO Auto-generated method stub
		session.update(entity);  
	}
	@Override
	public <T> void delete(Session oSession,T entity) {
		// TODO Auto-generated method stub
		oSession.delete(entity);  
	}
	

	@Override
	public <T> void delete(T entity) {
		// TODO Auto-generated method stub
		this.getSession().delete(entity);  
	}
	@Override
	public <T> List<T> findByHQL(String hql, Class<T> entity) {
		// TODO Auto-generated method stub
		Query query = this.getSession().createQuery(hql);
         
         return query.list();  
	}
	@Override
	public <T> List<T> findByHQL(Session session,String hql, Class<T> entity) {
		// TODO Auto-generated method stub
		Query query = session.createQuery(hql);
         
         return query.list();  
	}
	@Override
	public <T> List<T> findByHQL(Session session,String hql, Class<T> entity,Object... params) {
		
		 Query query = session.createQuery(hql);
		
		 for (int i = 0; params != null && i < params.length; i++) {
			 
			 if(params[i]!=null) {
		            query.setParameter(i, params[i]); 
			 }
	     }  
         return query.list();  
	}
	@Override
	public <T> List<T> findPartPageByHQL(Session session,String hql, Class<T> entity,int  nStartIndex, int nMaxRows,Object... params) {
		
		 Query<T> query = session.createQuery(hql).setFirstResult(nStartIndex).setMaxResults(nMaxRows);;
		
		 for (int i = 0; params != null && i < params.length; i++) {
			 
			 if(params[i]!=null) {
		            query.setParameter(i, params[i]); 
			 }
	     }  
         return query.list();  
	}
	  
	public <T> List<T> findByHQL(Session session,String hql, Class<T> entity,int  nStartIndex, int nMaxRows) {
		// TODO Auto-generated method stub
	Query query = session.createQuery(hql).setFirstResult(nStartIndex).setMaxResults(nMaxRows);
     
     return query.list();  
}
  
	public <T> List<T> findByHQL(String hql, Class<T> entity,int  nStartIndex, int nMaxRows) {
			// TODO Auto-generated method stub
		Query query = this.getSession().createQuery(hql).setFirstResult(nStartIndex).setMaxResults(nMaxRows);
         
         return query.list();  
	}
	@Override
	public <T> T findById(Session session, Serializable id,Class<T> entity) {
			
			if(session == null)
			{
				return findById(  id,   entity) ;
			}
			// TODO Auto-generated method stub
			return session.get(entity, id);  
	}
	@Override
	public <T> T findById(Serializable id, Class<T> entity) {
		// TODO Auto-generated method stub
		return this.getSession().get(entity, id);  
	}
	
	@Override
    public Object findCountByHQL(String hql,  Object... params)
    {
    	Query query = this.getSession().createQuery(hql);
       
        for (int i = 0; params != null && i < params.length; i++) {  
        	 if(params[i]!=null) {
		            query.setParameter(i, params[i]); 
			 }
        }  
       return query.uniqueResult();
    }
	@Override
    public int findCount(String hql,  Object... params)
    {
    	Query query = this.getSession().createQuery(hql);
       
        for (int i = 0; params != null && i < params.length; i++) {  
        	 if(params[i]!=null) {
		            query.setParameter(i, params[i]); 
			 }
        }  
       return Integer.parseInt(query.uniqueResult().toString());
    }
	@Override
	public Object findCountByHQL(Session session, String hql,  Object... params)
    {
    	Query query = session.createQuery(hql);
       
        for (int i = 0; params != null && i < params.length; i++) {  
        	 if(params[i]!=null) {
		            query.setParameter(i, params[i]); 
			 }
        }  
       return query.uniqueResult();
    }
	@Override
	@SuppressWarnings("unchecked")
	public <T> List<T> findBySQL(Session session,String sql, Class<T> entity, Object... params) {
		// TODO Auto-generated method stub
		Query<T> query = session.createSQLQuery(sql);
        
		for (int i = 0; params != null && i < params.length; i++) {  
			 if(params[i]!=null) {
		            query.setParameter(i, params[i]); 
			 }
        }  
        return query.list();  
	}
	@SuppressWarnings("unchecked")
	@Override
	public <T> T findByPrimaryParamater(Session session,String hql,Class<T> entity,Object... params) {
		// TODO Auto-generated method stub
		Query<T> query = session.createQuery(hql);
	       
        for (int i = 0; params != null && i < params.length; i++) {  
        	 if(params[i]!=null) {
		            query.setParameter(i, params[i]); 
			 }
        }  
       return query.uniqueResult();
	}
	@Override
	public int executeSQL(Session session,String sql) {
		
		return session.createSQLQuery(sql).executeUpdate();
	      
	}
	//获取某列中除去首字母外的最大编号
	@Override
	public int getMaxColumnCode(Session session, String sql) {
		List<String> codeList=session.createQuery(sql ).list();
		return CommonHelper.getMaxNumFromList(codeList);
	}
	public RedisStringUtil getRedisStringUtil() {
		return redisStringUtil;
	}
	public void setRedisStringUtil(RedisStringUtil redisStringUtil) {
		this.redisStringUtil = redisStringUtil;
	}
	public MQSender getMqSend() {
		return mqSend;
	}
	public void setMqSend(MQSender mqSend) {
		this.mqSend = mqSend;
	}
	
}
