package com.supcon.trainWeb.Entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.GenericGenerator;

@Entity 
@Table
public class ShowRefItem {

	@Column
	private String showRefValue;
	
	@Column
	private String showRefCode;

	public String getShowRefValue() {
		return showRefValue;
	}

	public void setShowRefValue(String showRefValue) {
		this.showRefValue = showRefValue;
	}

	public String getShowRefCode() {
		return showRefCode;
	}

	public void setShowRefCode(String showRefCode) {
		this.showRefCode = showRefCode;
	}
	
	
	@Override
	public int hashCode() {//注意，这里重写与否决定于结果
	   
		return getId().hashCode();
	}
 
	@Id
	@Column(name="id")
	 
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
	 
		ShowRefItem other = (ShowRefItem) obj;
		 return	 (getId().equals(other.getId()));
		 
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}
	
	
	
}
