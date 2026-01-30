package com.supcon.trainWeb.Entity;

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

@Entity 
@Table  
public class ResourceItemCollectLog {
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
	
	@ManyToOne(fetch=FetchType.LAZY)//删除时撤销所有的外键关联
    @JoinColumn(name="employee_ID",nullable=true)
	private Employee employee;
	
	
	
	@ManyToOne(fetch=FetchType.LAZY)//删除时撤销所有的外键关联
    @JoinColumn(name="ResourceItem_ID",nullable=true)
	private ResourceItem resourceItem;
	
	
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
	 
		ResourceItemCollectLog other = (ResourceItemCollectLog) obj;
		 return	 (id.equals(other.getId()));
		 
	}
	public Employee getEmployee() {
		return employee;
	}
	public void setEmployee(Employee employee) {
		this.employee = employee;
	}
	public ResourceItem getResourceItem() {
		return resourceItem;
	}
	public void setResourceItem(ResourceItem resourceItem) {
		this.resourceItem = resourceItem;
	}
	
	
}
