package com.supcon.organizeEntity;

import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

//访客类
@Entity 
@Table
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
public class Visitor extends Employee {
	public Visitor()
	{
	}

	//身份有效开始时间
	@Column(name="effectiveStartDate")
	private	Date effectiveStartDate;

	//身份有效结束时间
	@Column(name="effectiveEndDate")
	private	Date effectiveEndDate;

	@Override
	public Date getEffectiveStartDate() {
		return effectiveStartDate;
	}

	@Override
	public void setEffectiveStartDate(Date effectiveStartDate) {
		this.effectiveStartDate = effectiveStartDate;
	}

	@Override
	public Date getEffectiveEndDate() {
		return effectiveEndDate;
	}

	@Override
	public void setEffectiveEndDate(Date effectiveEndDate) {
		super.setEffectiveEndDate(effectiveEndDate);
		this.effectiveEndDate = effectiveEndDate;
	}

	//用户类型
	@Override
	public String getUserType() {
		return "visitor";
	}


}
