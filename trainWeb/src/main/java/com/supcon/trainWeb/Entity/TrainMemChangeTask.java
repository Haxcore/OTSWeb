package com.supcon.trainWeb.Entity;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
 

public class TrainMemChangeTask extends EventListenBase{

	public TrainMemChangeTask(BaseDaoNoGenericsImp dao) {
		super(dao);
		// TODO Auto-generated constructor stub
	}
	
	@Override
	public void run(WebReportEvent e, JSONObject p) {
		// TODO Auto-generated method stub
		try (Session session = dao.openSession()) {
		if (e == WebReportEvent.UPDATEDEP||
				e == WebReportEvent.UPDATEQUARTERS ||
				e == WebReportEvent.UPDATEEMPLOYESTATE
				) {
			Transaction transaction = session.beginTransaction();

			boolean beneedupdate = false;
			List<TrainBasic> oList = dao.findByHQL(session, "from TrainBasic as E ", TrainBasic.class);
			 
			String strid = p.getString("id");
			
			for (int i = 0;  i < oList.size(); i++) {
				
				if(oList.get(i).getIsClose())
				{
					continue;
				}
				for(MemberBasic Miter :oList.get(i).getCourseMemberListEx())
				{  
					if(Miter == null)
					{
						continue;
					}
					 
								
							
					{
						if((Miter.getCompany()  != null && Miter.getCompany().getId().equals(strid))||
								(Miter.getQuarters()   != null && Miter.getQuarters().getId().equals(strid))||
								(Miter.getDepartment()    != null && Miter.getDepartment().getId().equals(strid))||
								(Miter.getEmployee()    != null && Miter.getEmployee().getId().equals(strid))
								
								
								)
						{
							JSONObject param = new JSONObject();
							param.put("id", oList.get(i).getId());
							
							 TrainWebReportJobTask.getInstance().addEvent(session,WebReportEvent.UPDATREPORT, param);
							 beneedupdate = true;
						}
								
					}
						
			
				}
			}
			
			try { 
				if(beneedupdate)
				{
				transaction.commit();
				}
			} catch (Exception ep) {
				transaction.rollback();

			}
			
			
			
		}
		}
	}

}
