package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.Lob;
import javax.persistence.ManyToMany;
import javax.persistence.MapKeyColumn;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;

import org.hibernate.Session;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.CourseTaskType_enum;
import com.supcon.trainWeb.Entity.enumClass.Courseware_enum;
import com.supcon.trainWeb.Entity.enumClass.ExamError_enum;
import com.supcon.trainWeb.Entity.enumClass.PassCondition_enum;
import com.supcon.trainWeb.Server.CourseServer;

@Entity 
@Table
public class CourseTaskOffline extends CourseTaskBase {

	public CourseTaskOffline(){
		
		totalScore=0;
		passRate=0;
		currentScore=0;
		rateMethodType=0;
		studyTime= 0.0;
		courseTeacherNodes=new HashSet<CourseTeacherNode>();
		setCourseOffineTaskResourceSet(new HashSet<CourseOffineTaskResource>());
		
	}
	/**
	 * 线下任务总分
	 */
	private double totalScore;
	
	/**
	 * 合格率
	 */
	private double passRate;
	
	/**
	 * 当前获得成绩
	 */
	private double currentScore;
	
	/**
	 * 评分方法：0：计分制；1：等级制；1：合格不合格制
	 */
	@Column(nullable=true)
	private Integer rateMethodType;
	
	/**
	 * 学习时长
	 */
	@Column(nullable=true)
	private Double studyTime;
	
