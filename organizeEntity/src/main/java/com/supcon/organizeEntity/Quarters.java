package com.supcon.organizeEntity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.GenericGenerator;
@Entity 
@Table
public class Quarters {
	public Quarters() {
		setId(UUID.randomUUID().toString());
		setEmployeeMap(new HashSet<Employee>());
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	@Id
	@Column(name = "id")
	@GeneratedValue(generator = "paymentableGenerator")
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private String id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "Owner" )
	private PositionItem oPosition;
	
	
	
	@OneToMany(fetch = FetchType.LAZY, targetEntity=Employee.class)
	@JoinColumn(name="quarters") 
	@Cascade(value=org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private Set<Employee> employeeMap;//
	
	@Version
	private int version;
	@Column
	private String name;
	
	@Column
	private String code;
	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	@Column(name="strDescex")
	@Lob
	
	private String strDesc;// 职位描述

	@Column(name="rzyqDescex")
	@Lob
	private String rzyqDesc;// 

	@Column(name="gzyqex")
	@Lob
	private String gzyq;// 
	
	// 删除标志位
	@Column
	private Boolean isDel;
	
	@Override
	public int hashCode() {// 注意，这里重写与否决定于结果

		return id.hashCode();
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;

		Quarters other = (Quarters) obj;
		return (id.equals(other.getId()));

	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getStrDesc() {
		return strDesc;
	}

	public void setStrDesc(String strDesc) {
		this.strDesc = strDesc;
	}

	public String getRzyqDesc() {
		return rzyqDesc;
	}

	public void setRzyqDesc(String rzyqDesc) {
		this.rzyqDesc = rzyqDesc;
	}

	public String getGzyq() {
		return gzyq;
	}

	public void setGzyq(String gzyq) {
		this.gzyq = gzyq;
	}

	public PositionItem getoPosition() {
		return oPosition;
	}

	public void setoPosition(PositionItem oPosition) {
		this.oPosition = oPosition;
	}
	
	public Set<Employee> getEmployeeMapAll() {		
		return employeeMap;
	}
	

	public Set<Employee> getEmployeeMapEx() {
		Set<Employee> rslMap =new HashSet<Employee>();
		for (Employee emp : employeeMap) {
			if (emp != null && !emp.getDeleted()) {
				rslMap.add(emp);
			}
		}
		return rslMap;
	}

	public int getVersion() {
		return version;
	}

	public void setVersion(int version) {
		this.version = version;
	}

	public Boolean getIsDel() {
		return isDel == null ? false : isDel;
	}

	public void setIsDel(Boolean isDel) {
		this.isDel = isDel;
	}

	public Set<Employee> getEmployeeMap() {
		return employeeMap;
	}

	public void setEmployeeMap(Set<Employee> employeeMap) {
		this.employeeMap = employeeMap;
	}
	
	

}
