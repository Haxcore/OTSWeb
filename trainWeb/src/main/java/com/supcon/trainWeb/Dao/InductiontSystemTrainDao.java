package com.supcon.trainWeb.Dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.hibernate.Session;
import org.hibernate.query.Query;
import org.hibernate.type.Type;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.CourseMember;
import com.supcon.trainWeb.Entity.InductionEntity.InductionCredit;
import com.supcon.trainWeb.Entity.InductionEntity.InductionSystemTraining;
import com.supcon.trainWeb.Entity.InductionEntity.InductionTraining;

@Repository
public class InductiontSystemTrainDao{


	@Autowired
	BaseDaoNoGenericsImp dao;
	
	public InductionSystemTraining findByDepId(String id,Session session) {
		
		return null;
	}

	public List<InductionSystemTraining> findInductions(String dId,Session session,IMediator mediator) {
		

		return findInductions(dId,session,null,mediator);
	}
	public List<InductionSystemTraining> findInductions(String dId, Session session, JSONObject filters,IMediator mediator) {
		
		if(filters==null) {
			filters=new JSONObject();
		}
        CommTree comm = dao.findById(dId, CommTree.class);
        
        List<CommTree> list = new ArrayList<CommTree>();
        List<String> oFitlerList = new ArrayList<String>();
        
        comm.getAllChildrenList(list);

        String strtemp = "";

        for  (CommTree iter : list){
              if (strtemp == ""){

                  strtemp = String.format(" \'%s\'", iter.getId());
              }
              else{
            	  
                  strtemp += String.format(",\'%s\'", iter.getId());
              }
        }
        if (strtemp != ""){
        	oFitlerList.add(" E.owner.id in (" + strtemp + ")");
        	
        }
       
        if(filters.getString("auth_range")!=null){ 
			JSONObject ret =	CommonHelper.createAuthorityFilterByCode(filters.getString("auth_range"),
					mediator, "E.creater");
			  
			 if(!ret.containsKey(Authority.isaddmin))
			 {  
					 oFitlerList.add(  (ret.getString("cmd")) );
			 }
			 
			
			 
		}
        if(filters.getString("name")!=null && !filters.getString("name").isEmpty()){
        	oFitlerList.add( "E.name like \'%"+ filters.getString("name") +"%\'" );
        }
        oFitlerList.add(  "E.deleteState=0");
		List<InductionSystemTraining> inductions=dao.findByHQL(
				session!=null?session:dao.getSession(),
				"from InductionSystemTraining  as E   "+TableHelper.buildfilter(oFitlerList, true), 
				InductionSystemTraining.class 
			 );
		
		return inductions;
	}
	/**查询所有开放的提前培训
	 * @param session
	 * @return
	 */
	public List<InductionSystemTraining> findAllPublicInductions(Session session) {
		
		List<InductionSystemTraining> inductions=dao.findByHQL(session,"from InductionSystemTraining where publicState=?0", InductionSystemTraining.class,true);
		
		return inductions;
	}
	public List<InductionSystemTraining> findDepartmentInductions(String dId,Session session) {
		//向上递归 取出并按等级分组所有的培训对象
		Department dep=dao.findById(session,dId, Department.class);
		Set<String> departs=new HashSet<String>();
		if(dep.getParent()!=null) {
			departs.add(dep.getId());
		}
		while(dep.getParent()!=null) {
			departs.add(dep.getParent().getId());
			dep=dep.getParent();
		}
		departs.add(dep.getId());
		//根据培训等级获取分组Induction类
		@SuppressWarnings("unchecked")
		Query<InductionSystemTraining> query = session.createQuery("from InductionSystemTraining where department.id in(:list) order by level");
		
		query.setParameterList("list", departs.toArray());
		
		return query.list();
	}
	public Map<Integer,Set<InductionSystemTraining>> findSuperInductions(String dId,Session session) {
		
		List<InductionSystemTraining> obs=findDepartmentInductions(dId,session);
		
		Map<Integer,Set<InductionSystemTraining>> inductionMap=new HashMap<Integer,Set<InductionSystemTraining>>();
		for (InductionSystemTraining it : obs) {
			
			
		}
		return inductionMap;
	}

	public CourseMember findMember(Session session,String courseId, String empId) {
		
		return dao.findByPrimaryParamater(session, "from CourseMember where owner.id=?0 and employee.id=?1", CourseMember.class,courseId, empId);
	}

	public List<InductionCredit> findEmpCredits(String id) {
		
		return findEmpCredits(id,null);
	}
	public List<InductionCredit> findEmpCredits(String id,Session session) {
		String hql="from InductionCredit where employee.id=?0";
		List<InductionCredit> inductions=dao.findByHQL(session!=null?session:dao.getSession(),hql, InductionCredit.class,id);
		return inductions;
	}

	public List<InductionTraining> findInductionsLevel(String did, Session session,int level) {
		//向上递归 取出并按等级分组所有的培训对象
		Department dep=dao.findById(session,did,Department.class);
		Set<String> departs=new HashSet<String>();
		if(dep.getParent()!=null) {
			departs.add(dep.getId());
		}
		while(dep.getParent()!=null) {
			departs.add(dep.getParent().getId());
			dep=dep.getParent();
		}
		departs.add(dep.getId());
		//根据培训等级获取分组Induction类
		@SuppressWarnings("unchecked")
		Query<InductionTraining> query = session.createQuery("from InductionTraining where department.id in(:list) and level>=?0 order by level");
		
		query.setParameterList("list", departs.toArray());
		query.setParameter(0, level);
		return query.list();
	}



}
