package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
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
import com.supcon.commonResource.LangHelper;
import com.supcon.organizeEntity.Employee;

//课程评价
@Entity
@Table
public class CourseTaskComment implements Cloneable{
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
	
	//评价时间
	@Column 
	private Timestamp createtime;
	
	public CourseTaskComment()
	{
		 
		setId(UUID.randomUUID().toString());
	 
		setCreatetime(new Timestamp(System.currentTimeMillis()));
	}

	public void getJsonData(JSONObject temp)
	{
		temp.put("id",  getId());
		temp.put("overallRate", (long)getOverallRate() == getOverallRate() ? (long)getOverallRate(): getOverallRate());//去掉结尾多余的.和0;());
		temp.put("contentRate",  getContentRate());
		temp.put("difficultyRate",  getDifficultyRate());
		temp.put("logicRate",  getLogicRate());
		temp.put("content",  getContent() == null || getContent().isEmpty() ? ""+LangHelper.getMessage("auto_1679")+"": getContent());	
		temp.put("creater",  getEmployee() == null ?"": getEmployee().getName());
		temp.put("createrId",  getEmployee() == null ?"": getEmployee().getId());
		temp.put("createtime", createtime == null?"":  createtime.toString());
		
	}
	
	@Version
	private int version; 
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false; 
		CourseTaskComment other = (CourseTaskComment) obj;
		 return	 (id.equals(other.getId())); 
	}
    
	//评价用户
	@ManyToOne(fetch = FetchType.LAZY )
    @JoinColumn(name="employee")
	private Employee employee;
	
	//所属课程
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="ownercourse")
	private  Course  course;
	
	//内容实用评分
	@Column
	private double contentRate;

	//难易程度评分
	@Column
	private double difficultyRate;

	//逻辑清晰评分
	@Column
	private double logicRate;
	
	//评语
	@Column(name="contentEx")
	@Lob
	private String content;
	
	public int getVersion() {
		return version;
	}
	public void setVersion(int version) {
		this.version = version;
	}

	public String getContent() {
		return content;
	}
	public void setContent(String content) {
		this.content = content;
	}


	public Course getCourse() {
		return course;
	}
	public void setCourse(Course course) {
		this.course = course;
	}

	public Employee getEmployee() {
		return employee;
	}
	public void setEmployee(Employee employee) {
		this.employee = employee;
	}

	public Timestamp getCreatetime() {
		return createtime;
	}
	public void setCreatetime(Timestamp createtime) {
		this.createtime = createtime;
	}
	
	public double getContentRate() {
		return contentRate;
	}
	public void setContentRate(double contentRate) {
		this.contentRate = contentRate;
	}
	public double getDifficultyRate() {
		return difficultyRate;
	}
	public void setDifficultyRate(double difficultyRate) {
		this.difficultyRate = difficultyRate;
	}
	public double getLogicRate() {
		return logicRate;
	}
	public void setLogicRate(double logicRate) {
		this.logicRate = logicRate;
	}
	
	//个人综合评分
	public double  getOverallRate() {
		double score=(contentRate+difficultyRate+logicRate)/3;
		score= Double.parseDouble((String.format("%.1f", score)));//四舍五入保留1位小数
		//return (long)score == score ? ""+(long)score: ""+score;//去掉结尾多余的.和0
		return score;
	}
	
	@Override
	public CourseTaskComment clone() throws CloneNotSupportedException {
		CourseTaskComment courseTaskMark=(CourseTaskComment)super.clone();
		return courseTaskMark;
	}
	
}
