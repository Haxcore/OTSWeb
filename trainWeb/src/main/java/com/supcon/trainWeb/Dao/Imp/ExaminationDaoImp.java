package com.supcon.trainWeb.Dao.Imp;

import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Dao.ExaminationDao;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.ExaminationMember;
import org.springframework.stereotype.Repository;

import javax.persistence.Query;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
/**
 * @author liyiwei
 */
@Repository(value= "examinationHibernateDao")
public class ExaminationDaoImp extends BaseDaoImpl<Examination> implements ExaminationDao{
	/**
	 *	查找我的考试
	 */
	public List<Examination> queryUserExaminations(String empId,String depId, String quartersID){
		
		List<Employee> empList =   this.getSession().createQuery("from  Employee as E where E.id = \'"+empId+"\' ").list();
		if(empList == null ||empList.size() == 0) {
			return new ArrayList<Examination>();
		}
		Employee user = empList.get(0);

		Boolean calcDateConstraints = user.getCalcDateConstraints(); 
		Timestamp departChangeTime= new Timestamp(user.getDepartChangeTime());
		Timestamp guardChangeTime= new Timestamp(user.getGuardChangeTime());
		
		String cmd = "from  ExaminationMember as Q where Q.examination.state=1 and  (   Q.employee.id=\'"
				+ empId + "\' or Q.department.id=\'" + depId + "\'  or Q.quarters.id=\'" + quartersID + "\' ) order by Q.createtime desc";
		
		if(!calcDateConstraints) {
			cmd = "select Q from  ExaminationMember as Q where Q.examination.state=1 and  (   Q.employee.id=\'"
					+ empId + "\' or (Q.department.id=\'" + depId + "\' and  \'"+departChangeTime+"\' <= Q.createtime)"
							+ " or ( Q.quarters.id=\'" + quartersID + "\' and \'"+guardChangeTime+"\' <= Q.createtime)) order by Q.createtime desc";
		}
		 
		List<ExaminationMember> list =   this.getSession().createQuery(cmd).list();
		 
		//重复考试过滤
		List<Examination > ResultList =  new ArrayList<Examination>();

		Set<String> settemp = new HashSet<String>();
		
		for(ExaminationMember iter : list)
		{
			if(settemp.contains(iter.getExamination().getId()))
			{
				continue;
			}
				
			settemp.add(iter.getExamination().getId());
			
			ResultList.add(iter.getExamination()); 
		}
		
		
		
		//多表关联查询 返回object数组 这里为考试与考试成员对象
		 
		//List<Examination> examinations=(List<Examination>)quertList.stream().filter((Object o)->o.getClass().equals(Examination.class)).collect(Collectors.toList());
		return ResultList;
	}

