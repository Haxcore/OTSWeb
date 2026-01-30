package com.supcon.trainWeb.Entity;

import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.Session;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Employee ;
import com.supcon.organizeEntity.Department  ;
import com.supcon.organizeEntity.Quarters;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
@Entity 
@Table
public class TrainSystemItem {
	public TrainSystemItem()
	{
		this.departmentSet = new HashSet<Department>();
		this.employeSet = new HashSet<Employee>();
		this.quartersSet = new HashSet<Quarters>();
	}
	@Id
	@Column(name="id")
	 
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;

	@ManyToOne
	private Employee creater;
	
	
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
	
	 
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getRemark() {
		return remark;
	}
	public void setRemark(String remark) {
		this.remark = remark;
	}
	public TrainSystemNode getOwner() {
		return owner;
	}
	public void setOwner(TrainSystemNode owner) {
		this.owner = owner;
	}
	@Column
	private String remark;
	@Column
	private String name;
	
	@ManyToOne(fetch=FetchType.LAZY )
    @JoinColumn(name="TrainSystemNode_id" )
	private TrainSystemNode owner;
	
	@OneToOne(fetch=FetchType.LAZY )
    @JoinColumn(name="TrainSystemExecuteStart_id" )
	private TrainSystemExecuteStart oStart;
	
	@Column
	private Boolean openState;
	
	public Boolean getOpenState() {
		
		return Optional.ofNullable(openState).map(u -> u).orElse(false);
	}
	public void setOpenState(Boolean openState) {
		this.openState = openState;
	}
	public void createWF(BaseDaoNoGenericsImp dao)
	{
		//初始化默认为三级培训
		//开始
		TrainSystemExecuteStart start=new TrainSystemExecuteStart(787,18,40,40);
		start.setOwner(this);
		start.setRemark("");
		start.setTitle("auto_1615");
		dao.save(start);
		this.setoStart(start);
		//一级培训
		TrainSystemExecuteNode oInitNode = new TrainSystemExecuteNode(787,101,60,80);
		oInitNode.setTitle("auto_1987");
		dao.save(oInitNode);
		
		//二级培训
		TrainSystemExecuteNode oInitNode2 = new TrainSystemExecuteNode(787,180,60,80);
		oInitNode2.setTitle("auto_1987");
		dao.save(oInitNode2);
		
		//三级培训
		TrainSystemExecuteNode oInitNode3 = new TrainSystemExecuteNode(787,257,60,80);
		oInitNode3.setTitle("auto_1987");
		dao.save(oInitNode3);
		
		TrainSystemExecuteLine oLine = new TrainSystemExecuteLine();
		oLine.setStartrefshape(start);
		oLine.setEndrefshape(oInitNode);
		start.getRefOutShapeSet().add(oLine);
		oInitNode.getRefInShapeSet().add(oLine);
		dao.save(oLine);
		
		TrainSystemExecuteLine oLine12 = new TrainSystemExecuteLine();
		oLine12.setStartrefshape(oInitNode);
		oLine12.setEndrefshape(oInitNode2);
		oInitNode.getRefOutShapeSet().add(oLine12);
		oInitNode2.getRefInShapeSet().add(oLine12);
		dao.save(oLine12);
		
		TrainSystemExecuteLine oLine23 = new TrainSystemExecuteLine();
		oLine23.setStartrefshape(oInitNode2);
		oLine23.setEndrefshape(oInitNode3);
		oInitNode2.getRefOutShapeSet().add(oLine23);
		oInitNode3.getRefInShapeSet().add(oLine23);
		dao.save(oLine23);
 
		
		TrainSystemExecuteEnd oEndNode = new TrainSystemExecuteEnd(787,345,60,80);
		oEndNode.setTitle("auto_1203");
		dao.save(oEndNode);
		
		TrainSystemExecuteLine oLineEnd = new TrainSystemExecuteLine();
		oLineEnd.setStartrefshape(oInitNode3);
		oLineEnd.setEndrefshape(oEndNode); 
		oInitNode3.getRefOutShapeSet().add(oLineEnd);
		oEndNode.getRefInShapeSet().add(oLineEnd);
		dao.save(oLineEnd);

	}
	public TrainSystemExecuteStart getoStart() {
		return oStart;
	}
	public void setoStart(TrainSystemExecuteStart oStart) {
		this.oStart = oStart;
	}
	
	public Set<Employee > getEmployeSet() {
		return employeSet;
	}
	public void setEmployeSet(Set<Employee > employeSet) {
		this.employeSet = employeSet;
	}
	public Set<Department > getDepartmentSet() {
		return departmentSet;
	}
	public void setDepartmentSet(Set<Department > departmentSet) {
		this.departmentSet = departmentSet;
	}
	public Set<Quarters > getQuartersSet() {
		return quartersSet;
	}
	public void setQuartersSet(Set<Quarters > quartersSet) {
		this.quartersSet = quartersSet;
	}
	@ManyToMany(fetch = FetchType.LAZY)
	@Cascade(value=org.hibernate.annotations.CascadeType.ALL)
	@JoinColumn(name="TrainSystemItemOwnerID")
	private Set<Employee >  employeSet;
	
	@ManyToMany(fetch = FetchType.LAZY)
	@Cascade(value=org.hibernate.annotations.CascadeType.ALL)
	@JoinColumn(name="TrainSystemItemOwnerID")
	private Set<Department >  departmentSet;
	
	@ManyToMany(fetch = FetchType.LAZY)
	@Cascade(value=org.hibernate.annotations.CascadeType.ALL)
	@JoinColumn(name="TrainSystemItemOwnerID")
	private Set<Quarters >  quartersSet;

	public Set<Employee> getMembers(Session session, BaseDaoNoGenericsImp commonDao) {
		Set<Employee> emps=new HashSet<Employee>();
		String quartersIds="";
		for (Quarters qId:quartersSet)
		{
			if(quartersIds.isEmpty()) {
				quartersIds+="\'" + qId.getId() + "\'";
			}else {
				quartersIds+=",\'" + qId.getId() + "\'";
			}	
		}
		if(!quartersIds.isEmpty()) {
			List<Employee> qEmps=commonDao.findByHQL("from Employee where quarters.id in (" + quartersIds + ")", Employee.class);
			emps.addAll(qEmps);
		}
		for (Department depart : this.getDepartmentSet()) {
			emps.addAll(depart.getAllChildEmployeeList(true));
		}
		
		emps.addAll(this.getEmployeSet());
		return emps;
	}
	public boolean contains(Employee oEmployee) {
		
		if(oEmployee == null) {
			return false;
		}
		
		List<Department> departs=new ArrayList<Department>();
		for (Department department : departmentSet) {
			department.getAllChildrenList(departs);
		}
		boolean contain=this.getEmployeSet().contains(oEmployee)
				|| departs.contains(oEmployee.getDepartment())
				|| this.getQuartersSet().contains(oEmployee.getQuarters());
		return contain;
	}
	@OneToMany
	@JoinColumn(name="TrainSystemItem_id")
	public Set<TrainSystemExecuteStart> historyStartNode;

	public Set<TrainSystemExecuteStart> getHistoryStartNode() {
		return historyStartNode;
	}
	public void setHistoryStartNode(Set<TrainSystemExecuteStart> historyStartNode) {
		this.historyStartNode = historyStartNode;
	}
	public Employee getCreater() {
		return creater;
	}
	public void setCreater(Employee creater) {
		this.creater = creater;
	}
	
	
}
