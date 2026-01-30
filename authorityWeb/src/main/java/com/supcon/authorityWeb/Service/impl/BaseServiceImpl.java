package com.supcon.authorityWeb.Service.impl;

import java.io.Serializable;
import java.util.List;  
  
import javax.annotation.Resource;

import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.supcon.authorityWeb.Service.BaseService;
import com.supcon.commonResource.Dao.BaseDao;  
  
  
/** 
 * BaseServiceImpl 定义Service的通用操作的实现 
 *  
 * @author Monday 
 */  
@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
public class BaseServiceImpl<T> implements BaseService<T> {  
      
    /** 
     * 注入BaseDao 
     */  
    private BaseDao<T> dao;  
    @Resource  
    public void setDao(BaseDao<T> dao) {  
        this.dao = dao;  
    }  
  
    public void save(T entity) {  
        dao.save(entity);  
    }  
  
    public void update(T entity) {  
        dao.update(entity);  
    }  
  
    public void delete(Serializable id) {  
        dao.delete(id);  
    }  
  
    public T getById(Serializable id) {  
        return dao.findById(id);  
    }  
  
    public List<T> getByHQL(String hql,int index,int rowsNum, Object... params) {  
        return dao.findByHQL(hql,index,rowsNum, params);  
    }  
}  