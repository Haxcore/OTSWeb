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
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 学员积分记录类
 * */
@Entity
@Table
public class CreditTaskMemberAnswer {
	public CreditTaskMemberAnswer()
	{
		setId(UUID.randomUUID().toString());
		setCreditPointTaskAnswerSet(new HashSet<CreditPointTaskAnswer>());
	}

	//学员
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name="employeeID")
	private Employee employee;

	//积分学习记录集合
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="CreditTaskMemberAnswer_id")
	private Set<CreditPointTaskAnswer> creditPointTaskAnswerSet;

	//积分
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name="creadit_id")
	private CreditPoint creditPoint;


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

	public Set<CreditPointTaskAnswer> getCreditPointTaskAnswerSet() {
		return creditPointTaskAnswerSet;
	}
	public void setCreditPointTaskAnswerSet(Set<CreditPointTaskAnswer> creditPointTaskAnswerSet) {
		this.creditPointTaskAnswerSet = creditPointTaskAnswerSet;
	}
	public CreditPoint getCreditPoint() {
		return creditPoint;
	}
	public void setCreditPoint(CreditPoint creditPoint) {
		this.creditPoint = creditPoint;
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
		CreditTaskMemberAnswer other = (CreditTaskMemberAnswer) obj;
		return	 (id.equals(other.getId())); 
	}

	public Employee getEmployee() {
		return employee;
	}
	public void setEmployee(Employee employee) {
		this.employee = employee;
	}


	//根据规则id找到学员的积分学习记录
	public CreditPointTaskAnswer getAnswer(String taskId) {		
		//答案按时间降序排序
		Comparator<CreditPointTaskAnswer> qComparator=null;
		Function<CreditPointTaskAnswer, Timestamp> function=CreditPointTaskAnswer::getOverTime;
		qComparator=Comparator.comparing(function);
		List<CreditPointTaskAnswer>	csAnswerBase = 	this.getCreditPointTaskAnswerSet() != null ? this.getCreditPointTaskAnswerSet().stream().collect(Collectors.toList()) :
			new ArrayList<CreditPointTaskAnswer>();
		csAnswerBase.sort(qComparator.reversed());
		for (CreditPointTaskAnswer cs : csAnswerBase) {
			if(cs.getCreditPointTask().getId().equals(taskId)) {
				return cs;
			}
		}
		return null;
	}


	//获取总用时
	public int getUseTime() {

		int useTime = 0;
		Set<CreditPointTaskAnswer> csAnswerBase=this.getCreditPointTaskAnswerSet();
		for (CreditPointTaskAnswer cs : csAnswerBase) {
			useTime += cs.getUseTime();
		}
		return useTime;

	}

}
