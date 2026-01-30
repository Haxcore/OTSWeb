package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.Lob;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.GenericGenerator;

import com.supcon.TableObj.TableBasic;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.Plan_Enum;

@Entity 
@Table
@Inheritance(strategy = InheritanceType.JOINED)
public class TrainPlan {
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
	
	public String getCode() {
		return code;
	}
	public void setCode(String code) {
		this.code = code;
	}

	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}

	public String getTraintype() {
		return traintype;
	}
	public void setTraintype(String traintype) {
		this.traintype = traintype;
	}
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ApplyTrainPlanTable", nullable = true)
 
	private TableBasic table;
		
	@Column
	private String trainFlock;//培训对象
	@Column(nullable = true)
	private Integer evaluation;//效果评估
	@Column
	private String organizer;//主办单位
	@Column
	private String lessonPre;//教案准备
	@Column(nullable = true, name="dhours")
	private Double hours;//时数
	@Column
	private String interOrExterTrain;//内外训
	
	public int getNumber() {
		return number;
	}
	public void setNumber(int number) {
		this.number = number;
	}

//	public Lecturer getLecturer() {
//		return lecturer;
//	}
//	public void setLecturer(Lecturer lecturer) {
//		this.lecturer = lecturer;
//	}

	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}

	public String getGoal() {
		return goal;
	}
	public void setGoal(String goal) {
		this.goal = goal;
	}

	public Timestamp getStart() {
		return start;
	}
	public void setStart(Timestamp start) {
		this.start = start;
	}

	public String getRemark() {
		return remark;
	}
	public void setRemark(String remark) {
		this.remark = remark;
	}

	public double getCost() {
		return cost;
	}
	public void setCost(double cost) {
		this.cost = cost;
	}

	public Timestamp getEnd() {
		return end;
	}
	public void setEnd(Timestamp end) {
		this.end = end;
	}

	@Column
	private String code;
	@Column
	private String name;
	@Column
	private String traintype;
	/*@ManyToOne(fetch=FetchType.LAZY ) 
    @JoinColumn(name="lecturerex",nullable=true)
	
	private Lecturer lecturer;*/
	@Column
	private int number;
	@Column
	private double cost;
	@Column
	private String address;
	@Column(name="startex")
	private Timestamp start;
	@Column(name="endex")
	private Timestamp end;
	@Column
	private String goal;
	@Column
	private String remark;
	
	//计划类型
	@Column
	private String projectType;
	
	//计划分类
	@ManyToOne(cascade=CascadeType.DETACH,fetch = FetchType.LAZY)
	@JoinColumn(name = "classification", nullable = true)
	private CommTree classification;
	
	//计划是否需要审核
	@Column
	private Boolean needReview;
	
	//部门类型
	@Column
	private String depType;
	
	//部门类型
	@ManyToOne(cascade=CascadeType.DETACH,fetch = FetchType.LAZY)
	@JoinColumn(name = "dep", nullable = true)
	private Department belongDep;
	
	
	@ManyToOne(cascade=CascadeType.DETACH,fetch = FetchType.LAZY)//删除时撤销所有的外键关联
    @JoinColumn(name="parent",nullable=true)
	private TrainPlan parent;
	
	//子计划集合
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="parent")
	@OrderColumn(name="trainPlanIndex")  
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
	private List<TrainPlan> childrenList;
	
	@ManyToOne(cascade=CascadeType.DETACH,fetch = FetchType.LAZY)
	@JoinColumn(name = "trainGoal", nullable = true)
	private TrainGoal trainGoal;
	
	//实施计划集合
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="itemPlanid")
	@OrderColumn(name="implementTrainPlanIndex")  
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
	private Set<ImplementPlan> implmenPlanSet;
	
	//上级部门编码
	@Column
	private String parentCode;

	//培训目标
	@Lob
	private String newTrainGoal;

	
	@OneToMany(fetch = FetchType.LAZY)  
	@JoinColumn(name = "TrainClassRefTrainPlanSet")
	private Set<TrainClass> trainClassSet;
	
	@OneToMany(fetch = FetchType.LAZY)  
	@JoinColumn(name = "CourseRefTrainPlanSet")
	private Set<Course> courseSet;
	
	@OneToMany(fetch = FetchType.LAZY)  
	@JoinColumn(name = "CourseRefTableSet")
	private Set<ApplyTrainPlanActiveTable> tableSet;
	
	@ManyToMany( fetch = FetchType.LAZY)
	private Set<Employee> supervisorSet;//计划负责人
	
	@ManyToMany( fetch = FetchType.LAZY)
	private Set<Lecturer> lecturerSet;//培训讲师
	
	public Set<Lecturer> getLecturerSet() {
		return lecturerSet;
	}
	public void setLecturerSet(Set<Lecturer> lecturerSet) {
		this.lecturerSet = lecturerSet;
	}
	public Set<Employee> getSupervisorSet() {
		return supervisorSet;
	}
	public void setSupervisorSet(Set<Employee> supervisorSet) {
		this.supervisorSet = supervisorSet;
	}
	public Set<ApplyTrainPlanActiveTable> getTableSet() {
		return tableSet;
	}
	public void setTableSet(Set<ApplyTrainPlanActiveTable> tableSet) {
		this.tableSet = tableSet;
	}
	public Set<TrainClass> getTrainClassSet() {
		return trainClassSet;
	}
	public void setTrainClassSet(Set<TrainClass> trainClassSet) {
		this.trainClassSet = trainClassSet;
	}
	public Set<Course> getCourseSet() {
		return courseSet;
	}
	public void setCourseSet(Set<Course> courseSet) {
		this.courseSet = courseSet;
	}
	
	
	public String getTrainFlock() {
		return trainFlock;
	}
	public void setTrainFlock(String trainFlock) {
		this.trainFlock = trainFlock;
	}
	public Integer getEvaluation() {
		return evaluation;
	}
	public void setEvaluation(Integer evaluation) {
		this.evaluation = evaluation;
	}
	public String getOrganizer() {
		return organizer;
	}
	public void setOrganizer(String organizer) {
		this.organizer = organizer;
	}
	public String getLessonPre() {
		return lessonPre;
	}
	public void setLessonPre(String lessonPre) {
		this.lessonPre = lessonPre;
	}
	public Double getHours() {
		return hours;
	}
	public void setHours(Double hours) {
		this.hours = hours;
	}
	public String getInterOrExterTrain() {
		return interOrExterTrain;
	}
	public void setInterOrExterTrain(String interOrExterTrain) {
		this.interOrExterTrain = interOrExterTrain;
	}
	
	
	
	public String getProjectType() {
		return projectType;
	}
	public void setProjectType(String projectType) {
		this.projectType = projectType;
	}
	public CommTree getClassification() {
		return classification;
	}
	public void setClassification(CommTree classification) {
		this.classification = classification;
	}
	public TrainPlan getParent() {
		return parent;
	}
	public void setParent(TrainPlan parent) {
		this.parent = parent;
	}
	public List<TrainPlan> getChildrenList() {
		return childrenList;
	}
	public void setChildrenList(List<TrainPlan> childrenList) {
		this.childrenList = childrenList;
	}
		
	public Boolean getNeedReview() {
		return needReview;
	}
	public void setNeedReview(Boolean needReview) {
		this.needReview = needReview;
	}
	
	public TrainGoal getTrainGoal() {
		return trainGoal;
	}
	public void setTrainGoal(TrainGoal trainGoal) {
		this.trainGoal = trainGoal;
	}
	
	public String getParentCode() {
		return parentCode;
	}
	public void setParentCode(String parentCode) {
		this.parentCode = parentCode;
	}
	public String getNewTrainGoal() {
		return newTrainGoal;
	}
	public void setNewTrainGoal(String newTrainGoal) {
		this.newTrainGoal = newTrainGoal;
	}
	public String getDepType() {
		return depType;
	}
	public void setDepType(String depType) {
		this.depType = depType;
	}
	public Department getBelongDep() {
		return belongDep;
	}
	public void setBelongDep(Department belongDep) {
		this.belongDep = belongDep;
	}
	public TableBasic getTable() {
		return table;
	}
	public void setTable(TableBasic table) {
		this.table = table;
	}
	
	
	public Set<ImplementPlan> getImplmenPlanSet() {
		return implmenPlanSet;
	}
	public void setImplmenPlanSet(Set<ImplementPlan> implmenPlanSet) {
		this.implmenPlanSet = implmenPlanSet;
	}
	
	//培训计划类型
	public String getPlanType(){
		return Plan_Enum.TrainPlan.toString();
	}
	
	public String getPlanTypeText(){
		return  LangHelper.getMessage("auto_652") ;
	}
	
	//获取当前的课程和子项目下的所有课程
	public Set<Course> getAllCourseSet() {
		Set<Course> currentCourseSet= getEffectCourseSet().stream().collect(Collectors.toSet());
		
		for(TrainPlan item : getImplmenPlanSet()){
			for(Course course : item.getEffectCourseSet()){
				currentCourseSet.add(course);
			}
		}	
		return currentCourseSet;
	}
	
	//获取当前的课程和子项目下的所有班级
	public Set<TrainClass> getAllTrainClassSet() {
		Set<TrainClass> currentTrainClassSet= getEffectTrainClassSet().stream().collect(Collectors.toSet());
		
		for(TrainPlan item : getImplmenPlanSet()){
			for(TrainClass trainClass : item.getEffectTrainClassSet()){
				currentTrainClassSet.add(trainClass);
			}
		}	
		return currentTrainClassSet;
	}
	
	//获取有效课程,过滤课程模板
	public Set<Course> getEffectCourseSet() {
		
		Set<Course> filterCourseSet=new HashSet<Course>();
		
		if(this.getCourseSet() != null){
			filterCourseSet=this.getCourseSet().stream()
					.filter(r -> r.getIsTemplate() == null || !r.getIsTemplate() )
					.collect(Collectors.toSet());
			
		}else{
			filterCourseSet=null;
		}
		
		return filterCourseSet;
	}
		
	//获取有效课程,过滤申请中的班级
	public Set<TrainClass> getEffectTrainClassSet() {
		
		Set<TrainClass> filterCourseSet=new HashSet<TrainClass>();
		
		if(this.getTrainClassSet() != null){
			filterCourseSet=this.getTrainClassSet().stream()
					.filter(r -> r.getIsApply() == null || !r.getIsApply() )
					.collect(Collectors.toSet());
			
		}else{
			filterCourseSet=null;
		}
		
		return filterCourseSet;
	}
	
	
	public TrainPlan() {
		setTrainClassSet(new HashSet<TrainClass>());
		setCourseSet(new HashSet<Course>());
		setTableSet(new HashSet<ApplyTrainPlanActiveTable>());
		setSupervisorSet(new HashSet<Employee>());
	    lecturerSet=new HashSet<Lecturer>();
	    setChildrenList(new ArrayList<TrainPlan>());
	    setImplmenPlanSet(new HashSet<ImplementPlan>());
	}
	
}
