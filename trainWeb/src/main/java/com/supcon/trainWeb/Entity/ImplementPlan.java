package com.supcon.trainWeb.Entity;


import java.util.HashSet;
import java.util.Set;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Version;
import org.hibernate.annotations.GenericGenerator;
import com.supcon.TableObj.TableBasic;
import com.supcon.commonResource.LangHelper;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.Plan_Enum;

@Entity 
@Table
public class ImplementPlan extends TrainPlan  {
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ApplyImplementPlanTable", nullable = true)
	private TableBasic applyImplementPlanTable;//培训实施计划申请单表
		
	@ManyToOne(fetch=FetchType.LAZY ) 
    @JoinColumn(name="projectPlanid",nullable=true)
	private TrainPlan projectPlan;//计划
	
	@ManyToOne(fetch=FetchType.LAZY ) 
    @JoinColumn(name="itemPlanid",nullable=true)
	private TrainPlan plan;//计划项目
	

	@ManyToMany( fetch = FetchType.LAZY)
    @JoinTable(name="ImplementPlan_Implementer" )
	private Set<Employee> implementersSet;//实施人
	
	@ManyToMany( fetch = FetchType.LAZY)
    @JoinTable(name="ImplementPlan_Trainee" )
	private Set<Employee> traineesSet;//受训人
	
	@ManyToMany( fetch = FetchType.LAZY)
    @JoinTable(name="ImplementPlan_Dep" )
	private Set<Department> traineesDepSet;//受训部门
	
	
	
	
	//调度表达式
	@Column
	private String scheduleExpression;
		  
	public TableBasic getApplyImplementPlanTable() {
		return applyImplementPlanTable;
	}
	public void setApplyImplementPlanTable(TableBasic table) {
		this.applyImplementPlanTable = table;
	}
	public TrainPlan getProjectPlan() {
		return projectPlan;
	}
	public void setProjectPlan(TrainPlan projectPlan) {
		this.projectPlan = projectPlan;
	}
	public TrainPlan getPlan() {
		return plan;
	}
	public void setPlan(TrainPlan plan) {
		this.plan = plan;
	}
	public Set<Employee> getImplementersSet() {
		return implementersSet;
	}
	public void setImplementersSet(Set<Employee> implementersSet) {
		this.implementersSet = implementersSet;
	}
	public Set<Employee> getTraineesSet() {
		return traineesSet;
	}
	public void setTraineesSet(Set<Employee> traineesSet) {
		this.traineesSet = traineesSet;
	}
	public String getScheduleExpression() {
		return scheduleExpression;
	}
	public void setScheduleExpression(String scheduleExpression) {
		this.scheduleExpression = scheduleExpression;
	}
		
	public Set<Department> getTraineesDepSet() {
		return traineesDepSet;
	}
	public void setTraineesDepSet(Set<Department> traineesDepSet) {
		this.traineesDepSet = traineesDepSet;
	}
	//培训计划类型
	@Override
	public String getPlanType(){
		return Plan_Enum.ImpPlan.toString();
	}
	@Override
	public String getPlanTypeText(){
		return  LangHelper.getMessage("z_0180") ;
	}
	
	public ImplementPlan() {
		setImplementersSet(new HashSet<Employee>());
		setTraineesSet(new HashSet<Employee>());
		setTraineesDepSet(new HashSet<Department>());
	}
	
}
