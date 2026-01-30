package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.trainWeb.Entity.enumClass.CourseTaskType_enum;
import com.supcon.trainWeb.Entity.enumClass.ExamError_enum;
import com.supcon.trainWeb.Entity.enumClass.OTSTrainLearningState_enum;
import com.supcon.trainWeb.Server.CourseServer;

/**
 *OTS培训任务答案类
 * */
@Entity
public class CourseOTSTrainAnswer extends CourseTaskAnswerBase{

	public CourseOTSTrainAnswer(){
		setAnswerReports(new HashSet<OTSTrainAnswerReport>());	
	}
	
	@OneToMany(cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="otsTrainAnswer_id")
	@OrderColumn(name="answerReports")
	private Set<OTSTrainAnswerReport> answerReports;

	public Set<OTSTrainAnswerReport> getAnswerReports() {
		return answerReports;
	}

	public void setAnswerReports(Set<OTSTrainAnswerReport> answerReports) {
		this.answerReports = answerReports;
	}
		
	/*
	 * all : true:返回全部report,false:返回有效成绩的report
	 * */
	public List<OTSTrainAnswerReport> getAnswerReportList() {
		
		Set<OTSTrainAnswerReport>  reports = this.getAnswerReports() ;
		
		if(reports == null  || reports.size() == 0) {
			return new ArrayList<OTSTrainAnswerReport>();
		}
		
		Comparator<OTSTrainAnswerReport> mComparator=null;
		Function<OTSTrainAnswerReport, Timestamp> mfunction=OTSTrainAnswerReport::getCreateTime;
		mComparator=Comparator.comparing(mfunction);
		List<OTSTrainAnswerReport>	 reportsList= reports.stream().collect(Collectors.toList());
		reportsList.sort(mComparator.reversed());
		return reportsList;	
	}

	/*
	 * all : true:返回全部report,false:返回有效成绩的report
	 * */
	private  OTSTrainAnswerReport getLastAnswerReport() {
		 
		List<OTSTrainAnswerReport>	 reportsList= getAnswerReportList();
		
		return reportsList !=null && reportsList.size() > 0 ? reportsList.get(0) : null;	
	}
	
	@Override
	public boolean isPass() {	
		OTSTrainAnswerReport report =this.getLastAnswerReport();
		return report != null ? report.isPass() : false;
	}
	 
	public double getCurrentScore() {
		OTSTrainAnswerReport report =this.getLastAnswerReport();
		return report != null ? report.getCurrentScore() : 0d;
	}
 
	
	public JSONObject update(HttpServletRequest request, CourseServer courseServer) throws Exception {
		
		JSONObject workflowre=new JSONObject();
		
		this.setProcess(100);
		
		return  workflowre;
	}	
	
	
	@Override
	public void setJsonData(JSONObject temp) {
		super.setJsonData(temp);
		List<OTSTrainAnswerReport> reports=this.getAnswerReportList();
		OTSTrainAnswerReport report =reports != null && reports.size() > 0 ? reports.get(0) : null;
		temp.put("currentScore", report != null ? report.getCurrentScore() : 0d);
		temp.put("detailOperation",report != null ? report.getDetailOperation() : "");
		
		if(temp.get("canFix") != null && temp.getBooleanValue("canFix"))
		{
			if(reports.size() -1 >= temp.getLongValue("fixTime"))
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
			if(reports.size() >= 1)
			{
				temp.put("caninto", "0");
			}
			else
			{
				temp.put("caninto", "1");
			}
		}
		
	}
	 public  String getRedisKey(String id) {
		 String comKey=this.getCourseTask().getOwner().getId() + "_"+this.getCourseTask().getId() +"_"+id;
		 return comKey;
	 }
	
	@Override
	public String getTaskScore() {
		return  CommonHelper.roundNoOf( this.getCurrentScore() , 2);
	}
	
	
	
	public void update(Map<String, String[] > request, BaseDaoNoGenericsImp baseDaoNoGenerics, Session session, RedisStringUtil redisListUtil) {
		
		
		
		OTSTrainAnswerReport report =new OTSTrainAnswerReport();
 		String  scoreRecord=CommonHelper.getParam(request, "scoreRecord");

 		report.setScoreRecord(scoreRecord);
 		report.setDetailOperation(CommonHelper.getParam(request, "detailOperation"));
 		report.setOtsTrain((CourseTaskOTSTrain) this.getCourseTask());

		JSONObject scoreRecordObj=JSONObject.parseObject(scoreRecord);
		
		String  start=scoreRecordObj.getString("start");
		String  end=scoreRecordObj.getString("end");
		
	
		baseDaoNoGenerics.save(session,report);
	  
		if(start != null && !start.isEmpty() && end != null && !end.isEmpty()) {
			this.setUseTime((int) ((Long.parseLong(end) - Long.parseLong(start))/1000));//单位秒
		}else {
			this.setUseTime(0);
		}
	
		this.setProcess(100);
		this.getAnswerReports().add(report);

	}
	
	@Override
	public JSONObject update(Map<String, String[] >  request, CourseServer courseServer, Session session) throws Exception {
		 
		update(request,courseServer.getDao(),session,courseServer.getRedisStringUtil());
		
		return new JSONObject();
	}
	
	
	public String getScoreRecord() {
		OTSTrainAnswerReport report =this.getLastAnswerReport();
		return report != null ? report.getScoreRecord() : "";
	}
	
	public String getDetailOperation() {
		OTSTrainAnswerReport report =this.getLastAnswerReport();
		return report != null ? report.getDetailOperation() : "";
	}
	
	
}
