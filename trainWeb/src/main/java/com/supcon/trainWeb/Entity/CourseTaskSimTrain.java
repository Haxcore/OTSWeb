package com.supcon.trainWeb.Entity;


import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.servlet.http.HttpServletRequest;

import org.hibernate.Session;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.HttpRequestUtil;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.PassCondition_enum;
import com.supcon.trainWeb.Server.CourseServer;

import net.bytebuddy.asm.Advice.This;


@Entity
public class CourseTaskSimTrain extends CourseTaskBase{
	
	public CourseTaskSimTrain() {
		
		examinationTime=0;
		passCondition=PassCondition_enum.SUBMITED;
		passRate=60;
		 
	}
	@ManyToOne(fetch = FetchType.LAZY )
    @JoinColumn(name="employee")
	private Employee employee;
	@Column
	private String paperId;
	@Column
	private String paperName;
	@Column
	private String examId;//远程发布的考试id
	@Column
	private long examinationTime=0;//考试时间
	@Column
	private PassCondition_enum passCondition;
	 
	private Double totalScore;
	
	 
	
	/*@Column
	private String profile;
	
	public String getProfile() {
		 
		return profile;
	}
	public void setProfile(String profile) {
		this.profile = profile;
	}*/
	public double getTotalScore() {
		return totalScore;
	}
	public void setTotalScore(double totalScore) {
		this.totalScore = totalScore;
	}
	public String getExamId() {
		return examId;
	}
	public void setExamId(String examId) {
		this.examId = examId;
	}
	@Column(nullable = true)
	private double passRate;
	
	public double getPassRate() {
		return passRate;
	}
	public void setPassRate(double passRate) {
		this.passRate = passRate;
	}
	public String getPaperId() {
		return paperId;
	}
	public void setPaperId(String paperId) {
		this.paperId = paperId;
	}
	public String getPaperName() {
		return paperName;
	}
	public void setPaperName(String paperName) {
		this.paperName = paperName;
	}
	@Override
	public void getJsonData(JSONObject temp,HttpServletRequest request)
	{
		super.getJsonData(temp, request);
		
		long time= getExaminationTime();
		
		temp.put("examinationTime", time/(60*1000));
		
		temp.put("passRate",this.passRate);
		
		temp.put("allScore", 100);
		
		//temp.put("profile", this.getProfile());
		
		temp.put("paperName",this.paperName);
		
		temp.put("paperId",this.paperId);
		
		temp.put("paperList", new JSONArray());
		
		temp.put("passType", getPassCondition().toString());
		
		temp.put("examid", this.getExamId());
		
		temp.put("courseid", this.getOwner().getId());
		
		temp.put("taskid", this.getId());
		/*
		 * JSONArray paperArray=new JSONArray();
		 * 
		 * temp.put("paperList", paperArray);
		 */
		
		
		
		String paperId=this.paperId;
		String backUrl="/mainFrame/trainWeb/course/CourseDetail";//截取?号后面的字符
		String url="/mainFrame/trainWeb/class/examinationExam.jsp?paperId="+paperId
				+"&taskId="+this.getId()
				+"&courseId="+this.getOwner().getId()
				+"&parentId="+this.getId()
				+"&rootId="+this.getOwner().getId()
				+"&back="+backUrl
				+"&type="+"forCourse";
		temp.put("minviewtime",0);
		temp.put("url", url);
		
	}
 
