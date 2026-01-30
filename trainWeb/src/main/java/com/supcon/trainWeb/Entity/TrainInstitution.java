package com.supcon.trainWeb.Entity;

import java.util.List;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
@Entity
public class TrainInstitution {
	@Id
	private String id;
	private String name;
	private String remarks;
	@OneToMany
	@JoinColumn(name="institution_id")
	@OrderColumn(name = "teacherListIndex")
	List<Lecturer> teacherList;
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
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	public List<Lecturer> getTeacherList() {
		return teacherList;
	}
	public void setTeacherList(List<Lecturer> teacherList) {
		this.teacherList = teacherList;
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
		TrainInstitution other = (TrainInstitution) obj;
		 return	 (id.equals(other.getId())); 
	}
}
