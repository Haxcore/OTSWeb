package com.supcon.trainWeb.Dao;

import java.util.List;

import javax.persistence.Query;

import org.hibernate.validator.internal.util.privilegedactions.GetResolvedMemberMethods;
import org.springframework.stereotype.Component;

import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;
 
import com.supcon.trainWeb.Entity.CourseTaskBase;

 
@Component
public class CourseTaskBaseDao  extends BaseDaoImpl<CourseTaskBase>{

	@SuppressWarnings("unchecked")
	public List<CourseTaskBase> selectCourseTask_fromOtherCourse(int  nStartIndex, int nMaxRows, Object... params){
		
		String hql="from CourseTaskBase where owner.id!=?0 and courseTaskType=?1";
		
        Query query = this.getSession().createQuery(hql);
        
        query.setFirstResult(nStartIndex);
        query.setMaxResults(nMaxRows);
        
        for (int i = 0; params != null && i < params.length; i++) {  
            query.setParameter(i,params[i]);  
        }  
        List<CourseTaskBase> lists=query.getResultList();
        return lists;  
	}
	public int selectCourseTask_fromOtherCourseCount(Object... params){
		
		String hql="select count(*) from CourseTaskBase where owner.id!=?0 and courseTaskType=?1";
		
        Query query = this.getSession().createQuery(hql);

        for (int i = 0; params != null && i < params.length; i++) {  
            query.setParameter(i, params[i]);  
        }  
        Long result=(long)query.getSingleResult();
        return result.intValue();  
	}
}
