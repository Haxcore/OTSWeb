package com.supcon.trainWeb.Entity;

import java.util.List;
import java.util.Map;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Lob;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;

import org.hibernate.Session;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.CourseTaskType_enum;
import com.supcon.trainWeb.Server.CourseServer;

import net.bytebuddy.asm.Advice.This;

@Entity 
@Table
public class CourseTaskVirtual extends CourseTaskBase {

	@Override
	public String getTypeText()
	{
		return ""+LangHelper.getMessage("virtualtask")+"";
	}
	public String getType()
	{
		return "virtualtask";
	}
	@Column(name = "url")
	private String remoteUrl;
	/**
	 * 线下任务说明
	 */
	/*@Lob
	private String profile; 
	
	public String getProfile() {
		return profile;
	}
	public void setProfile(String profile) {
		this.profile = profile;
	}*/
	public String getRemoteUrl() {
		return remoteUrl;
	}
	public void setRemoteUrl(String remoteUrl) {
		this.remoteUrl = remoteUrl;
	}
	@Override
	public void getJsonData(JSONObject temp,HttpServletRequest request)
	{
		super.getJsonData(temp, request);
		//temp.put("profile", this.getProfile());
		temp.put("url", this.remoteUrl);
		temp.put("name", this.getTitle());
	}
	@Override
	public void update(HttpServletRequest request, BaseDaoNoGenericsImp dao)
	{
		super.update(request, dao);
	   // this.setProfile(request.getParameter("profile"));
	    this.setCourseTaskType(CourseTaskType_enum.virtualtask);
	    this.setTitle(request.getParameter("name"));
	    this.setRemoteUrl(request.getParameter("url"));
	}
	@Override
	public CourseTaskAnswerBase createAnswer(Map<String, String[]> request,BaseDaoNoGenericsImp baseDaoNoGenerics,Session session) {
		CourseVirtualAnswer cAnswer=new CourseVirtualAnswer();
		//线下任务评分即等于提交，完成进度为100
		cAnswer.setProcess(100);
		
		cAnswer.setCourseTask(this);
		
		return cAnswer;
	}
	
	 @Override
	public CourseVirtualAnswer createAnswer(CourseServer courseServer, JSONObject courseVitual) {
		// TODO Auto-generated method stub
		CourseVirtualAnswer cAnswer=new CourseVirtualAnswer();
		//线下任务评分即等于提交，完成进度为100
		cAnswer.setProcess(100);
		
		cAnswer.setCourseTask(this);
		
		cAnswer.setCurrentScore(courseVitual.getDoubleValue("score"));
		return cAnswer;
	}
	
	
	
}
