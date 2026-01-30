package com.supcon.trainWeb.Dao;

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
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.CourseMember;
import com.supcon.trainWeb.Entity.InductionEntity.InductionCredit;
import com.supcon.trainWeb.Entity.InductionEntity.InductionTraining;

@Repository
public class InductiontTrainDao{


	@Autowired
	BaseDaoNoGenericsImp dao;
	
	public InductionTraining findByDepId(String id,Session session) {
		
		return null;
	}

	public List<InductionTraining> findInductions(String dId,Session session ) {
		

		return findInductions(dId,session,null);
	}
	public List<InductionTraining> findInductions(String dId, Session session, JSONObject filters ) {
		
		if(filters==null) {
			filters=new JSONObject();
		}
		List<InductionTraining> inductions=dao.findByHQL(
				session!=null?session:dao.getSession(),
				"from InductionTraining where department.id=?0 and name like?1", 
				InductionTraining.class,
				dId,
				'%'+(filters.get("name")!=null?filters.getString("name"):"")+'%');
		
		return inductions;
	}
	/**查询所有开放的提前培训
	 * @param session
	 * @return
	 */
	public List<InductionTraining> findAllPublicInductions(Session session) {
		
		List<InductionTraining> inductions=dao.findByHQL(session,"from InductionTraining where publicState=?0", InductionTraining.class,true);
		
		return inductions;
	}
	public List<InductionTraining> findDepartmentInductions(String dId,Session session) {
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
		Query<InductionTraining> query = session.createQuery("from InductionTraining where department.id in(:list) order by level");
		
		query.setParameterList("list", departs.toArray());
		
		return query.list();
	}
	public Map<Integer,Set<InductionTraining>> findSuperInductions(String dId,Session session) {
		
		List<InductionTraining> obs=findDepartmentInductions(dId,session);
		
		Map<Integer,Set<InductionTraining>> inductionMap=new HashMap<Integer,Set<InductionTraining>>();
		for (InductionTraining it : obs) {
			
			if(!inductionMap.containsKey(it.getLevel())) {
				inductionMap.put(it.getLevel(),new HashSet<InductionTraining>());
			}
			inductionMap.get(it.getLevel()).add(it);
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
