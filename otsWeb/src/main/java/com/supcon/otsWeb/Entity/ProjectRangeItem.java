package com.supcon.otsWeb.Entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.GenericGenerator;

@Entity
@Table

public class ProjectRangeItem {

    @Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy="uuid")
    
    public String id;
    
	@Column(name="server")
	private String server;
	
	@Column(name="serverid")
	private String serverid;

	public String getServer() {
		return server;
	}

	public void setServer(String server) {
		this.server = server;
	}

	public String getServerid() {
		return serverid;
	}

	public void setServerid(String serverid) {
		this.serverid = serverid;
	}
	
	public String getProjectid() {
		return projectid;
	}

	public void setProjectid(String projectid) {
		this.projectid = projectid;
	}

	@Column(name="projectid")
	private String projectid;
	
	
	public String getProject() {
		return project;
	}

	public void setProject(String project) {
		this.project = project;
	}

	public String getSubPoject() {
		return subPoject;
	}

	public void setSubPoject(String subPoject) {
		this.subPoject = subPoject;
	}

	public String getSubPojectid() {
		return subPojectid;
	}

	public void setSubPojectid(String subPojectid) {
		this.subPojectid = subPojectid;
	}

	@Column(name="project")
	private String project;
	
	@Column(name="subPoject")
	private String subPoject;
	@Column(name="subPojectid")
	private String subPojectid;
}