	@Override
	public void update(HttpServletRequest request, BaseDaoNoGenericsImp dao)
	{
		super.update(request, dao);
	 
		
		String paperId=request.getParameter("paperId");
		
		//String paperName=request.getParameter("paperName");
		
		CourseTaskSimTrain courseTaskExamination = this;
		
		courseTaskExamination.setEmployee(dao.findById(GlobalInfo.getUserInfo(), Employee.class));
		
		Long examinationTime=Long.parseLong(request.getParameter("examinationTime"))*60*1000;
		
		courseTaskExamination.setPaperId(paperId);
		
		//courseTaskExamination.setPaperName(paperName);
		
		courseTaskExamination.setExaminationTime(examinationTime);
			
		//courseTaskExamination.setPassCondition(PassCondition_enum.valueOf(request.getParameter("passType")));
			
		courseTaskExamination.setPassRate(request.getParameter("passRate")!=null&&!request.getParameter("passRate").isEmpty()?
				
		Double.parseDouble(request.getParameter("passRate")):0);
		
		//courseTaskExamination.setTotalScore(Double.parseDouble(request.getParameter("allScore")));
		
		//courseTaskExamination.setProfile(request.getParameter("profile"));
	}
	
	
	@Override
	public String getTypeText()
	{
		return ""+LangHelper.getMessage("simtraintask")+"";
	}
	@Override
	public String getType()
	{
		return this.getCourseTaskType().toString();
	}
	@Override
	public CourseTaskAnswerBase createAnswer(Map<String, String[]> request,BaseDaoNoGenericsImp baseDaoNoGenerics,Session session) {

		CourseSimTrainAnswer courseSimtrainAnswer = new CourseSimTrainAnswer();
		
		String dataString=CommonHelper.getParam(request,"data");
		
		JSONArray ary = dataString == null ? new JSONArray(): JSONArray.parseArray(dataString);
		
		List<Answer> answers=new ArrayList<Answer>();
		
		double scoreGet=0;
		
		for(int i=0; i<ary.size(); ++i)
		{
			JSONObject temp = ary.getJSONObject(i);
			if(temp.getString("id")==null||temp.getString("id").isEmpty()) {
			continue;
		}
		Question question = baseDaoNoGenerics.findById(session,temp.getString("id"),Question.class);
		
		Answer answer = question.createAnswer(session,temp,baseDaoNoGenerics);
		//temp在answer中取得每个回答的分值
		scoreGet+=temp.getDoubleValue("score");
		
			baseDaoNoGenerics.save(session,answer);	
			
			answers.add(answer);
		}
		String courseId=CommonHelper.getParam(request,"courseid");
		courseSimtrainAnswer.setCourseTask(this);
		courseSimtrainAnswer.setProcess(100);
		courseSimtrainAnswer.setPassmark(this.passRate);
		if(CommonHelper.getParam(request,"fihishTime") != null && !CommonHelper.getParam(request,"fihishTime").isEmpty())
		{
			 courseSimtrainAnswer.setUseTime ( (int) (getExaminationTime() -   Integer.parseInt( CommonHelper.getParam(request,"fihishTime"))) /1000);
		}
		return courseSimtrainAnswer;
	}
	@Override
	public CourseTaskAnswerBase createAnswer(  CourseServer courseServer, JSONObject temp ) throws Exception {
		
		CourseSimTrainAnswer courseSimtrainAnswer = new CourseSimTrainAnswer();
		
		String courseId=temp.getString("courseid");
		String examId=temp.getString("examid");
		String userId=temp.getString("userID");
		boolean isPass=temp.getIntValue("ispass")==1;
	    //int examTime=temp.getIntValue("examtime");
	    double score=temp.getDoubleValue("score");
	    String detail=temp.getString("result");
	    //courseSimtrainAnswer.setUseTime(examTime);
	    courseSimtrainAnswer.setPass(isPass);
	    courseSimtrainAnswer.setCurrentScore(score);
	    courseSimtrainAnswer.setDetailOperation(detail);
	    courseSimtrainAnswer.setPass(isPass);
	    courseSimtrainAnswer.setOverTime(new Timestamp(System.currentTimeMillis()));
	    if(temp.getInteger("type")==1) {
			courseSimtrainAnswer.setProcess(100);
	    }
	    courseSimtrainAnswer.setCourseTask(this);
		
		return courseSimtrainAnswer;
	}
	public Employee getEmployee() {
		return employee;
	}
	public void setEmployee(Employee employee) {
		this.employee = employee;
	}
	public long getExaminationTime() {
		return examinationTime;
	}
	public void setExaminationTime(long examinationTime) {
		this.examinationTime = examinationTime;
	}
	public PassCondition_enum getPassCondition() {
		return passCondition;
	}
	public void setPassCondition(PassCondition_enum passCondition) {
		this.passCondition = passCondition;
	}
	@Override
	public CourseTaskSimTrain clone() throws CloneNotSupportedException {
		CourseTaskSimTrain e=(CourseTaskSimTrain)super.clone();
		
		return e;
	}
	@Override
	public boolean deleteBefore() {
		//删除任务之前，先删除远程的实训考试
		JSONObject param=new JSONObject();
		param.put("examid", this.getExamId());
		JSONObject result=HttpRequestUtil.httpPost(GlobalInfo.getRemoteUrl()+"/home/delExamTask", param, false);
		
		if(result==null||result.getIntValue("error")!=0) {
			
			return false;
		}
		return true;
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
		CourseMemberAnswer courseMemberAnswer=this.getOwner().getAnswer(employee);
		
		if(courseMemberAnswer==null) {
			return false;
		}
		Set<CourseTaskAnswerBase>	courseTaskAnswerBases=courseMemberAnswer.getCourseTaskAnswerBaseList();
		
		for (CourseTaskAnswerBase courseTaskAnswerBase : courseTaskAnswerBases) {
			
			if(courseTaskAnswerBase.getCourseTask().equals(this)) {
				
				return ((CourseSimTrainAnswer)courseTaskAnswerBase).isPass();
			}
		}
		return false;
	}
}
