package com.supcon.trainWeb.Entity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.Session;
import org.hibernate.annotations.GenericGenerator;

import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Employee;

@Entity 
@Table
public class TrainClassTask implements Cloneable {
	
	 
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
	public Examination getExamination() {
		return examination;
	}
	public void setExamination(Examination examination) {
		this.examination = examination;
	}
	public Course getCourse() {
		return course;
	}
	public void setCourse(Course course) {
		this.course = course;
	}
	public int getTaskType() {

		if(this.getCourse() != null)
		{
			return 0;
		}
		return 1;
	}
	@Column
	private Boolean deprecated;
	
	public Boolean getDeprecated() {
		return deprecated;
	}
	public void setDeprecated(Boolean deprecated) {
		this.deprecated = deprecated;
	}
	@ManyToOne(fetch = FetchType.LAZY,cascade = CascadeType.ALL)
	@JoinColumn(name = "examination", nullable = true)
 
	private Examination examination ;
	
	@ManyToOne(fetch = FetchType.LAZY,cascade = CascadeType.ALL)
	@JoinColumn(name = "course", nullable = true) 
	private Course course ;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "TrainClass_ID", nullable = true) 
	private TrainClass trainClass ;

	
	@Column(nullable = true)
	private String  cloneId;
	
	public String getCloneId() {
		return cloneId;
	}
	public void setCloneId(String cloneId) {
		this.cloneId = cloneId;
	}
	
	
	public Long getUseTime(Session session,BaseDaoNoGenerics dao,Employee iter) {
		if(this.getCourse() != null)
		{
			return this.getCourse().getUseTime(session, dao, iter);
		}

		if(this.getExamination() != null)
		{
			return this.getExamination().getUseTime(session, dao, iter);
		}
		return null;

	}
	
	
	public double getProcess(Employee iter) {
		// TODO Auto-generated method stub

		if(this.getCourse() != null)
		{
			return this.getCourse().getProcess(iter);
		}
		
		if(this.getExamination() != null)
		{
			return this.getExamination().getProcess(iter);
		}
		return 0;

	}
	public TrainClass getTrainClass() {
		return trainClass;
	}
	public void setTrainClass(TrainClass trainClass) {
		this.trainClass = trainClass;
	}
	public String getName() {
		// TODO Auto-generated method stub
		if(this.getCourse() != null)
		{
			return this.getCourse().getName();
		}
		
		if(this.getExamination() != null)
		{
			return this.getExamination().getName();
		}
		return "";
	}
	public String getTypeText() {
		// TODO Auto-generated method stub
		if(this.getCourse() != null)
		{
			return ""+LangHelper.getMessage("4000_30")+"";
		}
		
		else	if(this.getExamination() != null)
		{
			return ""+LangHelper.getMessage("examinationtask")+"";
		}
		return "";
	}
	
	public String getEmployeeReport(Employee employee) {
		// TODO Auto-generated method stub
		if( getExamination() != null)
		{
			List<ExaminationReport> list = getExamination().getEmployeeReportList(employee.getId(),true);
			
			if(list.size() > 0)
			{
				return list.get(list.size()  - 1 ).getId();
			}
			
			
			 
		}
		return "";
	}
	public TrainBasic getTrainBasicObject() {
		TrainBasic train=null;
		if(course!=null) {
			train=course;
		}else {
			train=examination;
		}
		return train;
	}
	public void deleteReference(Session oSession,BaseDaoNoGenericsImp dao,IMediator iMediator) {
		
		if(course!=null) {
			course.forceDelete(oSession, dao,iMediator);
			dao.delete(oSession, course);
			this.setCourse(null);
		}else {
			examination.forceDelete(oSession, dao,iMediator);
			dao.delete(oSession, examination);
			this.setExamination(null);
		}
	}
	
	
	@Override
	public TrainClassTask clone() throws CloneNotSupportedException {
		TrainClassTask e = (TrainClassTask) super.clone();
		e.setId(null);
		e.setExamination(null);
		e.setCourse(null);
		e.setCloneId(this.getId());
		e.setTrainClass(null);
 		return e;
	}
	 
}
