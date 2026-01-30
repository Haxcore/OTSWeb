package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.util.Map;
import java.util.UUID;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Version;
import org.hibernate.annotations.GenericGenerator;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.LangHelper;
import com.supcon.organizeEntity.Employee;

//任课讲师评价
@Entity
@Table
public class CourseTeachingComment implements Cloneable{
	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private	String id;
	 
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	 
	@Override
	public int hashCode() {//注意，这里重写与否决定于结果 
		return id.hashCode();
	}
		
	public CourseTeachingComment()
	{
		 
		setId(UUID.randomUUID().toString());
	}

	public void getJsonData(JSONObject temp)
	{
		temp.put("id",  getId());
 		temp.put("type",  getLecturer() != null ? LangHelper.getMessage(getLecturer().getLecturerType().toString()) : "");
		temp.put("knowledgeRate",  getKnowledgeRate());
		temp.put("attitudeRate",  getAttitudeRate());
		temp.put("interactionRate",  getInteractionRate());
		temp.put("flexibleRate",  getFlexibleRate());
		temp.put("explainRate",  getExplainRate());
		temp.put("lecturer",  getLecturer() == null ?"": getLecturer().getName());
		temp.put("lecturerId",  getLecturer() == null ?"": getLecturer().getId());
		temp.put("user",  getCourseOverallComment() != null ? getCourseOverallComment().getEmployee().getName() : "" );
		temp.put("ecode",  getCourseOverallComment() != null ? getCourseOverallComment().getEmployee().getCode() : "" );
		temp.put("createtime",  getCourseOverallComment() != null ? getCourseOverallComment().getCreatetime() : "" );
		
		//计算加权评分
		JSONObject  courseFilterEvaluateCfgMap= CommonHelper.getCourseFilterEvaluateCfgMap().getJSONObject("teacher");
		
		double specially =1;
		double attitude =1;
		double interactive =1;
		double flexibility =1;
		double clarity =1;

		if(courseFilterEvaluateCfgMap.get("specially") != null) {
			specially = courseFilterEvaluateCfgMap.getDoubleValue("specially");
		}

		if(courseFilterEvaluateCfgMap.get("attitude") != null) {
			attitude = courseFilterEvaluateCfgMap.getDoubleValue("attitude");
		}

		if(courseFilterEvaluateCfgMap.get("interactive") != null) {
			interactive = courseFilterEvaluateCfgMap.getDoubleValue("interactive");
		}
		
		if(courseFilterEvaluateCfgMap.get("flexibility") != null) {
			flexibility = courseFilterEvaluateCfgMap.getDoubleValue("flexibility");
		}

		if(courseFilterEvaluateCfgMap.get("clarity") != null) {
			clarity = courseFilterEvaluateCfgMap.getDoubleValue("clarity");
		}

		double sum=getKnowledgeRate()*specially+getAttitudeRate()*attitude+getInteractionRate()*interactive + getFlexibleRate()*flexibility + getExplainRate() *clarity;
		double base =specially + attitude+ interactive + flexibility +clarity;
		double avg=sum/base;
		temp.put("avgTeacherRateSum",  sum);
		temp.put("avgTeacherRateBase",  base);
 		temp.put("avgTeacherRate", Double.parseDouble((String.format("%.1f", avg))));
		
 	}
	
	@Version
	private int version; 
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false; 
		CourseTeachingComment other = (CourseTeachingComment) obj;
		 return	 (id.equals(other.getId())); 
	}
    
	//任课讲师
	@ManyToOne(fetch = FetchType.LAZY )
    @JoinColumn(name="lecturer")
	private Lecturer lecturer;
	
	//专业知识水平
	@Column
	private Double knowledgeRate;

	//教学态度
	@Column
	private Double attitudeRate;

	//课程互动性
	@Column
	private Double interactionRate;

	//教学形式灵活
	@Column
	private Double flexibleRate;

	//讲解清楚
	@Column
	private Double explainRate;
	
	//所属的课程评价
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="teach_comment_id")
	private  CourseOverallComment  courseOverallComment;	
	
	public int getVersion() {
		return version;
	}
	public void setVersion(int version) {
		this.version = version;
	}

	
	public Lecturer getLecturer() {
		return lecturer;
	}
	public void setLecturer(Lecturer lecturer) {
		this.lecturer = lecturer;
	}
	public Double getKnowledgeRate() {
		return knowledgeRate;
	}
	public void setKnowledgeRate(Double knowledgeRate) {
		this.knowledgeRate = knowledgeRate;
	}
	public Double getAttitudeRate() {
		return attitudeRate;
	}
	public void setAttitudeRate(Double attitudeRate) {
		this.attitudeRate = attitudeRate;
	}
	public Double getInteractionRate() {
		return interactionRate;
	}
	public void setInteractionRate(Double interactionRate) {
		this.interactionRate = interactionRate;
	}
	public Double getFlexibleRate() {
		return flexibleRate;
	}
	public void setFlexibleRate(Double flexibleRate) {
		this.flexibleRate = flexibleRate;
	}
	public Double getExplainRate() {
		return explainRate;
	}
	public void setExplainRate(Double explainRate) {
		this.explainRate = explainRate;
	}
	
	public CourseOverallComment getCourseOverallComment() {
		return courseOverallComment;
	}
	public void setCourseOverallComment(CourseOverallComment courseOverallComment) {
		this.courseOverallComment = courseOverallComment;
	}
	@Override
	public CourseTeachingComment clone() throws CloneNotSupportedException {
		CourseTeachingComment courseTaskMark=(CourseTeachingComment)super.clone();
		return courseTaskMark;
	}
	
}
