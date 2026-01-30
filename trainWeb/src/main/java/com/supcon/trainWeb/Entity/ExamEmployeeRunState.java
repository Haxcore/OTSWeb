package com.supcon.trainWeb.Entity;

import java.util.HashMap;
import java.util.Map;

import javax.persistence.CascadeType;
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
public class ExamEmployeeRunState {
	
	@Id
	@Column(name="id")
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	
	@ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.REMOVE)
    @JoinColumn(name="examination_id", nullable = true)
	private Examination examination;//考试
	
	@ElementCollection
	@CollectionTable(name="eEuntimeState")
	@MapKeyColumn(name="eEmployee_Id")
	@Column(name="eExamRuntime_State")
	private Map<Employee,ExamError_enum> exam_runtime_State;//人员和考试状态的集合
	
	public Map<Employee, ExamError_enum> getExam_runtime_State() {
		return exam_runtime_State;
	}
	public void setExam_runtime_State(Map<Employee, ExamError_enum> exam_runtime_State) {
		this.exam_runtime_State = exam_runtime_State;
	}
	
	
	public Examination getExamination() {
		return examination;
	}
	public void setExamination(Examination examination) {
		this.examination = examination;
	}
	public ExamEmployeeRunState()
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
