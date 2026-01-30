package com.supcon.organizeEntity;

import java.util.UUID;

import javax.persistence.CascadeType;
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

 
@Entity 
@Table
public class EmployeeResultItem {
	public EmployeeResultItem() {
		 
	}

	public EmployeeResultItem(Employee oE, String strR) {
		 
		setoEmployee(oE);
		setResult(strR);
	}

	@ManyToOne( fetch=FetchType.LAZY,optional=true)
    @JoinColumn(name="oEmployee",nullable=true)
	private Employee oEmployee;
	
	@Column
	private String result;
	@Version
	public int version;
	
	@Id
	@Column(name="id")
	 
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;

	@Override
	public boolean equals(Object obj) {
		if (obj == null) {
			return false;
		}

		EmployeeResultItem other = (EmployeeResultItem) obj;
		return (getId().equals(other.getId()));
	}

	@Override
	public int hashCode() {// 注意，这里重写与否决定于结果

		return getId().hashCode();
	}

	public Employee getoEmployee() {
		return oEmployee;
	}

	public void setoEmployee(Employee oEmployee) {
		this.oEmployee = oEmployee;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getResult() {
		return result;
	}

	public void setResult(String result) {
		this.result = result;
	}
}
