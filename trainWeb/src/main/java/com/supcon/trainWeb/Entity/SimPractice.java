package com.supcon.trainWeb.Entity;

import java.text.SimpleDateFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.OrderColumn;
import javax.persistence.Table;

import com.supcon.commonResource.Entity.CommTree;
import com.supcon.organizeEntity.Employee;

/**仿真实训类
 * @author liyiwei
 * 2021-07-28
 */
@Entity 
@Table
public class SimPractice {
	
	public SimPractice() {
		super();
		id=UUID.randomUUID().toString();
	}

	@Id
	@Column
	private String id;

	@Column
	private String name;
	
	@Column
	private String taskId;
	
	@Column
	@Lob
	private String profile;
	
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

	public String getTaskId() {
		return taskId;
	}

	public void setTaskId(String taskId) {
		this.taskId = taskId;
	}

	public String getProfile() {
		return profile;
	}

	public void setProfile(String profile) {
		this.profile = profile;
	}
	
	
	
	
}
