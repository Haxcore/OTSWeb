package com.supcon.trainWeb.Entity;

import java.util.HashMap;
import java.util.Map;

import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;

import javax.persistence.ManyToOne;
import javax.persistence.MapKeyColumn;

import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.GenericGenerator;

import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.ExamError_enum;

 

@Entity
@Table
@Inheritance(strategy = InheritanceType.JOINED)
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
public class ExamTaskEmployeeRunState {
	
	@Id
	@Column(name="id")
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="examination_idEx", nullable = true)
	private CourseTaskExamination examination;//课程任务的考试
	
	@ElementCollection
	@CollectionTable(name="eEuntimeStateExE")
	@MapKeyColumn(name="eEmployee_IdEx")
	@Column(name="eExamRuntime_StateEx")
	private Map<Employee,ExamError_enum> exam_runtime_State;//人员和考试状态的集合
	
	public Map<Employee, ExamError_enum> getExam_runtime_State() {
		return exam_runtime_State;
	}
	public void setExam_runtime_State(Map<Employee, ExamError_enum> exam_runtime_State) {
		this.exam_runtime_State = exam_runtime_State;
	}
	
	
	public CourseTaskExamination getExamination() {
		return examination;
	}
	public void setExamination(CourseTaskExamination examination) {
		this.examination = examination;
	}
	public ExamTaskEmployeeRunState()
	{
		setExam_runtime_State(new HashMap<>());
	}
 
	public String getId() {
		return id; 
	}
	 
	public void setId(String id) {
		this.id = id;
	}
	
}
