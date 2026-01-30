package com.supcon.otsWeb.JobTask.impl;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.JobTask.enumClass.ScheduleEnum;
import com.supcon.otsWeb.server.OtsServer;

 /*
 * 每天零点将OTS成绩同步到指定的地址
 * */
public class SynOTSScoreJobTask extends SynOTSScoreJobTaskZero{

	public SynOTSScoreJobTask(BaseDaoNoGenericsImp dao,OtsServer otsServer) {
		super(dao,otsServer);
 	}
 
	//调度方式,子类重写该方法
	@Override
	public ScheduleEnum getScheduleStyle(){//五秒调度
		return ScheduleEnum.one_hour_schedule;
	}
	
	//参数中boolean表示是否需要增量还是全量更新，true表示增量更新
	private static volatile List<Boolean> taskList = new ArrayList<Boolean>();
	
	public static synchronized  List<Boolean> getTaskList() {
		 return  taskList;
	}
	
	public static final Logger LOGGER = LogManager.getLogger(SynOTSScoreJobTask.class);
	
	@Override
	public boolean run(){
	 
		if(taskList != null &&taskList.size() >0){

			try (Session oSession = dao.openSession()) {
				Boolean entity= taskList.get(0);
				taskList.remove(entity);
				sysnQueryOTSScore(oSession,entity);			
			}catch (Exception e) {
 				e.printStackTrace();
				LOGGER.error(e.getMessage());
			}
		}
		
		return false;

	}

}
