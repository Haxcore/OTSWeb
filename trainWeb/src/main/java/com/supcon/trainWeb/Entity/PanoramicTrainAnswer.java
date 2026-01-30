package com.supcon.trainWeb.Entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.GenericGenerator;

import com.supcon.organizeEntity.Employee;

/**
 * 全景实训答案
 * @author lijiaxin
 * @date 2023年3月23日
 *
 */
@Entity
@Table
public class PanoramicTrainAnswer {

	@Id
	@Column(name="id")
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	
	// 用户
	@ManyToOne
	@JoinColumn(name = "user_id")
	private Employee employee;
	
	// 创建时间
	@Column
	private Date createTime;
	
	// 修改时间
	@Column
	private Date updateTime;
	
	// 题型
	@Column
	private String answerType;
	
	// 实训
	@ManyToOne
	@JoinColumn(name = "panoramicTrain_id")
	private PanoramicTrain panoramicTrain;
	
	// 步骤
	@ManyToOne
	@JoinColumn(name = "panoNode_id")
	private PanoNode panoNode;
	
	// 提交记录
	@Column
	@Lob
	private String history;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Employee getEmployee() {
		return employee;
	}

	public void setEmployee(Employee employee) {
		this.employee = employee;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}

	public String getAnswerType() {
		return answerType;
	}

	public void setAnswerType(String answerType) {
		this.answerType = answerType;
	}

	public PanoramicTrain getPanoramicTrain() {
		return panoramicTrain;
	}

	public void setPanoramicTrain(PanoramicTrain panoramicTrain) {
		this.panoramicTrain = panoramicTrain;
	}

	public PanoNode getPanoNode() {
		return panoNode;
	}

	public void setPanoNode(PanoNode panoNode) {
		this.panoNode = panoNode;
	}

	public String getHistory() {
		return history;
	}

	public void setHistory(String history) {
		this.history = history;
	}
	
}
