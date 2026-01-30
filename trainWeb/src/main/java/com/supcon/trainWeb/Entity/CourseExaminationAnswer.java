package com.supcon.trainWeb.Entity;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.servlet.http.HttpServletRequest;

import org.apache.bcel.generic.IF_ACMPEQ;
import org.hibernate.Session;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.TableObj.TableOperResult;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.CourseTaskType_enum;
import com.supcon.trainWeb.Entity.enumClass.ExamError_enum;
import com.supcon.trainWeb.Entity.enumClass.PassCondition_enum;
import com.supcon.trainWeb.Entity.enumClass.Question_Enum;
import com.supcon.trainWeb.Server.CourseServer;
import com.supcon.trainWeb.Server.TrainWebServer;

import net.bytebuddy.asm.Advice.Return;

/**课程考试任务答案类，聚合考试答卷
 *
 */
@Entity
public class CourseExaminationAnswer extends CourseTaskAnswerBase{

	public CourseExaminationAnswer(){
		
		examinationReportList=new ArrayList<ExaminationReport>();
		exercisReportList=new ArrayList<ExaminationReport>();
	}
	
	@Override
	public boolean isPass()
	{
		 
		if(examinationReportList.size() == 0)
		{
			return false;
		}
		
		CourseTaskExamination examCourse=(CourseTaskExamination)(this.getCourseTask());
		if(examCourse.getPassCondition() != null && examCourse.getPassCondition().equals(PassCondition_enum.SUBMITED)) {//提交考试任务完成考试任务
			return true;
		} 
		
		ExaminationReport examinationReport =examinationReportList.get(examinationReportList.size() - 1);
		
		return examinationReport.isPass();
		
	}
	 
	public JSONObject calcScore(List<ExaminationReport> examinationReports){
		
		JSONObject ret = new JSONObject();
		
		if (examinationReports.size() > 0) {
			
			if (!examinationReports.get(examinationReports.size() - 1).getMarkingState()) {

				return null;
				
			} else {

				ret.put("score", examinationReports.get(examinationReports.size() - 1).getCurrentScore());
				
				ret.put("id", examinationReports.get(examinationReports.size() - 1).getId());
				
				return ret;
			}
		} else {
			
			return null;
		}
	}
	//获取成绩
	public JSONObject getScore()
	{
		 
		List<ExaminationReport> examinationReports= getExaminationReportList();
    	return calcScore(examinationReports);
	}
	//获取练习得分成绩
		public JSONObject getExercisScore()
		{
			 
			List<ExaminationReport> examinationReports= getExercisReportList();
	    	return calcScore(examinationReports);
		}
		
	@OneToMany(cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="courseExamAnswer_id")
	@OrderColumn(name="examinationReportListIndex")
	private List<ExaminationReport> examinationReportList;
	@OneToMany(cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="courseExerciseAnswer_id")
	@OrderColumn(name="exercisReportListIndex")
	private List<ExaminationReport> exercisReportList;
	@Column
	private double passmark;
	
	@Column
	private Date startTime;
	@Column
	private Date endTime;
	
	public double getPassmark() {
		return passmark;
	}
	public void setPassmark(double passmark) {
		this.passmark = passmark;
	}
	public List<ExaminationReport> getExaminationReportList() {
		return examinationReportList;
	}
	
	public void setExaminationReportList(List<ExaminationReport> examinationReportList) {
		this.examinationReportList = examinationReportList;
	}
	
