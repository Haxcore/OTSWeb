package com.supcon.organizeEntity;

import java.util.HashMap;
import java.util.Map;

import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.MapKeyColumn;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.GenericGenerator;
import com.supcon.organizeEntity.Employee;


/*
 * 人员与待审批单据管理的类
 */
@Entity
@Table
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
public class EmployeePendingSet {

	public EmployeePendingSet(){
		setPendingSet(new  HashMap<String, PendingTableItem> ());
	}

	@Id
	@Column(name="id")
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name="employee_id", nullable = true)
	private Employee employee;//人员
	
	@OneToMany(targetEntity=PendingTableItem.class)
	@JoinColumn(name="EmployeeIDEx") 
	@Cascade(value=org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private Map<String, PendingTableItem> pendingSet;//待审批的单据



	public Employee getEmployee() {
		return employee;
	}

	public void setEmployee(Employee employee) {
		this.employee = employee;
	}

	public Map<String, PendingTableItem> getPendingSet() {
		return pendingSet;
	}

	public void setPendingSet(Map<String, PendingTableItem> pendingSet) {
		this.pendingSet = pendingSet;
	}

	public String getId() {
		return id; 
	}

	public void setId(String id) {
		this.id = id;
	}

}
