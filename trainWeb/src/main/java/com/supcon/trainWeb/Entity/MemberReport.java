package com.supcon.trainWeb.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Employee;

public class MemberReport extends EventListenBase {
	public MemberReport(BaseDaoNoGenericsImp dao) {
		super(dao);

	}

	@Override
	public void run(WebReportEvent e, JSONObject p) {
		// TODO Auto-generated method stub

		if (e == WebReportEvent.INIT) {

			reinit();
		} else if (e == WebReportEvent.UPDATREPORT) {
			try (Session session = dao.openSession()) {
				
				Transaction transaction = session.beginTransaction();
				try { 
					TrainBasic trainBasic=dao.findById(session,p.getString("id"), TrainBasic.class);
					
					TrainClass trainClass=null;
					
					Course course=null;
					
					if(trainBasic!=null) {
						
						if(trainBasic.getClass().equals(Course.class)){
							
							course=(Course)trainBasic;
							
							if(course.getIsTemplate()||(course.isPart()&&course.getOwnerTrainClass()==null&&course.getInductionSystemTrain()==null)) {
								return;
							}
							
						}else if(trainBasic.getClass().equals(TrainClass.class)){
							
							trainClass=(TrainClass)trainBasic;
						}
					}

					Employee emp=p.get("eid")!=null?dao.findById(session,p.getString("eid"), Employee.class):null;
					
					List<MemberReportItem> items =new ArrayList<MemberReportItem>();
					if(trainBasic==null || (course!=null && course.getIsClose()) || (trainClass!=null && trainClass.getIsClose())) {
						return;
					}
					//单人更新和全部更新
					if(emp!=null) {
						MemberReportItem item=new MemberReportItem();
						items=dao.findByHQL(session, "from MemberReportItem where employee.id=\'"+emp.getId()+"\' and course.id=\'"+course.getId()+"\'", MemberReportItem.class);
						if(items.size()>0) {
							item=items.get(0);
						}else {
							item.setCourse(course);
							item.setEmployee(emp);
						}
						item.update(session, dao);
					}else if(course!=null) {
					
							updateReport(session,course);
							
					}else if(trainClass!=null) {
						
							List<TrainClassTask> cs=trainClass.getTrainClassTaskList();
							for (TrainClassTask c : cs) {
								if(c.getCourse()!=null) {
									updateReport(session,c.getCourse());
								}
								
							}
					}
				} catch (Exception ep) {

					ep.printStackTrace();
					return;

				}

				try {
					transaction.commit();
				} catch (Exception ep) {
					transaction.rollback();

				}
			}
		}
	}
	private void updateReport(Session session,Course course) {
		List<MemberReportItem> items =new ArrayList<MemberReportItem>();
		List<Employee> em=course.getEmployeeMemberList(session, dao,null);//更新所有人员的报表信息，包括离职
		items=dao.findByHQL(session, "from MemberReportItem where course.id=\'"+course.getId()+"\'", MemberReportItem.class);
		for (Employee employee : em) {
			List<MemberReportItem> its=new ArrayList<MemberReportItem>();
			for (MemberReportItem mt : items) {
				if(mt.getEmployee().equals(employee)) {
					its.add(mt);
					mt.update(session, dao);
					break;
				}
			}
			if(its.size()==0) {
				MemberReportItem it=new MemberReportItem();
				it.setEmployee(employee);
				it.setCourse(course);
				session.saveOrUpdate(it);
				session.save(it);
				it.update(session, dao);
			}
		}
	    for (int i = items.size()-1; i >=0;i--) {
	    	
			if(!em.contains(items.get(i).getEmployee())) {
				dao.delete(session, items.get(i));
			}
		}
	}
	private void reinit() {

		try (Session session = dao.openSession()) {
			Transaction transaction = session.beginTransaction();

			//List<Employee> oList = dao.findByHQL(session, "from Employee", Employee.class);
			List<Course> courses=dao.findByHQL(session, "from Course where (isPart=false or ownerTrainClass!=null) and isTemplate=false", Course.class);
			for (int i = 0; i < courses.size(); i++) {
				Course iter = courses.get(i);
				
				List<Employee> oList = iter.getEmployeeMemberList(session,dao,null);//更新所有人员的报表信息，包括离职
				for (Employee c : oList) {
					List<MemberReportItem> items =dao.findByHQL(session, "from MemberReportItem where employee.id=\'"+c.getId()+"\' and course.id=\'"+iter.getId()+"\'", MemberReportItem.class);
					MemberReportItem item=new MemberReportItem();
					if (items.size()>0) {
						item=items.get(0);
						continue;
					}else {
						item.setEmployee(c);
						item.setCourse(iter);
					}
					session.saveOrUpdate(item);
					item.update(session, dao);
					
				}
				
			}

			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();

			}
		}

	}

}
