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
import com.supcon.organizeEntity.Employee;

@Entity
@Table
public class CourseTaskMark implements Cloneable{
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
	
	
	@Column
	private Timestamp createtime;
	 
	
	
	public CourseTaskMark()
	{
		 
		setId(UUID.randomUUID().toString());
	 
		setCreatetime(new Timestamp(System.currentTimeMillis()));
	}

	public void getJsonData(JSONObject temp)
	{
		temp.put("id",  getId());
		temp.put("title",  getTitle());
		temp.put("content",  getContent());
		temp.put("creater",  getEmployee() == null ?"": getEmployee().getName());
		temp.put("createrId",  getEmployee() == null ?"": getEmployee().getId());
		temp.put("createtime", getCreatetime() == null?"":  getCreatetime().toString());
		
	}
	
	@Version
	private int version; 
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false; 
		CourseTaskMark other = (CourseTaskMark) obj;
		 return	 (id.equals(other.getId())); 
	}


	public int getVersion() {
		return version;
	}
	public void setVersion(int version) {
		this.version = version;
	}

	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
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

	@ManyToOne(fetch = FetchType.LAZY )
    @JoinColumn(name="employee")
	private Employee employee;
	
	@ManyToOne(fetch = FetchType.LAZY )
    @JoinColumn(name="ownercourse")
	private  Course  course;
	
	@ManyToOne(fetch = FetchType.LAZY )
    @JoinColumn(name="courseTaskBase")
	private  CourseTaskBase  courseTaskBase;
	
	
	@Column(name="titleEx")
	@Lob
	private String title;
	
	
	@Column(name="contentEx")
	@Lob
	private String content;

	public Timestamp getCreatetime() {
		return createtime;
	}
	public void setCreatetime(Timestamp createtime) {
		this.createtime = createtime;
	}
	@Override
	public CourseTaskMark clone() throws CloneNotSupportedException {
		CourseTaskMark courseTaskMark=(CourseTaskMark)super.clone();
		return courseTaskMark;
	}
	
}
