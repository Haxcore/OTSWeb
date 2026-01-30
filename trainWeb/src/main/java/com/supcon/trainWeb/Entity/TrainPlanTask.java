package com.supcon.trainWeb.Entity;

import java.text.ParseException;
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
import com.supcon.trainWeb.Control.StudyGroupControl;


/**
 * 
 * @author chenzhuo
 *人才计划任务类
 */
@Entity 
@Table
public class TrainPlanTask implements Cloneable {

	@Id
	@Column(name="id")
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;

	@Version
	private int version; 

	@Column
	private Boolean deprecated;

	@ManyToOne(fetch = FetchType.LAZY,cascade = CascadeType.ALL)
	@JoinColumn(name = "techTalentPlanId", nullable = true)
	private TechTalentPlan owner;
	
	
	@ManyToOne(fetch = FetchType.LAZY,cascade = CascadeType.ALL)
	@JoinColumn(name = "studyGroupid", nullable = true)
	private StudyGroup studyGroup;

	@Column(nullable = true)
	private String cloneId;
	
	public String getCloneId() {
		return cloneId;
	}

	public void setCloneId(String cloneId) {
		this.cloneId = cloneId;
	}
	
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

	public Boolean getDeprecated() {
		return deprecated;
	}

	public void setDeprecated(Boolean deprecated) {
		this.deprecated = deprecated;
	}
	
	public TechTalentPlan getOwner() {
		return owner;
	}

	public void setOwner(TechTalentPlan owner) {
		this.owner = owner;
	}

	public StudyGroup getStudyGroup() {
		return studyGroup;
	}

	public void setStudyGroup(StudyGroup studyGroup) {
		this.studyGroup = studyGroup;
	}

	public double getProcess(Employee iter) {
 
		if(this.getStudyGroup() != null)
		{
			return this.getStudyGroup().getProcess(iter);
		}
		return 0;

	}

	public String getName() {
		
		if(this.getStudyGroup() != null)
		{
			return this.getStudyGroup().getName();
		}
		return "";
	}
 
	@Override
	public TrainPlanTask clone() throws CloneNotSupportedException {
		TrainPlanTask e = (TrainPlanTask) super.clone();
		e.setId(null);
 		e.setCloneId(this.getId());
		e.setStudyGroup(null);
		e.setOwner(null);
 		return e;
	}

	public TrainPlanTask copy(Session session, BaseDaoNoGenerics dao) throws Exception {
		if(this.getStudyGroup() != null){
			StudyGroup c_studyGroup=this.getStudyGroup().copy(session, dao,false);
			this.setStudyGroup(c_studyGroup);
		}
 		return this;
	}

	public void forceDelete(Session session, BaseDaoNoGenericsImp dao, IMediator iMediator) {
		 StudyGroup studyGroup= this.getStudyGroup();
		 studyGroup.forceDelete( session, dao,iMediator);
		 this.setStudyGroup(null);
		 this.setOwner(null);
		 dao.delete(session, this);
	}
 
	public boolean hasMember(Employee employee2) {

		if(this.getOwner() != null){
    			return this.getOwner().hasMember(employee2);	
		}
		return false;
	}
	
	public List<Employee> getEmployeeMemberList(BaseDaoNoGenerics dao,Boolean state)
	{
		if(this.getOwner() != null)
		{
			return	this.getOwner().getEmployeeMemberList(dao,state);
		}

		return null;
	}
	
	public List<Employee> getEmployeeMemberList(Session session, BaseDaoNoGenerics dao, Boolean onlyWork) {
		if(this.getOwner() != null)
		{
			return	this.getOwner().getEmployeeMemberList(session,dao,onlyWork);
		}

		return null;
	}
	
	public List<Employee> getEmployeeMemberList(Session session, BaseDaoNoGenerics dao, Boolean state, String strFilter) {
		if(this.getOwner() != null)
		{
			return	this.getOwner().getEmployeeMemberList(session,dao,state,strFilter);
		}

		return null;
	}

	public List<MemberBasic> getCourseMemberListEx() {
		if(this.getOwner() != null)
		{
			return	this.getOwner().getCourseMemberListEx();
		}

		return null;
	}
	
	public Boolean getIsClose() {
		if(this.getOwner() != null)
		{
			return	this.getOwner().getIsClose();
		}

		return true;
	}

	
	public boolean isComplete(Session session,BaseDaoNoGenerics dao,Employee employee) {


		if(this.getStudyGroup() != null)
		{
			return this.getStudyGroup().isComplete(session,dao,employee);
		}
		return false;


	}

	 
	 
}
