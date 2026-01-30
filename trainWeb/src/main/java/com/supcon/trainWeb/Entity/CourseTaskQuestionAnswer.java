package com.supcon.trainWeb.Entity;

import java.text.DateFormat;
import java.util.Date;
import java.util.UUID;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.organizeEntity.Employee;

@Entity
@Table
public class CourseTaskQuestionAnswer {

	public CourseTaskQuestionAnswer() {
		
		id=UUID.randomUUID().toString();
		
		time=System.currentTimeMillis();

	}
	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private	String id;
	
	@Lob
	@Column(name="contentEx")
	private String content;
	
	/**
	 * 回答人
	 */
	
	@ManyToOne	 ( fetch = FetchType.LAZY)
	@JoinColumn(name="employee_id")
	private Employee employee;
	
	/**
	 * 提问
	 */
	@ManyToOne	 ( fetch = FetchType.LAZY)
	@JoinColumn(name="courseTakQuestion_id")
	private CourseTaskQuestion courseTaskQuestion;
	
	/**
	 * 回答时间
	 */
	@Column(name="timeex")
	private long time;
	
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public Employee getEmployee() {
		return employee;
	}

	public void setEmployee(Employee employee) {
		this.employee = employee;
	}

	public CourseTaskQuestion getCourseTaskQuestion() {
		return courseTaskQuestion;
	}

	public void setCourseTaskQuestion(CourseTaskQuestion courseTaskQuestion) {
		this.courseTaskQuestion = courseTaskQuestion;
	}
	public long getTime() {
		return time;
	}

	public void setTime(long time) {
		this.time = time;
	}

	public void getJsonData(JSONObject temp) {
		
		temp.put("id",  getId());
		temp.put("content",  getContent());
		temp.put("name",  getEmployee() == null ?"": getEmployee().getName());
		temp.put("answertime", new Date(this.getTime()).toLocaleString());
		temp.put("editable",  getEmployee() == null ?"": getEmployee().getId().equals(GlobalInfo.getUserInfo()) ? true :false);//判断当前回答是否可编辑
	}
	
	
}
