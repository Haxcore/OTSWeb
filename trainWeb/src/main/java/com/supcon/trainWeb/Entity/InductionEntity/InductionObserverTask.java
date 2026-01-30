package com.supcon.trainWeb.Entity.InductionEntity;


import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.JobTask.enumClass.ScheduleEnum;
import com.supcon.commonResource.LangHelper;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.Quarters;
import com.supcon.trainWeb.Dao.InductiontTrainDao;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.CourseMember;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**上岗培训观察者任务类-人员新增、变更、完成任务时触发此任务
 * @author liyiwei
 *
 */
@Component
public class InductionObserverTask extends JobTaskBase implements InductionInterface{

	public InductionObserverTask() {
		super();
	}
	@Autowired
	private InductiontTrainDao itDao;
	
	@Autowired
	private BaseDaoNoGenericsImp commonDao;
	
	//维护一个人员id栈  --原先stack过时
	private Deque<String> empStack = new ArrayDeque<>();
	
	private Deque<InductionEmpChangeItem> iec = new ArrayDeque<>();
	
	public void addStack(String id) {
		
		empStack.push(id);
	}
	public void addStacks(Set<String> ids) {
		
		empStack.addAll(ids);
	}
	public void addChangeStacks(InductionEmpChangeItem id) {
		
		iec.push(id);
	}
	@Override
	public ScheduleEnum getScheduleStyle() {//每五秒执行run
		return ScheduleEnum.fiveschedule;
	}
	@Override
	public boolean run() {
		
		try(Session oSession=commonDao.openSession()){
			
			Transaction transaction = oSession.beginTransaction();
			//分配任务
			while(!empStack.isEmpty()) {
				
				distributeTask(empStack.pop(),oSession);
			}
			while(!iec.isEmpty()) {
				
				redistribute(iec.pop(),oSession);
			}
			try {
				
				transaction.commit();
			} catch (Exception e) {

				transaction.rollback();
			}
		}catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}

	//人员转岗等操作分配任务
	private void redistribute(InductionEmpChangeItem pop, Session oSession) {
		
		Employee emp=commonDao.findById(oSession,pop.getEid(), Employee.class);
		Boolean DepChange=emp.getDepartment().getId().equals(pop.getDid());
		Boolean popChange=emp.getQuarters().getId().equals(pop.getQid());
		//换部门、更换岗位 无效化原有二级、三级证书、并从课程中去除该成员
		if(DepChange||popChange) {
			//获取二、三级培训任务
			List<InductionTraining> dps=itDao.findInductionsLevel(pop.getDid(),oSession,2);
			for (InductionTraining it : dps) {
				//无内容
				if(it.getCourse()==null) {
					continue;
				}
				if(it.getCourse().hasMember(emp)) {
					removeTribute(emp,it.getCourse(),oSession);
					it.removeCredit(emp);
				}
			}
		}
		addStack(pop.getEid());
	}
	//任务分配 --按照升序逐级判断
	public void distributeTask(String id,Session oSession) {
		
		Employee emp=commonDao.findById(oSession,id, Employee.class);
		
		Map<Integer,Set<InductionTraining>> is=itDao.findSuperInductions(emp.getDepartment().getId(), oSession);
		
		Boolean breakLog=false;//中断分配标志位，存在上一级任务时中断分配
		
		for (Integer in : is.keySet()) {
			
			if(breakLog) {
				break;
			}
			for (InductionTraining it : is.get(in)) {
				
				//未发布或无内容
				if(!it.getPublicState()||it.getCourse()==null) {
					continue;
				}
				//存在证书且未废弃
				if(it.getCredits().stream().filter(x->x.getEmployee().getId().equals(emp.getId())&&!x.getAbandoned()).count()>0) {
				
					continue;
				}
				if(it.getCourse().hasMember(emp)) {
					breakLog=true;
					continue;
				}
				Set<Quarters> qs=it.getWorkouts();
				if(it.getWorkouts()!=null&&it.getWorkouts().size()>0) {
					if(qs.size()>0&&!qs.contains(emp.getQuarters())) {
						continue;
					}
				}
				CourseMember cm=new CourseMember();
				
				cm.setEmployee(emp);
				
				cm.setOwner(it.getCourse());
				
				it.getCourse().getCourseMemberAllList().add(cm);
				
				commonDao.saveOrUpdate(oSession, cm);
				
				commonDao.update(oSession,it.getCourse());
				
				breakLog=true;
			} 
		}
		System.out.println(LangHelper.getMessage("x_0189") + emp.getName());
	}
	@Transactional(propagation = Propagation.REQUIRED)
	public void redistribute(String id,String creditId,Session oSession) {
		
		Employee emp=commonDao.findById(oSession,id, Employee.class);
		
		InductionCredit credit=commonDao.findById(oSession, creditId, InductionCredit.class);
		credit.setAbandoned(true);
		
		removeTribute(emp,credit.getOwn().getCourse(),oSession);
	}
	@Transactional(propagation = Propagation.REQUIRED)
	public void removeTribute(Employee emp,Course course,Session oSession) {
		//删除成员对象
		CourseMember cm=itDao.findMember(oSession,course.getId(),emp.getId());
		
		course.getCourseMemberAllList().remove(cm);
		
		if(course.getAnswer(emp)!=null) {
			
			course.getAnswer(emp).setValidate(false);
		}
		commonDao.delete(oSession,cm);
		
		commonDao.update(oSession,course);
	}
}
