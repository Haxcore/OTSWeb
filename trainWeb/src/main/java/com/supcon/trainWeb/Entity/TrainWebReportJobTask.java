package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.JobTask.enumClass.ScheduleEnum;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.trainWeb.JobTaskReceiver.ReportJobTaskReceiver;
import org.hibernate.Session;
import org.hibernate.Transaction;

import javax.transaction.Synchronization;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class TrainWebReportJobTask extends JobTaskBase {
	public TrainWebReportJobTask(BaseDaoNoGenericsImp dao,RedisStringUtil redisStringUtil) {
		super(dao);
		cm = this;
		//listerList.add(new ExamReport(dao));
		//listerList.add(new TrainMemChangeTask(dao));
		//listerList.add(new CourseReport(dao));
		//listerList.add(new MemberReport(dao));
		//listerList.add(new TrainHistoryReport(dao));
		//listerList.add(new TrainSystemListener(dao,redisStringUtil));
	}

	@Override
	public ScheduleEnum getScheduleStyle() {
		return ScheduleEnum.fiveschedule;
	}

	private static TrainWebReportJobTask cm = null;// 懒汉模式
	private static ReentrantLock lock = new ReentrantLock();// 保护cacheMap的锁

	public static TrainWebReportJobTask getInstance() {
		return cm;
	}

	private List<EventListenBase> listerList = new ArrayList<EventListenBase>();

	public void addEvent(Session session, WebReportEvent e, JSONObject p) {

			p.put("event", e);
			//dao.getMqSend().send(ReportJobTaskReceiver.exchangeName,"", p);
			//WebReportEventParam param = new WebReportEventParam(e,p == null ?null: p.toString());
			//session.save(param);
			session.getTransaction().registerSynchronization(new Synchronization() {
				 

				@Override
				public void beforeCompletion() {
					// TODO Auto-generated method stub
					
				}
				@Override
				public void afterCompletion(int status) {
					// TODO Auto-generated method stub
					dao.getMqSend().send(ReportJobTaskReceiver.exchangeName,"", p);
				}

			});
	}

	@Override
	public boolean run() {

		
 
		WebReportEvent e = null;
		JSONObject p = null;

	 	
//		org.hibernate.internal.SessionFactoryImpl factory =  (org.hibernate.internal.SessionFactoryImpl)SpringContextUtil.getBean("sessionFactory");
		 

		try (Session session = dao.openSession()) {
			Transaction transaction = session.beginTransaction();

			List<WebReportEventParam> paramList = dao.findByHQL(session, "from WebReportEventParam as W", WebReportEventParam.class,0,50);
			
			if (paramList.size() > 0  ) {
				for (WebReportEventParam param : paramList) {
					
					e=param.getEvent();
					if(param.getParam() != null)
					{
						p = JSONObject.parseObject(param.getParam());
					}
					session.delete(param);
//					for(int i=1; i<paramList.size(); ++i)
//					{
//						if(paramList.get(i).getEvent() == e && paramList.get(i).getParam().equals(param.getParam()) )
//						{
//							session.delete(param);
//						}
//					}
					if (p != null || e != null) {
						
						for (EventListenBase iter : listerList) {
							iter.run(e, p);
						}

					}
				}
			}
			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();
			///	ep.printStackTrace();
			}
		}catch (Exception ep) {
			ep.printStackTrace();
		}
		return false;
	}
}
