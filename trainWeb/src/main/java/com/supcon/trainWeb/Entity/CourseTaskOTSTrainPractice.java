package com.supcon.trainWeb.Entity;

import java.util.Map;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.servlet.http.HttpServletRequest;
import org.hibernate.Session;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.trainWeb.Entity.enumClass.CourseTaskType_enum;
import com.supcon.trainWeb.Server.CourseServer;

/*
 * 
 * OTS云应用练习任务类
 * 
 * */
@Entity
public class CourseTaskOTSTrainPractice extends CourseTaskOTSTrain{
	
	public CourseTaskOTSTrainPractice() {
		
	}
	  
	@Override
	public void getJsonData(JSONObject temp,HttpServletRequest request)
	{
		super.getJsonData(temp, request);
 	}
	
	@Override
	public void update(HttpServletRequest request, BaseDaoNoGenericsImp dao)
	{
		super.update(request, dao);
		this.setCourseTaskType(CourseTaskType_enum.otstraintaskpractice);
		this.setFinishtype(1);
	}
	@Override
	public CourseTaskAnswerBase createAnswer(Map<String, String[]> request,BaseDaoNoGenericsImp baseDaoNoGenerics,Session session) {
		return super.createAnswer(request, baseDaoNoGenerics, session);
	}
	
	@Override
	public String getTypeText()
	{
		return LangHelper.getMessage("otstraintaskpractice");
	}
	@Override
	public String getType()
	{
		return this.getCourseTaskType()!=null?this.getCourseTaskType().toString():CourseTaskType_enum.otstraintaskpractice.toString();
	}

	@Override
	public CourseTaskOTSTrainPractice clone() throws CloneNotSupportedException {
		
		CourseTaskOTSTrainPractice c_courseTaskWord=(CourseTaskOTSTrainPractice)(super.clone());
		c_courseTaskWord.setOwner(null);

		return c_courseTaskWord;
	}
	
}
