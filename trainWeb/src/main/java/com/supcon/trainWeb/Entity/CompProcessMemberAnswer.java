package com.supcon.trainWeb.Entity;

import com.supcon.organizeEntity.Employee;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Version;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * 学员竞赛学习记录类
 * */
@Entity
@Table
public class CompProcessMemberAnswer {
	public CompProcessMemberAnswer()
	{
		setId(UUID.randomUUID().toString());
		setAnswerSet(new HashSet<SGRTaskRecord>());
	}

	//学员
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name="employeeID")
	private Employee employee;

	//竞赛学习记录集合
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="CompProcessMemberAnswer_id")
	private Set<SGRTaskRecord> answerSet;

	//竞赛流程
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name="CompProcess_id")
	private CompProcess compProcess;


	@Version
	private int version;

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
	 
	public Set<SGRTaskRecord> getAnswerSet() {
		return answerSet;
	}
	public void setAnswerSet(Set<SGRTaskRecord> answerSet) {
		this.answerSet = answerSet;
	}
	public CompProcess getCompProcess() {
		return compProcess;
	}
	public void setCompProcess(CompProcess compProcess) {
		this.compProcess = compProcess;
	}
	public int getVersion() {
		return version;
	}
	public void setVersion(int version) {
		this.version = version;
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
		CompProcessMemberAnswer other = (CompProcessMemberAnswer) obj;
		return	 (id.equals(other.getId())); 
	}

	public Employee getEmployee() {
		return employee;
	}
	public void setEmployee(Employee employee) {
		this.employee = employee;
	}


	public CreditPointTaskAnswer getAnswer(String taskId) {		
		return null;
	}


}
