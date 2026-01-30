package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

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
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.Difficult;
 

@Entity
@Table
public class CourseTaskQuestion {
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
	public CourseTaskQuestion()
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
		temp.put("skipCount",  skipNumber);
		temp.put("answerCount",  courseTaskQuestionAnswer.size());
		//提问回答集合
		JSONArray ary = new JSONArray();
		/*获取最新回答的在集合中的索引值*/
		int lastestIndex=0;
		List<Date> answersList=new ArrayList<Date>();
		
		//排序
		Comparator<CourseTaskQuestionAnswer> qComparator=null;
		Function<CourseTaskQuestionAnswer, Long> function=CourseTaskQuestionAnswer::getTime;
		qComparator=Comparator.comparing(function);
		List<CourseTaskQuestionAnswer>	courseTaskQuestionAnswerCopy= courseTaskQuestionAnswer.stream().collect(Collectors.toList());
		courseTaskQuestionAnswerCopy.sort(qComparator.reversed());

		for (CourseTaskQuestionAnswer answer : courseTaskQuestionAnswerCopy) {
			JSONObject temp1 = new JSONObject(); 
			answer.getJsonData(temp1);	
			try {
				answersList.add( temp1 == null ? null : temp1.get("answertime") == null ? null : DateFormat.getDateTimeInstance().parse(temp1.get("answertime").toString()));
			} catch (ParseException e) {
				e.printStackTrace();
				answersList.add( null);
			}
			ary.add(temp1);
		}
		temp.put("answers", ary);
		if(answersList != null && answersList.size() >0 ){
			for( int i=0;i<answersList.size();i++){
				Date date=answersList.get(i);
				if(date == null){
					continue;
				}
				if(date.compareTo(answersList.get(lastestIndex)) > 0){
					lastestIndex =i;
				}
			}
		}
		temp.put("answersLastestIndex", lastestIndex);
	}
	
	@Version
	private int version; 
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false; 
		CourseTaskQuestion other = (CourseTaskQuestion) obj;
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
    @JoinColumn(name="course")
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
	
	/**
	 * 浏览数量
	 */
	@Column
	private int skipNumber;

	public int getSkipNumber() {
		return skipNumber;
	}

	public void setSkipNumber(int skipNumber) {
		this.skipNumber = skipNumber;
	}
	@OneToMany(cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="courseTakQuestion_id")
	@OrderColumn(name = "courseTaskQuestionAnswerIndex")
	private List<CourseTaskQuestionAnswer>  courseTaskQuestionAnswer;

	public Timestamp getCreatetime() {
		return createtime;
	}
	public void setCreatetime(Timestamp createtime) {
		this.createtime = createtime;
	}
	public List<CourseTaskQuestionAnswer> getCourseTaskQuestionAnswer() {
		return courseTaskQuestionAnswer;
	}
	public void setCourseTaskQuestionAnswer(List<CourseTaskQuestionAnswer> courseTaskQuestionAnswer) {
		this.courseTaskQuestionAnswer = courseTaskQuestionAnswer;
	}
	
}