	/**
	 * 查询我的考试--包含角色组
	 */
	@Override
	public List<Examination> queryUserExaminations(String empId,String depId, String quartersID,List<String> roles){

		List<Employee> empList = this.getSession().createQuery("from Employee as E where E.id = :empId")
				.setParameter("empId", empId).list();

		if (empList == null || empList.isEmpty()) {
			return new ArrayList<Examination>();
		}

		Employee user = empList.get(0);
		Boolean calcDateConstraints = user.getCalcDateConstraints();

		Timestamp departChangeTime = new Timestamp(user.getDepartChangeTime());
		Timestamp guardChangeTime = new Timestamp(user.getGuardChangeTime());

		String roleCondition = "";
		if (roles != null && !roles.isEmpty()) {
			// 将角色ID集合加入查询条件
			String roleIds = String.join("','", roles);
			roleCondition = " or Q.roleGroup.id in ('" + roleIds + "')";
		}

		String cmd = "from ExaminationMember as Q where Q.examination.state=1 and (Q.employee.id= :empId " +
				"or Q.department.id= :depId " +
				"or Q.quarters.id= :quartersID" +
				roleCondition +
				") order by Q.createtime desc";

		if (!calcDateConstraints) {
			cmd = "select Q from ExaminationMember as Q where Q.examination.state=1 and (Q.employee.id= :empId " +
					"or (Q.department.id= :depId and :departChangeTime <= Q.createtime) " +
					"or (Q.quarters.id= :quartersID and :guardChangeTime <= Q.createtime)" +
					roleCondition +
					") order by Q.createtime desc";
		}

		// 设置参数，以防止SQL注入
		Query ems=this.getSession().createQuery(cmd)
				.setParameter("empId", empId)
				.setParameter("depId", depId)
				.setParameter("quartersID", quartersID);
		if(!calcDateConstraints){
			ems=ems.setParameter("departChangeTime", departChangeTime).setParameter("guardChangeTime", guardChangeTime);
		}
		List<ExaminationMember> list=ems.getResultList();

		// 排重考试过滤
		List<Examination> resultList = new ArrayList<Examination>();
		Set<String> setTemp = new HashSet<String>();

		for (ExaminationMember iter : list) {
			if (setTemp.contains(iter.getExamination().getId())) {
				continue;
			}
			setTemp.add(iter.getExamination().getId());

			resultList.add(iter.getExamination());
		}
		return resultList;
	}
	/**
	 *	查找我的考试-分页查询
	 */
	public List<Examination> queryUserExaminations(String empId,String depId, String quartersID,int start,int row){
		
		List<Employee> empList =   this.getSession().createQuery("from  Employee as E where E.id = \'"+empId+"\' ").list();
		if(empList == null ||empList.size() == 0) {
			return new ArrayList<Examination>();
		}
		Employee user = empList.get(0);
		Boolean calcDateConstraints = user.getCalcDateConstraints(); 
		Timestamp departChangeTime= new Timestamp(user.getDepartChangeTime());
		Timestamp guardChangeTime= new Timestamp(user.getGuardChangeTime());
		String cmd = "select distinct Q.examination from  ExaminationMember as Q where Q.examination.state=1 and  (   Q.employee.id=\'"
				+ empId + "\' or Q.department.id=\'" + depId + "\'  or Q.quarters.id=\'" + quartersID + "\' ) order by Q.createtime desc";
		
		if(!calcDateConstraints) {
			cmd = "select distinct Q.examination from  ExaminationMember as Q where Q.examination.state=1 and  (   Q.employee.id=\'"
					+ empId + "\' or (Q.department.id=\'" + depId + "\' and  \'"+departChangeTime+"\' <= Q.createtime)"
							+ " or ( Q.quarters.id=\'" + quartersID + "\' and \'"+guardChangeTime+"\' <= Q.createtime)) order by Q.createtime desc";
		}
		 
		List<Examination> list =   this.findByHQL(cmd,start,row);

		return list;
	}
	/**
	 *	查找我的考试-分页查询
	 */
	public Long queryUserExaminationsCount(String empId,String depId, String quartersID){
		 
		
		List<Employee> empList =   this.getSession().createQuery("from  Employee as E where E.id = \'"+empId+"\' ").list();
		if(empList == null ||empList.size() == 0) {
			return 0L;
		}
		Employee user = empList.get(0);
		Boolean calcDateConstraints = user.getCalcDateConstraints(); 
		Timestamp departChangeTime= new Timestamp(user.getDepartChangeTime());
		Timestamp guardChangeTime= new Timestamp(user.getGuardChangeTime());
		
		String cmd = "select Count(distinct Q.examination) from  ExaminationMember as Q where Q.examination.state=1 and  (   Q.employee.id=\'"
				+ empId + "\' or Q.department.id=\'" + depId + "\'  or Q.quarters.id=\'" + quartersID + "\' ) ";
		
		if(!calcDateConstraints) {
			cmd = "select Count(distinct Q.examination) from  ExaminationMember as Q where Q.examination.state=1 and  (   Q.employee.id=\'"
					+ empId + "\' or (Q.department.id=\'" + depId + "\' and  \'"+departChangeTime+"\' <= Q.createtime)"
							+ " or ( Q.quarters.id=\'" + quartersID + "\' and \'"+guardChangeTime+"\' <= Q.createtime))";
		}
		
		Object count =   this.findCountByHQL(cmd);

		return Long.parseLong(count.toString());
	}
	/**
	 * 模糊查询考试-通过考试名称
	 */
	@SuppressWarnings("unchecked")
	@Override
	public List<Examination> queryExaminationByKey(String key) {
		// TODO Auto-generated method stub
		String hqlStrng="from Examination where name='%?0%'";
		
		Query query=this.getSession().createQuery(hqlStrng);
		
		query.setParameter(0, key);
		
		return query.getResultList();
	}
	@Override
	public boolean dumplicate(String name) {
		// TODO Auto-generated method stub
		String hqlString="select count(*) from Examination where name=?0";
		
		Query query=this.getSession().createQuery(hqlString);
		
		query.setParameter(0, name);
		
		long count=(long)query.getSingleResult();
		if(count>0) {
			return true;
		}
			return false;
	}
	
}
