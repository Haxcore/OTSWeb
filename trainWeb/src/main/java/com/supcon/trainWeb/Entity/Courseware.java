package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.Courseware_enum;

@Entity
public class Courseware {
	@Id
	private String id;
	private String name;
	private Courseware_enum type;
	
	@ManyToOne(fetch = FetchType.LAZY )
    @JoinColumn(name="typeid")
	private CommTree courseWareType;
	
	private String urlServerPath;
	
	@ManyToOne(fetch = FetchType.LAZY )
    @JoinColumn(name="uploaderID")
	
	private Employee employee;
	
 

	@Column(name="createTime"  )
	private Timestamp createTime;
	
	public CommTree getCourseWareType() {
		return courseWareType;
	}
	public void setCourseWareType(CommTree courseWareType) {
		this.courseWareType = courseWareType;
	}
 

	public String getUrlServerPath() {
		return urlServerPath;
	}
	public void setUrlServerPath(String urlServerPath) {
		this.urlServerPath = urlServerPath;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public Courseware_enum getType() {
		return type;
	}
	public void setType(Courseware_enum type) {
		this.type = type;
	}
	public Employee getEmployee() {
		return employee;
	}
	public void setEmployee(Employee employee) {
		this.employee = employee;
	}
	public Timestamp getCreateTime() {
		return createTime;
	}
	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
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
		 Courseware other = (Courseware) obj;
		 return	 (id.equals(other.getId())); 
	}
	 
	
}
