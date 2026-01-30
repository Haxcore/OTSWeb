package com.supcon.otsWeb.JobTask.impl;

import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.JobTask.enumClass.ScheduleEnum;
import com.supcon.otsWeb.Entity.enumClass.OTSMsgType_enum;
import com.supcon.otsWeb.JobTaskReceiver.OTSScoreMessageReceiver;
import com.supcon.otsWeb.server.OtsServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;

import java.util.HashMap;
import java.util.Map;

 /*
 * 定时将OTS成绩同步到指定的地址
 * */
public class SynTeacherStationScoreJobTask extends JobTaskBase{

	public SynTeacherStationScoreJobTask(BaseDaoNoGenericsImp dao,OtsServer otsServer) {
		super(dao);
		this.otsServer=otsServer;
	}
	
	public OtsServer otsServer;

	public static final Logger LOGGER = LogManager.getLogger(SynTeacherStationScoreJobTask.class);
	
	//调度方式,子类重写该方法
	@Override
	public ScheduleEnum getScheduleStyle(){//1小时调度
		return ScheduleEnum.one_hour_schedule;
	}
	
	/**
	 * 
	 * @param oSession
	 * @param needPartData : true只传输上一次更新时间到当前的最新成绩,false表示传输全部OTS成绩
	 */
	public void sysnQueryOTSScore(Session oSession,Boolean needPartData) { 
		
		Map<String, Object> logData = new HashMap<String , Object>();
		Map<String, String[] > systemData = new HashMap<String , String[]>();
	 	logData.put("data", systemData);
		logData.put("type", OTSMsgType_enum.UPDATE_SCORE_DATA.toString());
		this.otsServer.getmQSender().send(OTSScoreMessageReceiver.subOTSScoreMessage, "sim", logData );
	}

	@Override
	public boolean run(){

		try (Session oSession = dao.openSession()) {
			sysnQueryOTSScore(oSession,true);
		}catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			LOGGER.error(e.getMessage());
		}
		
		return false;
	}

}
