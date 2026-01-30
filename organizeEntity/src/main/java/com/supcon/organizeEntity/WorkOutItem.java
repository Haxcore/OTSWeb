package com.supcon.organizeEntity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.GenericGenerator;

@Entity 
@Table
public class WorkOutItem {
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
	public boolean isPrimary() {
		return isPrimary;
	}
	public void setPrimary(boolean isPrimary) {
		this.isPrimary = isPrimary;
	}
	public Quarters getoQuarters() {
		return oQuarters;
	}
	public void setoQuarters(Quarters oQuarters) {
		this.oQuarters = oQuarters;
	}
 
	public int getNumber() {
		return number;
	}
	public void setNumber(int number) {
		this.number = number;
	}
	public Department getParent() {
		return parent;
	}
	public void setParent(Department parent) {
		this.parent = parent;
	}
 
	@ManyToOne(fetch=FetchType.LAZY )//删除时撤销所有的外键关联
    @JoinColumn(name="oQuarters",nullable=true)
	private   Quarters oQuarters;
	  @Column
	private   int number ;
	  @Column
	private   boolean isPrimary ;//是否为负责人职位
	  
	  
		@ManyToOne(fetch = FetchType.LAZY)
		@Cascade(value=org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	    @JoinColumn(name="parent",nullable=true)
		private Department parent;
		
		
		
       
}
