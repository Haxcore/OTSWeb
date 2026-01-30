package com.supcon.trainWeb.Entity;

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

/*
 * 记录学员对应环节的培训记录
 * */
@Entity 
@Table
public class SGRoundRecord {
	
	public SGRoundRecord() {
 
	}

	@Id
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	
	//通过人员
	@ManyToOne(fetch = FetchType.LAZY,cascade = CascadeType.PERSIST)
	@JoinColumn(name="eId")
	private Employee employee;
	
    //完成时间
	@Column
	private Timestamp overTime;
	
	//对应的培训环节
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name="sgr_id")
	private StudyGroupsRound round;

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

	public Timestamp getOverTime() {
		return overTime;
	}

	public void setOverTime(Timestamp overTime) {
		this.overTime = overTime;
	}

	public StudyGroupsRound getRound() {
		return round;
	}

	public void setRound(StudyGroupsRound round) {
		this.round = round;
	}
	
	
}
