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

//讲师课程评价
@Entity
@Table
public class CourseLectureComment implements Cloneable{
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
	
	public CourseLectureComment()
	{
		 
		setId(UUID.randomUUID().toString());
	 
		setCreatetime(new Timestamp(System.currentTimeMillis()));
	}

	public void getJsonData(JSONObject temp)
	{
		temp.put("id",  getId());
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
		CourseLectureComment other = (CourseLectureComment) obj;
		 return	 (id.equals(other.getId())); 
	}
    
	//评价用户
	@ManyToOne(fetch = FetchType.LAZY )
    @JoinColumn(name="employee")
	private Employee employee;
	
	//所属课程
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="ownercourse")
	private  CourseTaskBase  courseTaskBase;
	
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

 

	public CourseTaskBase getCourseTaskBase() {
		return courseTaskBase;
	}
	public void setCourseTaskBase(CourseTaskBase courseTaskBase) {
		this.courseTaskBase = courseTaskBase;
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
	
	@Override
	public CourseLectureComment clone() throws CloneNotSupportedException {
		CourseLectureComment courseTaskMark=(CourseLectureComment)super.clone();
		return courseTaskMark;
	}
	
}
