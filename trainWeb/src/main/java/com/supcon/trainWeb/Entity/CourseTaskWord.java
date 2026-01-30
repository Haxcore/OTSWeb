package com.supcon.trainWeb.Entity;


import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.trainWeb.Entity.enumClass.CourseTaskType_enum;
import com.supcon.trainWeb.Entity.enumClass.WordType;
import com.supcon.trainWeb.Server.CourseServer;
import org.hibernate.Session;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Map;

@Entity 
@Table
public class CourseTaskWord extends CourseTaskBase{

	@Override
	public String getTypeText()
	{
		return ""+LangHelper.getMessage("wordtask")+"";
	}
	
	public String getType()
	{
		return "wordtask";
	}

	public CourseTaskWord()
	{
		
		fromSourceType=1;
		minviewTime = 0;
		setCourseTaskType(CourseTaskType_enum.wordtask);
	}

	
	@Column
	private int minviewTime;
	
	@Column(nullable = true)
	private int fromSourceType;  //1：来自本地 //2来自培训资源//3来自其他课程
	
	@Column
	private String transePath;
	
	@Column
	private String uploadFileName;
	
	@Column
	private WordType docType;

	// 考生在线验证
	@Column
	private Boolean checkOnlinePermission;

	// 在线验证次数
	@Column
	private Integer checkOnlineTime = 0;
	
	public WordType getDocType() {
		return docType;
	}

	public void setDocType(WordType docType) {
		this.docType = docType;
	}

	public String getTransePath() {
		return transePath;
	}

	public void setTransePath(String transePath) {
		this.transePath = transePath;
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

	public Boolean getCheckOnlinePermission() {
		return checkOnlinePermission != null ? checkOnlinePermission : false;
	}

	public void setCheckOnlinePermission(Boolean checkOnlinePermission) {
		this.checkOnlinePermission = checkOnlinePermission;
	}

	public Integer getCheckOnlineTime() {
		return checkOnlineTime;
	}

	public void setCheckOnlineTime(Integer checkOnlineTime) {
		this.checkOnlineTime = checkOnlineTime;
	}

	@Override
	public CourseTaskAnswerBase createAnswer(Map<String, String[]> request,BaseDaoNoGenericsImp baseDao, Session session) {
		// TODO Auto-generated method stub
		CouserWordAnswer couserWordAnswer = new CouserWordAnswer();
		couserWordAnswer.setCourseTask(this);
		couserWordAnswer.setProcess(100);
		
		return couserWordAnswer;
	}
	@Override
	public CourseTaskAnswerBase createAnswer(Map<String, String[]> request, CourseServer courseServer, JSONObject temp, Session session ) throws Exception {
		
		return createAnswer(request, courseServer.getDao(), session);
	}
 
	
	@Override
	public void getJsonData(JSONObject temp ,HttpServletRequest request) {
		// TODO Auto-generated method stub

		super.getJsonData(temp, request);
		
		temp.put("fileName", "");
		temp.put("otherId", "");
        temp.put("otherName", "");	
		temp.put("finishtype", this.getFinishtype());
		temp.put("fromtype", this.getFromSourceType());
		temp.put("minviewTime",this.getMinviewTime());
		String requestUrl ="";
		String path= GlobalInfo.getResourceUrl()+this.getTransePath();
		if(this.docType==WordType.pdf||GlobalInfo.getPublicNet()) {
			path=GlobalInfo.getResourceUrl()+this.getFilePath();
		}
		String  str1 =   requestUrl + path;
		//判断是公网服务器还是内网服务器，公网服务器则调用微软服务，直接读取源文件，内网则读取转换后的pdf文件
		temp.put("minviewtime", minviewTime);
    	//temp.put("isPublic", GlobalInfo.getPublicNet());
		temp.put("url",  CommonHelper.getAdaptPath(str1));
		if(this.getFromSourceType()==2) {
			temp.put("otherId", "");
			temp.put("otherName", this.getUploadFileName());
		} else {
			temp.put("fileName",this.getUploadFileName());
		}
		temp.put("checkOnlinePermission", this.getCheckOnlinePermission());
		temp.put("checkOnlineTime", this.getCheckOnlineTime() != null ? this.getCheckOnlineTime() : 0);
	}
	public JSONObject getUpdateParam(String type) {

		JSONObject jsonObject=new JSONObject();
		jsonObject.put("uploadName", this.uploadFileName);
		
		CourseTaskWord courseTaskWord=(CourseTaskWord)(this.getCourseTaskBases().size()!=0?
				this.getCourseTaskBases().get(this.getCourseTaskBases().size()-1):null);
		
		jsonObject.put("path", courseTaskWord.getFilePath());
		
		jsonObject.put("name", this.getTitle());
		
		jsonObject.put("id", this.getId());
		
		jsonObject.put("type", this.getTypeText());
		
		return jsonObject;
		
	}
	@Override
	public CourseTaskWord clone() throws CloneNotSupportedException {
		
		CourseTaskWord c_courseTaskWord=(CourseTaskWord)(super.clone());
		c_courseTaskWord.setCourseTaskBases(new ArrayList<CourseTaskBase>());
		c_courseTaskWord.setOwner(null);
		c_courseTaskWord.setCreateTime(new Timestamp(System.currentTimeMillis()));
		 
		return c_courseTaskWord;
	}
	@Override
	public Float getClassHour() {
		
		return getMinviewTime()+0f;
	}
	@Override
	public Double getMemberTaskScore(CourseMemberAnswer courseMemberAnswer) {
		if(this.getRefTask() != null)
		{
			return this.getRefTask().getMemberTaskScore(courseMemberAnswer);
		}
		return null;
	}
}
