package com.supcon.trainWeb.Entity;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.ManyToMany;
import javax.persistence.Table;

import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSONObject;
import com.supcon.trainWeb.Entity.enumClass.OTSTrainBase_enum;

/**
 * 
 * @author chenzhuo
 *ots培训故障基类
 */
@Entity 
@Table
@Inheritance(strategy = InheritanceType.JOINED)
public class OTSTrainBase  implements Cloneable  {
	
	public OTSTrainBase() {
		setId(UUID.randomUUID().toString());
 	}

	
	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private	String id;

	//类型的id
	@Column(nullable = true)
	private String sid;
	
	@Column
	private String name;	
	
	//类型
	@Column
	private String sourceType;	
	
	//描述
	@Column
	private String desc;	
	
	//描述
	@Column(nullable = true)
	private String projectName;	
	
	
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

	public String getSourceType() {
		return sourceType;
	}


	public void setSourceType(String sourceType) {
		this.sourceType = sourceType;
	}
 
	public String getDesc() {
		return desc;
	}


	public void setDesc(String desc) {
		this.desc = desc;
	}


	public OTSTrainBase_enum getTrainType() {
		return null;
	}
	
	public String getProjectName() {
		return projectName;
	}


	public void setProjectName(String projectName) {
		this.projectName = projectName;
	}
	
	public String getSid() {
		return sid;
	}


	public void setSid(String sid) {
		this.sid = sid;
	}


	public void getJSON(JSONObject obj) {
		obj.put("id", this.getId());
		obj.put("sid", this.getSid());
		obj.put("name", this.getName());	
		obj.put("sourceType", this.getSourceType());	
		obj.put("desc", this.getDesc());	
	}
	
	

	
}
