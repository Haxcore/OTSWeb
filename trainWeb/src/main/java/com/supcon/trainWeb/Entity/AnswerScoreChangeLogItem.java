package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.annotations.GenericGenerator;

import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.Organize;
import com.supcon.organizeEntity.Quarters;

@Entity 
@Table
public class AnswerScoreChangeLogItem {
	
	public AnswerScoreChangeLogItem()
	{
		setCreateDate(new Timestamp(System.currentTimeMillis()));
	}
	

	@Column
	private String answerItemid;
	
	
	@Id
	@Column(name="id")
	 
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;

	@Version
	private int version;

	public int getVersion() {
		return version;
	}

	public void setVersion(int version) {
		this.version = version;
	}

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
 
	@ManyToOne(fetch=FetchType.LAZY)//删除时撤销所有的外键关联
    @JoinColumn(name="employee",nullable=true)
	private Employee employee;
	@Column
	private Timestamp createDate;
	@Column
	private String remark;
	@Column
	private double score;
	
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
	 
		AnswerScoreChangeLogItem other = (AnswerScoreChangeLogItem) obj;
		 return	 (id.equals(other.getId()));
		 
	}

	public Timestamp getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Timestamp createDate) {
		this.createDate = createDate;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public double getScore() {
		return score;
	}

	public void setScore(double score) {
		this.score = score;
	}

	public Employee getEmployee() {
		return employee;
	}

	public void setEmployee(Employee employee) {
		this.employee = employee;
	}

	public String getAnswerItemid() {
		return answerItemid;
	}

	public void setAnswerItemid(String answerItemid) {
		this.answerItemid = answerItemid;
	}

}
