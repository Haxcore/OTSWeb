package com.supcon.trainWeb.Entity.InductionEntity;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSONObject;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.Quarters;
import com.supcon.trainWeb.Entity.TrainBasic;

@Entity 
@Table
public class InductionCredit {
	
	public InductionCredit() {
		super();
		setAbandoned(false);
	}

	@Id
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	//通过人员
	@ManyToOne(fetch = FetchType.LAZY,cascade = CascadeType.PERSIST)
	@JoinColumn(name="eId")
	private Employee employee;
	
	//通过人员
	@ManyToOne(fetch = FetchType.LAZY,cascade = CascadeType.PERSIST)
	@JoinColumn(name="dId")
	private Department depart;
	
	//通过人员
	@ManyToOne(fetch = FetchType.LAZY,cascade = CascadeType.PERSIST)
	@JoinColumn(name="qId")
	private Quarters quarter;
	
	@Column
	private Timestamp overTime;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name="inductId")
	private InductionTraining own;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name="inductSystemId")
	private InductionSystemTraining owner;
	
	@Column
	private Boolean abandoned;

	@Column
	private Boolean expired;
	
	@ManyToOne
	@JoinColumn(name="trainid")
	private TrainBasic trainbasic; 
	
	private String trainName;
	
	@Column
	private Integer liveDate;
	
	public Boolean getExpired() {
		return expired;
	}
	public void setExpired(Boolean expired) {
		this.expired = expired;
	}

	public Integer getLiveDate() {
		return Optional.ofNullable(liveDate).map(x->x).orElse(0);
	}

	public void setLiveDate(Integer LiveDate) {
		this.liveDate = LiveDate;
	}

	public TrainBasic getTrainbasic() {
		return trainbasic;
	}

	public void setTrainbasic(TrainBasic trainbasic) {
		this.trainbasic = trainbasic;
	}

	public Department getDepart() { 
		return depart;
	}

	public void setDepart(Department depart) {
		this.depart = depart;
	}

	public Quarters getQuarter() {
		return quarter;
	}

	public void setQuarter(Quarters quarter) {
		this.quarter = quarter;
	}

	public Boolean getAbandoned() {
		return abandoned!=null?abandoned:false;
	}

	public void setAbandoned(Boolean abandoned) {
		this.abandoned = abandoned;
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

	private Float score;
	private Integer userTime;
	private String answerId;
	public void setEmployee(Employee employee) {
		this.employee = employee;
	}

	public Timestamp getOverTime() {
		return overTime;
	}

	public void setOverTime(Timestamp overTime) {
		this.overTime = overTime;
	}

	public InductionTraining getOwn() {
		return own;
	}

	public void setOwn(InductionTraining own) {
		this.own = own;
	}

	public InductionSystemTraining getOwner() {
		return owner;
	}

	public void setOwner(InductionSystemTraining owner) {
		this.owner = owner;
	}

	public boolean validate() {
		
		if(getLiveDate()==0) {
			return true;
		}
		LocalDate _overTime=LocalDateTime.ofInstant(Instant.ofEpochMilli(overTime.getTime()), ZoneId.systemDefault()).toLocalDate();
		Period period = Period.between(_overTime,LocalDate.now());
		return period.getDays()<getLiveDate();
	}
	public int periodDays() {
		
		LocalDate _overTime=LocalDateTime.ofInstant(Instant.ofEpochMilli(overTime.getTime()), ZoneId.systemDefault()).toLocalDate();
		Period period = Period.between(_overTime,LocalDate.now());
		return period.getDays();
	}

	public JSONObject getJSONData() {
		
		JSONObject e=new JSONObject();
		e.put("id", id);
		e.put("overTime",overTime.toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
		e.put("level",0);
		e.put("name",  Optional.ofNullable(owner).map(x->x.getName()).orElse(getTrainbasic().getName()));
		e.put("liveDate",getLiveDate());
		e.put("overDue", validate());
		e.put("abandon", getAbandoned());
		e.put("trainSystem",Optional.ofNullable(owner).map(x->x.getName()).orElse(getTrainbasic().getName()));
		return e;
	}
	public Float getScore() {
		return score;
	}
	public void setScore(Float score) {
		this.score = score;
	}
	 
	public String getAnswerId() {
		return answerId;
	}
	public void setAnswerId(String answerId) {
		this.answerId = answerId;
	}
	public Integer getUserTime() {
		return userTime;
	}
	public void setUserTime(Integer userTime) {
		this.userTime = userTime;
	}
	 
	public Float getCourseHour() {
		return CourseHour;
	}
	public void setCourseHour(Float courseHour) {
		CourseHour = courseHour;
	}

	public String getTrainName() {
		return trainName;
	}
	public void setTrainName(String trainName) {
		this.trainName = trainName;
	}

	private Float CourseHour;
 
}
