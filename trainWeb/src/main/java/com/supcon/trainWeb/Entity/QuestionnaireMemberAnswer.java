package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.annotations.GenericGenerator;

import com.supcon.organizeEntity.Employee;

@Entity 
@Table

public class QuestionnaireMemberAnswer {
	
	@Id
	@Column(name="id")
	 
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;

	@Version
	private int version; 

	public String getId() {
		return id; 
	}
	 
	public void setId(String id) {
		this.id = id;
	}
	
	public int getVersion() {
		return version;
	}
	
	@Override
	public int hashCode() {//注意，这里重写与否决定于结果
	   
		return id.hashCode();
	}
 
 
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
	 
		QuestionnaireMemberAnswer other = (QuestionnaireMemberAnswer) obj;
		 return	 (id.equals(other.getId()));
		 
	}
	
	@ManyToOne( fetch = FetchType.LAZY)
    @JoinColumn(name="Questionnaires")
	private TrainBasic owner;
	
	
	@Column
	private Timestamp answerTime;
	public Timestamp getAnswerTime() {
		return answerTime;
	}


	public void setAnswerTime(Timestamp answerTime) {
		this.answerTime = answerTime;
	}
	public QuestionnaireMemberAnswer()
	{
		setAnswerList(new ArrayList<Answer>());
	}
	
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="QuestionnaireMemberAnswer")
	@OrderColumn(name="QuestionnaireMemberAnswerIndex")  
	private List<Answer> answerList;

	
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="employee",nullable=true)
	private Employee employee;
	
	public List<Answer> getAnswerList() {
		return answerList;
	}


	public void setAnswerList(List<Answer> answerList) {
		this.answerList = answerList;
	}

	public Employee getEmployee() {
		return employee;
	}

	public void setEmployee(Employee employee) {
		this.employee = employee;
	}

	public TrainBasic getOwner() {
		return owner;
	}

	public void setOwner(TrainBasic owner) {
		this.owner = owner;
	}
	
	
}
