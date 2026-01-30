package com.supcon.trainWeb.JobTask.Impl;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;

import org.hibernate.Session;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.JobTask.*;
import com.supcon.commonResource.JobTask.enumClass.ScheduleEnum;
import com.supcon.commonResource.util.JavaOpenfireUtil;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.Questionnaire;
import com.supcon.trainWeb.Entity.TrainClass;

/*
 * 
销毁无用的房间群
 * */
public class RemoveRoomJobTask extends JobTaskBase{

	public RemoveRoomJobTask(BaseDaoNoGenericsImp dao) {
		super(dao);
	}
	
	private static ReentrantLock lock=new ReentrantLock();//保护锁

	//调度方式,子类重写该方法
	@Override
	public ScheduleEnum getScheduleStyle(){//零点调度
		return ScheduleEnum.zeroschedule;
	}

	@Override
	public boolean run(){
		try (Session oSession = dao.openSession()) {
			//Transaction transaction = oSession.beginTransaction();
		  			
			/***********************课程*******************/
			
			if(GlobalInfo.getActiveOpenFireServer()) {	

				List<Course> courseList=	dao.findByHQL(oSession,"from Course as E  where E.state=0 and E.isClose=1 ",Course.class);//查询未发布且结案的课程

				for(Course member :courseList){
					JavaOpenfireUtil.deleteChatRoom(member.getCourseChatName());
				}
			}
			
		} catch (Exception ep) {
			ep.printStackTrace();
		}
		return false;

	}
 

}