	public List<ExaminationReport> getExercisReportList() {
		return exercisReportList!=null?exercisReportList:new ArrayList<>();
	}
	public void setExercisReportList(List<ExaminationReport> exercisReportList) {
		this.exercisReportList = exercisReportList;
	}
	public Date getStartTime() {
		return startTime;
	}
	public void setStartTime(Date startTime) {
		this.startTime = startTime;
	}
	public Date getEndTime() {
		return endTime;
	}
	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}
	
	@Override
	public JSONObject update(Map<String, String[] > request, CourseServer courseServer, Session session) throws Exception {
		
		ExaminationPaper examinationPaper=((CourseTaskExamination)this.getCourseTask()).getExaminationPaper();
		//为试卷报表赋值
		ExaminationReport examinationReport=new ExaminationReport();
		examinationReport.setExaminationPaper(examinationPaper);
		BaseDaoNoGenericsImp baseDaoNoGenerics=courseServer.getDao();
		//examinationReport.setExaminationMember(examinationMember);
		JSONObject workflowre=new JSONObject();
		
		examinationReport.setCourseExaminationAnswer(this);
		String courseId= CommonHelper.getParam(request,"courseid");
		Course oCourse = baseDaoNoGenerics.findById(session,courseId, Course.class);
		examinationReport.setCourse(oCourse);
		
		JSONObject obj =oCourse.getSourceJSON();
		if(obj != null){
			examinationReport.setSourceFromJSONStr(obj.toJSONString());
		}
	
		JSONObject ret=null;
		try {
			ret=courseServer.getExaminationServer().submitReport(request , session, examinationPaper, examinationReport,workflowre);
		} catch (Exception e) {
			
			throw e;
		}

		
			
		//((CourseTaskExamination)this.getCourseTask()).getExam_runtime_State().put(examinationReport.getEmployee(), ExamError_enum.submit);
		((CourseTaskExamination)this.getCourseTask()).putExamEmpRuntimeState(examinationReport.getEmployee(), ExamError_enum.submit,baseDaoNoGenerics,session);
		
		if(((CourseTaskExamination)this.getCourseTask()).getCourseTaskType().equals(CourseTaskType_enum.examinationtask)) {
			this.getExaminationReportList().add(examinationReport);
		}else {
			this.getExercisReportList().add(examinationReport);
		}
		
		
		this.setProcess(100);
		baseDaoNoGenerics.save(session,examinationReport);
		
		 if(CommonHelper.getParam(request,"fihishTime") != null && !CommonHelper.getParam(request,"fihishTime").isEmpty())
		 {
			  setUseTime (
					  ((int) (((CourseTaskExamination)this.getCourseTask()).getExaminationTime()  -   Integer.parseInt( CommonHelper.getParam(request,"fihishTime"))) )/1000);
		 }
		 
		 if(ret != null) {
			 workflowre.putAll(ret);
		 }
		 
		return  workflowre;
	}
	@Override
	public String getTaskScore() {
		if(this.getScore()!=null) {
			return this.getScore().getString("score");
		}else {
			return "";
		}
	}
	@Override
	public void setJsonData(JSONObject temp) {
		super.setJsonData(temp);
		boolean hasMarked=false;
		if(examinationReportList.size() > 0)
		{
			hasMarked = examinationReportList.get(examinationReportList.size()-1).getMarkingState();
		}else if(exercisReportList.size()>0) {
			hasMarked = exercisReportList.get(exercisReportList.size()-1).getMarkingState();
		}
		
		//for (ExaminationReport examinationReport : examinationReportList) 
	//	{
			
			///if(examinationReport.getMarkingState()) {
				//hasMarked=true;
		//	}
	//	}
		
		
		if(temp.getBooleanValue("canReCheck"))
		{
			if(examinationReportList.size() -1 >= temp.getIntValue("fixTime"))
			{
				temp.put("caninto", "0");
			}
			else
			{
				temp.put("caninto", "1");
			}
				
		}
		else
		{
			if(examinationReportList.size() >= 1)
			{
				temp.put("caninto", "0");
			}
			else
			{
				temp.put("caninto", "1");
			}
		}
		
		if(examinationReportList.size() > 0)
		{
			temp.put("examinationReportid", examinationReportList.get(examinationReportList.size()-1).getId());
		}else {
			temp.put("examinationReportid", exercisReportList.get(exercisReportList.size()-1).getId());
		}
		temp.put("hasMarked", hasMarked);
	}
	@Override
	public JSONObject getJSONData() {
		JSONObject obj=super.getJSONData();
		obj.put("ispass", isPass());
		if(getScore()!=null) {
			obj.putAll(getScore());
		}
		return obj;
	}
}