	/**
	 * 线下任务说明
	 */
	/*@Lob
	 private String profile; */
	@Column(nullable=true)
	private Integer markMode=0;
	@Override
	public Integer getMarkMode() {
		return markMode;
	}
	public void setMarkMode(Integer markMode) {
		this.markMode = markMode;
	}
	/**
	 * 线下任务教师集合
	 */
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="Offline_ID")
	private Set<CourseTeacherNode> courseTeacherNodes;
	
	
	/**
	 * 线下任务培训资源集合
	 */
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="OfflineResourceID")
	private Set<CourseOffineTaskResource> courseOffineTaskResourceSet;
	
	/*复制对象的id*/
	@Column(nullable=true)
	private String  sourceId;
	
	public Set<CourseTeacherNode> getCourseTeacherNodes() {
		return courseTeacherNodes;
	}
	public void setCourseTeacherNodes(Set<CourseTeacherNode> courseTeacherNodes) {
		this.courseTeacherNodes = courseTeacherNodes;
	}
	public double getTotalScore() {
		return totalScore;
	}
	public void setTotalScore(double totalScore) {
		this.totalScore = totalScore;
	}
	
	public double getPassRate() {
		return passRate;
	}
	public void setPassRate(double passRate) {
		this.passRate = passRate;
	}
	public double getCurrentScore() {
		return currentScore;
	}
	public void setCurrentScore(double currentScore) {
		this.currentScore = currentScore;
	}
	
	public Integer getRateMethodType() {
		return rateMethodType;
	}
	public void setRateMethodType(Integer rateMethodType) {
		this.rateMethodType = rateMethodType;
	}
	
	public Double getStudyTime() {
		return studyTime;
	}
	public void setStudyTime(Double studyTime) {
		this.studyTime = studyTime;
	}	
			
	public Set<CourseOffineTaskResource> getCourseOffineTaskResourceSet() {
		return courseOffineTaskResourceSet;
	}
	public void setCourseOffineTaskResourceSet(Set<CourseOffineTaskResource> courseOffineTaskResourceSet) {
		this.courseOffineTaskResourceSet = courseOffineTaskResourceSet;
	}
	/*	public String getProfile() {
		return profile;
	}
	public void setProfile(String profile) {
		this.profile = profile;
	}*/
	@Override
	public String getTypeText()
	{
		return ""+LangHelper.getMessage("auto_1680")+"";
	}
	public String getType()
	{
		return CourseTaskType_enum.offlinetask.toString();
	}
	
	public String getSourceId() {
		return sourceId;
	}
	public void setSourceId(String sourceId) {
		this.sourceId = sourceId;
	}
	@Override
	public boolean deleteBefore(BaseDaoNoGenericsImp dao) {
		
		for (CourseTeacherNode courseTeacherNode : courseTeacherNodes) {
			courseTeacherNode.getLecturer().getCourseTeacherNode().remove(courseTeacherNode);
			courseTeacherNode.setLecturer(null);
			dao.delete(courseTeacherNode);
		}
		
		for (CourseOffineTaskResource courseTeacherNode : courseOffineTaskResourceSet) {			
 			dao.delete(courseTeacherNode);
		}
		
		
		return true;
	}
	@Override
	public void getJsonData(JSONObject temp,HttpServletRequest request)
	{
		super.getJsonData(temp, request);
		
		temp.put("passRate", this.getPassRate());
		temp.put("allScore", this.getTotalScore());
		//temp.put("profile", this.getProfile());
		temp.put("name", this.getTitle());
		temp.put("teachers",getTeacherArray());
		temp.put("rank", this.getRateMethodType() != null ?  this.getRateMethodType() : 0);
		temp.put("studyTime", this.getStudyTime());
		temp.put("markMode", this.getMarkMode()!=null?this.getMarkMode():1);
	}
	private JSONArray getTeacherArray() {
		 JSONArray techers=new JSONArray();
		 //Map<Lecturer,Integer> lecs=this.lecturer_classTime;
		 Set<CourseTeacherNode> teacherNodes=this.courseTeacherNodes;
		 List<Lecturer> lecs=this.getOwner().getLecturerList();
		 for (Lecturer lecturer : lecs) {
			JSONObject lec=new JSONObject();
			float initTime=0;
			lec.put("id", lecturer.getId());
			lec.put("name",lecturer.getName());
			Timestamp teacherTime=null;
			for (CourseTeacherNode ts : teacherNodes) {
				if(ts.getLecturer().equals(lecturer)) {
					initTime=ts.getClassTime();
					teacherTime=ts.getTeacherTime();
				}
			}
			lec.put("classTime",initTime);
			lec.put("teacherTime",teacherTime!=null?teacherTime.toString():null);
			techers.add(lec);
		}
		return techers;
	}
	@Override
	public void update(HttpServletRequest request, BaseDaoNoGenericsImp dao)
	{
		super.update(request, dao);
		String rateStr= request.getParameter("rank");
		if(rateStr !=null && !rateStr.isEmpty()){
			if(rateStr.equals("0")){
				this.setRateMethodType(0);
				this.setTotalScore(Double.parseDouble(request.getParameter("allScore")));
				this.setPassRate(Double.parseDouble(request.getParameter("passRate" )));
			}else {
				this.setRateMethodType(Integer.parseInt(rateStr));
			}	 	
		}
		
		if(request.getParameter("studyTime") !=null && !request.getParameter("studyTime").isEmpty()){
			this.setStudyTime(Double.parseDouble(request.getParameter("studyTime")));
		}	
	 
	 //   this.setProfile(request.getParameter("profile"));
	    this.setTitle(request.getParameter("name"));
	    this.setCourseTaskType(CourseTaskType_enum.offlinetask);
		//更新关联任务--当前关系为OneToOne
	    if(request.getParameter("refTask")!=null) {
	    	JSONObject refTask=JSON.parseObject(request.getParameter("refTask"));
	    	if(refTask.get("id")!=null && !refTask.getString("id").isEmpty() ) {
	    		CourseTaskBase ref=dao.findById(refTask.getString("id"),CourseTaskBase.class);
	    		if(ref.getRefTask()!=null) {
	    			ref.getRefTask().setRefTask(null);
	    		}
	    		ref.setRefTask(this);
	    		this.setRefTask(ref);
	    		dao.update(ref);
	    	}else {
	    		//清空关联任务
		    	if(this.getRefTask()!=null) {
		    		this.getRefTask().setRefTask(null);
		    		this.setRefTask(null);
		    	}
	    	}
	    }else {
	    	//清空关联任务
	    	if(this.getRefTask()!=null) {
	    		this.getRefTask().setRefTask(null);
	    		this.setRefTask(null);
	    	}
	    }
	    //更新评分模式
	    String markMode=request.getParameter("markMode");
	    if(markMode!=null&&!markMode.isEmpty()) {
	    	this.setMarkMode(Integer.parseInt(request.getParameter("markMode")));
	    }
	    Set<CourseTeacherNode> teacherNodes=this.courseTeacherNodes;
	    
	    List<Lecturer> ts=this.getOwner().getLecturerList();
	    JSONArray teachers=JSONArray.parseArray(request.getParameter("teachers"));
	    for (Lecturer lecturer : ts) {
	    	float initTime=0;
	    	Timestamp teacherTime=null;
		    for (Object object : teachers) {
				JSONObject tec=(JSONObject)object;
				if(lecturer.getId().equals(tec.getString("id"))){
					initTime=tec.getFloat("classTime")!=null?tec.getFloat("classTime"):0;
					String tStr=tec.getString("teacherTime");
					teacherTime=tStr!=null&&!tStr.isEmpty()?Timestamp.valueOf(tec.getString("teacherTime")):null;
				}
			}
		    CourseTeacherNode cs=new CourseTeacherNode();
		    for (CourseTeacherNode ct : teacherNodes) {
				if(ct.getLecturer().equals(lecturer)) {
					
					cs=ct;
					break;
				}
			}

			
			
			cs.setTeacherTime(teacherTime);
		    lecturer.getCourseTeacherNode().add(cs);
			cs.setLecturer(lecturer);
			cs.setCourseTaskOffline(this);
			cs.setClassTime(initTime);
			
			this.courseTeacherNodes.add(cs);
		}
	}
	@Override
	public CourseTaskAnswerBase createAnswer(Map<String, String[]> request,BaseDaoNoGenericsImp baseDaoNoGenerics, Session session) {
		CourseOfflineAnswer cAnswer=new CourseOfflineAnswer();
		//线下任务评分即等于提交，完成进度为100
		cAnswer.setProcess(100);
		
		cAnswer.setCourseTask(this);
		
		String scoreStr=CommonHelper.getParam(request,"score");//计分		
		String rankScoreStr=CommonHelper.getParam(request,"rankScore");//等级	
		String qRankScoreStr=CommonHelper.getParam(request,"qRankScore");//合格
		
		String score="";
		
		if(this.rateMethodType == null){
			if(scoreStr != null && !scoreStr.isEmpty()){
				score=scoreStr;
			}
			cAnswer.setCurrentScore(Double.parseDouble(score));//历史数据
		}else{
			switch (this.rateMethodType) {
			case 0:{
				if(scoreStr != null && !scoreStr.isEmpty()){
					score=scoreStr;
				}
				break;
			}
			case 1:{
				if(rankScoreStr != null && !rankScoreStr.isEmpty()){
					score=rankScoreStr;
				}
				break;
			}
			case 2:{
				if(qRankScoreStr != null && !qRankScoreStr.isEmpty()){
					score=qRankScoreStr;
				}
				break;
			}
			}
			cAnswer.setOfflineScore(score);
		}	
		
		return cAnswer;
	}
	@Override
	public CourseTaskAnswerBase createAnswer(Map<String, String[]> request, CourseServer courseServer, JSONObject temp ,Session session) {
		return createAnswer(request,courseServer.getDao(),session);
	}
	//@Override
	public boolean isComplete(Employee employee) {
		//判断该任务中该人员的完成情况
		if(!this.getMustDone()) {
			return true;
		}
		return this.isPass_Employee(employee);
	}
	private boolean isPass_Employee(Employee employee) {
		//多次培训后当前只取得最新一次记录
		CourseMemberAnswer courseMemberAnswer=this.getOwner().getAnswer(employee);
		
		if(courseMemberAnswer==null) {
			return false;
		}
		Set<CourseTaskAnswerBase>	courseTaskAnswerBases=courseMemberAnswer.getCourseTaskAnswerBaseList();
		
		for (CourseTaskAnswerBase courseTaskAnswerBase : courseTaskAnswerBases) {
			
			if(courseTaskAnswerBase.getCourseTask().equals(this)) {
				
				return ((CourseOfflineAnswer)courseTaskAnswerBase).isPass();
			}
		}
		return false;
	}
	@Override
	public double getAllScore() {
		return totalScore;
	}

	public String getRateMethodTypeText() {
		if(rateMethodType == null){
			return LangHelper.getMessage("z_0060");
		}
		switch(rateMethodType){
		case 0: 
			return LangHelper.getMessage("z_0060");
		case 1: 
			return LangHelper.getMessage("z_0063");
		case 2:
			return  LangHelper.getMessage("z_0061");
		default:
			return "";
		}
	}
	@Override
	public Double getMemberTaskScore(CourseMemberAnswer courseMemberAnswer) {

		Double sc=0d;
		if(courseMemberAnswer==null) {
			return 0d;
		}
		Set<CourseTaskAnswerBase>	courseTaskAnswerBases=courseMemberAnswer.getCourseTaskAnswerBaseList();
		
		for (CourseTaskAnswerBase courseTaskAnswerBase : courseTaskAnswerBases) {
			
			if(courseTaskAnswerBase.getCourseTask().equals(this)) {
				
				sc=((CourseOfflineAnswer)courseTaskAnswerBase).getMemberTaskScore();
			}
		}
		return sc;
	}
	//重写获取讲师集合字符串
	@Override
	public String getLectrueString() {
		StringBuilder ls=new StringBuilder();
		if(this.getCourseTeacherNodes()!=null) {
			for (CourseTeacherNode courseTeacherNode : courseTeacherNodes) {
				if(courseTeacherNode.getClassTime()>0) {
					ls.append(courseTeacherNode.getLecturer().getName());
				}
			}
		}
		return ls.toString();
	}
	@Override
	public boolean isPass(Employee employee) {
		
		return isPass_Employee(employee);
	}
	@Override
	public Float getClassHour() {
		
		if(studyTime==null) {
			return 0f;
		}
		return Float.parseFloat(studyTime.toString());
	}
	
	//判断线下任务是否有学员参与学习，且修改了评分类型
	public boolean IsTaskEvavaluteStyleChange(Course course,HttpServletRequest request) {
		boolean change=false;
		 

		//判断当前任务是否有学员参与学习
		boolean hasLearners=course.courseTaskHasLearner(this);
		
		if(!hasLearners) {//无学员参与学习
 			return false;
		}
		
		
		 //更新评分模式
	    String rank=request.getParameter("rank");
	    if(rank!=null&&!rank.isEmpty()) {
	    	Integer bfRank=Integer.parseInt(rank);
	    	Integer currentRank =this.getRateMethodType() != null ? this.getRateMethodType() : 0 ;
	    	if(bfRank != currentRank) {//有学员参与学习，且准备修改评分
	    		change=true;
	    		return change;
	    	}
	    	 
	    }
		
		return change;
		
	}
	

	
	
	@Override
	public CourseTaskOffline clone() throws CloneNotSupportedException {
		
		CourseTaskOffline c_courseTaskWord=(CourseTaskOffline)(super.clone());
		c_courseTaskWord.setCourseTaskBases(new ArrayList<CourseTaskBase>());
		c_courseTaskWord.setOwner(null);
		c_courseTaskWord.setCourseTeacherNodes(new HashSet<CourseTeacherNode>());
		c_courseTaskWord.setCourseOffineTaskResourceSet(new HashSet<CourseOffineTaskResource>());
		c_courseTaskWord.setSourceId(this.getId());
		return c_courseTaskWord;
	}
}
