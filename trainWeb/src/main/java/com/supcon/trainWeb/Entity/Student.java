package com.supcon.trainWeb.Entity;

import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToMany;
import javax.persistence.MapKey;
import javax.persistence.OneToMany;

import com.supcon.organizeEntity.Employee;

@Entity
public class Student extends Employee{
	String employeeID;

	 @OneToMany(fetch = FetchType.LAZY)  
	 @JoinColumn(name="WorkFlowInstanceID")
	 
	 public Set<Type> DealEmployeSet;

	 @OneToMany
	 //@MapKey(name="id")
	 @JoinColumn(name="MapInstanceID")
	 public Map<String, Type> pendingSet;
}
