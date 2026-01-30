package com.supcon.remoteLogin.JobTask.impl;

import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.JobTask.enumClass.ScheduleEnum;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;

 /*
 * 定时同步云培训内伯努利成绩
 * */
public class SynBNLScoreJobTask extends JobTaskBase{

	public SynBNLScoreJobTask(BaseDaoNoGenericsImp dao,IMediator mediator) {
		super(dao);
		this.mediator=mediator;
	}
	
	public IMediator  mediator;
	
	private Timestamp  lastUpdateTime =null;//上次更新时间

	public static final Logger LOGGER = LogManager.getLogger(SynBNLScoreJobTask.class);
	
	//调度方式,子类重写该方法
	@Override
	public ScheduleEnum getScheduleStyle(){
		return ScheduleEnum.thirty_minutes_schedule;
	}

	public void sysnQueryBNLScore() {
		Timestamp currentUpdateTime = CommonHelper.getNew();
		Map<String, Object> data = new HashMap<String, Object>();
		data.put("type", "all");
		data.put("start", lastUpdateTime != null ? lastUpdateTime.getTime() : null);
		data.put("end", currentUpdateTime.getTime());
		lastUpdateTime = currentUpdateTime;
		this.mediator.sendBnlMessger(data);
	}

	@Override
	public boolean run(){

		try{
			sysnQueryBNLScore();
		}catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			LOGGER.error(e.getMessage());
		}
		
		return false;
	}

}
