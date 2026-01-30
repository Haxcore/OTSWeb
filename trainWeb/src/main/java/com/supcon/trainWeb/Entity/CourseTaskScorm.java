package com.supcon.trainWeb.Entity;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Date;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
 
import javax.servlet.http.HttpServletRequest;

import org.apache.xmlbeans.impl.regex.REUtil;
import org.hibernate.Session;
import org.hibernate.type.TrueFalseType;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.trainWeb.Entity.enumClass.CourseTaskType_enum;
import com.supcon.trainWeb.Server.CourseServer;

import net.bytebuddy.asm.Advice.This;

@Entity 
@Table
public class CourseTaskScorm extends CourseTaskBase{

	@Override
	public String getTypeText()
	{
		return "SCORM"+LangHelper.getMessage("auto_1681")+"";
	}
	
	public String getType()
	{
		return "scormtask";
	}

	public CourseTaskScorm()
	{
		
		fromSourceType=1;
		minviewTime = 0;
		setCourseTaskType(CourseTaskType_enum.scormtask);
	}

	
	@Column
	private int minviewTime;
	
	@Column(nullable = true)
	private int fromSourceType;  //1：来自本地 //2来自培训资源//3来自其他课程

	@Column
	private String uploadFileName;
	
	@Column String sourcePath;
	
	public String getSourcePath() {
		return sourcePath;
	}

	public void setSourcePath(String sourcePath) {
		this.sourcePath = sourcePath;
	}

	public int getFromSourceType() {
		return fromSourceType;
	}

	public void setFromSourceType(int fromSourceType) {
		this.fromSourceType = fromSourceType;
	}

	public String getUploadFileName() {
		return uploadFileName;
	}

	public void setUploadFileName(String uploadFileName) {
		this.uploadFileName = uploadFileName;
	}


	public int getMinviewTime() {
		return minviewTime;
	}

	public void setMinviewTime(int minviewTime) {
		this.minviewTime = minviewTime;
	}

	@Override
	public CourseTaskAnswerBase createAnswer(Map<String, String[]> request,BaseDaoNoGenericsImp baseDao,Session session) {
		// TODO Auto-generated method stub
		CouserScormAnswer couserScormAnswer = new CouserScormAnswer();
		couserScormAnswer.setCourseTask(this);
		couserScormAnswer.setProcess(100);
		
		return couserScormAnswer;
	}
	@Override
	public CourseTaskAnswerBase createAnswer(Map<String, String[]> request, CourseServer courseServer, JSONObject temp ,Session session) throws Exception {
		
		return createAnswer(request, courseServer.getDao(),  session);
	}
 
	
	@Override
	public void getJsonData(JSONObject temp ,HttpServletRequest request) {
		// TODO Auto-generated method stub
	 	 
		super.getJsonData(temp, request);
		
		temp.put("fileName", "");
		temp.put("finishtype", this.getFinishtype());
		temp.put("filePath", this.getFilePath());
		temp.put("fromtype", this.getFromSourceType());
		temp.put("minviewTime",this.getMinviewTime());
		if(this.getFromSourceType()==2) {
			
		}
		
      String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
        	    +"://" + request.getServerName()//服务器地址 
        	    + ":" + CommonHelper.getServerPort(request)//端口号 
        	    // + request.getContextPath() //应用名称，如果应用名称为
        	  ; //请求参数
        
      String  str1 =   requestUrl +GlobalInfo.getResourceUrl()+ this.getFilePath(); 
	 
     temp.put("minviewtime", minviewTime);
      temp.put("url",  str1);
      temp.put("otherId", "");
      temp.put("otherName", "");	
      if(this.getFromSourceType()==2) {
          temp.put("otherId", "");
          temp.put("otherName", this.getUploadFileName());	
      }else {
    	  temp.put("fileName",this.getUploadFileName());
      }

	}
	public JSONObject getUpdateParam(String type) {

		JSONObject jsonObject=new JSONObject();
		jsonObject.put("uploadName", this.uploadFileName);
		
		CourseTaskScorm courseTaskScorm=(CourseTaskScorm)(this.getCourseTaskBases().size()!=0?
				this.getCourseTaskBases().get(this.getCourseTaskBases().size()-1):null);
		
		jsonObject.put("path", courseTaskScorm.getFilePath());
		
		jsonObject.put("name", this.getTitle());
		
		jsonObject.put("id", this.getId());
		
		jsonObject.put("type", this.getTypeText());
		
		return jsonObject;
		
	}
	@Override
	public CourseTaskScorm clone() throws CloneNotSupportedException {
		
		CourseTaskScorm c_courseTaskScorm=(CourseTaskScorm)(super.clone());
		c_courseTaskScorm.setCourseTaskBases(new ArrayList<CourseTaskBase>());
		c_courseTaskScorm.setOwner(null);
		 
		return c_courseTaskScorm;
	}
	@Override
	public Float getClassHour() {
		
		return getMinviewTime()+0f;
	}
}
