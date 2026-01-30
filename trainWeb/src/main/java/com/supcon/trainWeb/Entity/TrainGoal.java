package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.Version;

import org.hibernate.annotations.GenericGenerator;

import com.supcon.commonResource.CommonHelper;
import com.supcon.organizeEntity.Employee;

@Entity
public class TrainGoal {
	
	public TrainGoal()
	{
		setCreatetime(CommonHelper.getNew());
	}
	@Id
	@Column(name="id")
	 
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	
	
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="creater")
	private Employee creater;
	
	
	@Column
	private Timestamp createtime;
	
	
	@Column
	private String title;
	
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
	
	public String getContent() {
		return content;
	}


	public void setContent(String content) {
		this.content = content;
	}

	public String getStandard() {
		return standard;
	}


	public void setStandard(String standard) {
		this.standard = standard;
	}

	public String getCondition() {
		return condition;
	}


	public void setCondition(String condition) {
		this.condition = condition;
	}

	public Employee getCreater() {
		return creater;
	}


	public void setCreater(Employee creater) {
		this.creater = creater;
	}
	public Timestamp getCreatetime() {
		return createtime;
	}


	public void setCreatetime(Timestamp createtime) {
		this.createtime = createtime;
	}
	public String getRemark() {
		return remark;
	}


	public void setRemark(String remark) {
		this.remark = remark;
	}
	public String getTitle() {
		return title;
	}


	public void setTitle(String title) {
		this.title = title;
	}
	@Lob 
	@Column
	private String content;//内容
	
	@Lob 
	@Column
	private String standard;//标准
	
	@Lob 
	@Column(name="train_condition")
	private String condition;//条件
	@Lob 
	@Column
	private String remark;//条件
}
