package com.supcon.trainWeb.Entity;

import java.util.HashSet;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSONObject;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.OTSTrainBase_enum;

/**
 * 
 * @author chenzhuo
 *ots培训配置类
 */
@Entity 
@Table
@Inheritance(strategy = InheritanceType.JOINED)
public class OTSTrainCfg  implements Cloneable  {
	
	public OTSTrainCfg() {
	}
		

	@Id
	@Column(name="id") 
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	
	//关联的OTS培训任务学员培训配置信息
	@ManyToOne(fetch = FetchType.LAZY,cascade=CascadeType.DETACH)//删除时撤销所有的外键关联
    @JoinColumn(name="otsTrainMemberCfg",nullable=true)
	private CourseOTSTrainMemberCfg otsTrainMemberCfg;
	
	//关联的OTS培训配置信息的类型
	@ManyToOne(fetch = FetchType.LAZY,cascade=CascadeType.DETACH)//删除时撤销所有的外键关联
    @JoinColumn(name="otsTrainBase",nullable=true)
	private OTSTrainBase otsTrainBase;
	
	//关联的OTS培训配置信息的任务
	@ManyToOne(fetch = FetchType.LAZY,cascade=CascadeType.DETACH)//删除时撤销所有的外键关联
    @JoinColumn(name="courseTaskOTSTrain_id",nullable=true)
	private CourseTaskBase courseTaskBase;
	
	public String getId() {
		return id;
	}


	public void setId(String id) {
		this.id = id;
	}	
 
	public CourseOTSTrainMemberCfg getOtsTrainMemberCfg() {
		return otsTrainMemberCfg;
	}


	public void setOtsTrainMemberCfg(CourseOTSTrainMemberCfg otsTrainMemberCfg) {
		this.otsTrainMemberCfg = otsTrainMemberCfg;
	}


	public OTSTrainBase getOtsTrainBase() {
		return otsTrainBase;
	}


	public void setOtsTrainBase(OTSTrainBase otsTrainBase) {
		this.otsTrainBase = otsTrainBase;
	}


	public CourseTaskBase getCourseTaskBase() {
		return courseTaskBase;
	}


	public void setCourseTaskBase(CourseTaskBase courseTaskBase) {
		this.courseTaskBase = courseTaskBase;
	}


	public OTSTrainBase_enum getTrainType() {
		return  this.getOtsTrainBase() != null ? this.getOtsTrainBase().getTrainType() : null;
	}


	public void getJSON(JSONObject obj) {
		if(this.getOtsTrainBase() != null) {
			this.getOtsTrainBase().getJSON(obj);
		}
	}
	
	

	
}
