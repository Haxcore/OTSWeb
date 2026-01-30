package com.supcon.trainWeb.Entity;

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

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;

@Entity
@Table
public class CourseReportItem {
	@Version
	private int version; 

	public int getVersion() {
		return version;
	}
	@Override
	public int hashCode() {//注意，这里重写与否决定于结果
	   
		return id.hashCode();
	}
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
	 
		CourseReportItem other = (CourseReportItem) obj;
		 return	 (id.equals(other.getId()));
		 
	}
	public void setVersion(int version) {
		this.version = version;
	}
	@Column
	private int innumber;
	@Column
	private int learnNumber;
	 
	@Column
	private int finishNumber;
	@Column
	private int useTime;
 
 
	
	public String getId() {
		return id; 
	}
	 
	public void setId(String id) {
		this.id = id;
	}
	
	public Course getCourse() {
		return course;
	}
	public void setCourse(Course course) {
		this.course = course;
	}
 
	 
	 
	public int getUseTime() {
		return useTime;
	}
	public void setUseTime(int useTime) {
		this.useTime = useTime;
	}
	public int getFinishNumber() {
		return finishNumber;
	}
	public void setFinishNumber(int finishNumber) {
		this.finishNumber = finishNumber;
	}
 
	public int getLearnNumber() {
		return learnNumber;
	}
	public void setLearnNumber(int learnNumber) {
		this.learnNumber = learnNumber;
	}
	public int getInnumber() {
		return innumber;
	}
	public void setInnumber(int innumber) {
		this.innumber = innumber;
	}
	@Column
	private double totalprocess;
	
	@Id
	@Column(name="id")
	 
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	
	
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="owner_id")
	private Course course;

	public void update(Session session, BaseDaoNoGenericsImp dao) {
		// TODO Auto-generated method stub
		JSONObject temp = course.getEmpLearnInfo(session,dao);
		this.setInnumber( temp.getIntValue("innumber"));
		 
		this.setLearnNumber ( temp.getIntValue("learnNumber")); 
		
		this.setFinishNumber(temp.getIntValue("finishNumber")); 
		 
		this.setUseTime(temp.getIntValue("useTime"));
		  
		
		if(temp.getDouble("learnNumber") > 0)
		{ 
			this.setTotalprocess(temp.getDouble("totalProcess"));
		}
		 
	}
	public double getTotalprocess() {
		return totalprocess;
	}
	public void setTotalprocess(double totalprocess) {
		this.totalprocess = totalprocess;
	}
	
	
}
