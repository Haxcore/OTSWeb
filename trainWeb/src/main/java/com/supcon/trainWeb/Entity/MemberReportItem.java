package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Index;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OrderColumn;
import javax.persistence.Table;

import org.hibernate.Session;
import org.hibernate.annotations.GenericGenerator;

import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Employee;

@Entity
@Table(indexes = { @Index(name = "joinTime_Index", columnList = "joinTime"), @Index(columnList = "EMPLOYEE_ID"),
		@Index(columnList = "COURSE_ID") })
public class MemberReportItem {

	public MemberReportItem() {
	}

	@Id
	@Column(name = "id")
	@GeneratedValue(generator = "uuid")
	@GenericGenerator(name = "uuid", strategy = "uuid")
	private String id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "employee_id")
	@OrderColumn(name = "EmployeeIndex")
	private Employee employee;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "course_id")
	@OrderColumn(name = "CourseIndex")
	private Course course;
	
	@Column
	private Float totalTime;

	@Column
	private Double point;

	@Column
	private Long useTime;

	@Column(name = "answertime")
	private Timestamp answertime;

	@Column(name = "jointime")
	private Timestamp joinTime;

	@Column
	private Long offTime;

	public Timestamp getAnswertime() {
		return answertime;
	}

	public void setAnswertime(Timestamp answertime) {
		this.answertime = answertime;
	}

	public Long getOffTime() {
		return offTime;
	}

	public void setOffTime(Long offTime) {
		this.offTime = offTime;
	}

	public Course getCourse() {
		return course;
	}

	public void setCourse(Course course) {
		this.course = course;
	}

	public Float getTotalTime() {
		return totalTime;
	}

	public void setTotalTime(Float totalTime) {
		this.totalTime = totalTime;
	}

	public Timestamp getTimestamp() {
		return answertime;
	}

	public void setTimestamp(Timestamp answertime) {
		this.answertime = answertime;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Employee getEmployee() {
		return employee;
	}

	public void setEmployee(Employee employee) {
		this.employee = employee;
	}

	public Double getPoint() {
		return point;
	}

	public void setPoint(Double point) {
		this.point = point;
	}

	public Long getUseTime() {
		return useTime;
	}

	public void setUseTime(Long useTime) {
		this.useTime = useTime;
	}

	public Timestamp getJoinTime() {
		return joinTime;
	}

	public void setJoinTime(Timestamp joinTime) {
		this.joinTime = joinTime;
	}

	public void update(Session session, BaseDaoNoGenericsImp dao) {

		Double p = 0d;
		Long uTime = 0l;
		Long offTime=0l;
		Timestamp timestamp = null;
		//取最新值
		CourseMemberAnswer cm = course.getAnswerNoLimit(this.getEmployee());
		if (cm != null) {
			uTime = cm.subUseTime();
			timestamp = cm.getLastupdateTime();
			offTime=cm.offTimeCalcu();
			if (cm.isCompleteCredit()) {
				p = this.course.getScore();
			}
		}
		this.totalTime = course.getTotalHourTime();
		this.setOffTime(offTime);
		this.answertime = timestamp;
		this.point = p;
		this.useTime = uTime;
		if (course.getOwnerTrainClass() != null) {
			this.joinTime = course.getOwnerTrainClass().getMemberInTime(this.getEmployee());
		} else {
			this.joinTime = course.getMemberInTime(this.getEmployee());
		}

	}

}
