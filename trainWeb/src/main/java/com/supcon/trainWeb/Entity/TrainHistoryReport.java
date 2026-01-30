package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Employee;

public class TrainHistoryReport extends EventListenBase {

	public TrainHistoryReport(BaseDaoNoGenericsImp dao) {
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
					TrainBasic trainBasic = dao.findById(session, p.getString("id"), TrainBasic.class);
					
					Employee emp = p.get("eId") != null ? dao.findById(session, p.getString("eId"), Employee.class): null;
					
					if(trainBasic.getIsClose()) {
						
						return;
					}
					String answerid=p.get("answerid")!=null?p.getString("answerid"):null;
					
					List<TrainHistoryReportItem> obj = new ArrayList<TrainHistoryReportItem>();
					if(emp==null) {
						
						obj=dao.findByHQL(session, "from TrainHistoryReportItem where trainBasic.id=?0",TrainHistoryReportItem.class,trainBasic.getId());
					
					}else {
						if(answerid==null) {
							obj=dao.findByHQL(session, "from TrainHistoryReportItem where trainBasic.id=?0 and employee.id=?1",TrainHistoryReportItem.class,trainBasic.getId(),emp.getId());
						}else {
							obj=dao.findByHQL(session, "from TrainHistoryReportItem where trainBasic.id=?0 and employee.id=?1 and answerid=?2",TrainHistoryReportItem.class,trainBasic.getId(),emp.getId(),answerid);
						}
						//提交任务
						if (obj == null||obj.size()==0) {
							
							obj=new ArrayList<TrainHistoryReportItem>();
							
							TrainHistoryReportItem tt=new TrainHistoryReportItem();
							
							tt.setEmployee(emp);
							
							tt.setTrainBasic(trainBasic);
							
							if(answerid!=null) {
								
								tt.setAnswerid(answerid);
							}
							obj.add(tt);
						}
					}
					//更新所有记录
					for (TrainHistoryReportItem th : obj) {
						if(th.update(session, dao)) {
							dao.saveOrUpdate(session,th);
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

	private void reinit() {

		try (Session session = dao.openSession()) {
			Transaction transaction = session.beginTransaction();

			List<TrainBasic> trains = dao.findByHQL(session, "from TrainBasic", TrainBasic.class);
			for (TrainBasic trainBasic : trains) {

				List<Employee> emps = trainBasic.getEmployeeMemberList(session, dao,null);
				for (int i = 0; i < emps.size(); i++) {
					
					
					Double score = 0d;
					Timestamp endTime = null;
					Long useTime = 0l;
					TrainHistoryReportItem tt = new TrainHistoryReportItem();
					Employee emp = emps.get(i);
					Object obj = dao.findCountByHQL(session, "from TrainHistoryReportItem where trainBasic.id=\'"+trainBasic.getId()+"\' and employee.id=\'"+emp.getId()+"\'");
					if(obj!=null) {
						tt=(TrainHistoryReportItem)obj;
						session.saveOrUpdate(tt);
						tt.update(session, dao);
						continue;
					}
					tt.setEmployee(emp);
					tt.setTrainBasic(trainBasic);
					tt.setScore(score);
					tt.setEndtime(endTime);
					tt.setUseTime(useTime);
					tt.setCompleteCheck(false);
					
					//成员未完成则不进行生成
					if(!trainBasic.updateTrainHistory(tt,emp)) {
						
						continue;
					}
					session.saveOrUpdate(tt);
					session.save(tt);
					tt.update(session, dao);
				}
			}
			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();

			}
		}catch (Exception ep) {
			
			ep.printStackTrace();

		}

	}
}
