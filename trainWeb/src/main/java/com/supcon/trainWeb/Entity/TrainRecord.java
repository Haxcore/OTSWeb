package com.supcon.trainWeb.Entity;


import java.util.HashSet;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSONObject;
import com.supcon.organizeEntity.Employee;

/**培训学习档案--手动上传记录
 * @author liyiwei
 *
 */
@Entity
@Table
public class TrainRecord {
	
	public TrainRecord() {
		
		setTrainRecordItems(new HashSet<>());
		setTrainBasic("");
	}
	@Id
	@Column(name = "id")
	@GeneratedValue(generator = "uuid")
	@GenericGenerator(name = "uuid", strategy = "uuid")
	private String id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "employee_id")
	private Employee employee;

	//静态缓存字符串
	@Column(nullable = false)
	private String trainBasic;
	@Column(nullable = false)
	private float onTotal;
	@Column(nullable = false)
	private float onYearTotal;
	@Column(nullable = false)
	private float onMonthTotal;
	@Column(nullable = false)
	private float offTotal;
	@Column(nullable = false)
	private float offYearTotal;
	@Column(nullable = false)
	private float offMonthTotal;
	@Column(nullable = false)
	private float examResultTotal;
	@Column(nullable = false)
	private float examResultYearTotal;
	@Column(nullable = false)
	private float examResultMonthTotal;
	

	@OneToMany(fetch = FetchType.LAZY)
	@JoinColumn(name = "trainRecordid")
	private Set<TrainRecordItem> trainRecordItems;
	
	public Set<TrainRecordItem> getTrainRecordItems() {
		return trainRecordItems;
	}
	public void setTrainRecordItems(Set<TrainRecordItem> trainRecordItems) {
		this.trainRecordItems = trainRecordItems;
	}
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
	public String getTrainBasic() {
		return trainBasic;
	}
	public void setTrainBasic(String trainBasic) {
		this.trainBasic = trainBasic;
	}
	public float getOnTotal() {
		return onTotal;
	}
	public void setOnTotal(float onTotal) {
		this.onTotal = onTotal;
	}
	public float getOnYearTotal() {
		return onYearTotal;
	}
	public void setOnYearTotal(float onYearTotal) {
		this.onYearTotal = onYearTotal;
	}
	public float getOnMonthTotal() {
		return onMonthTotal;
	}
	public void setOnMonthTotal(float onMonthTotal) {
		this.onMonthTotal = onMonthTotal;
	}
	public float getOffTotal() {
		return offTotal;
	}
	public void setOffTotal(float offTotal) {
		this.offTotal = offTotal;
	}
	public float getOffYearTotal() {
		return offYearTotal;
	}
	public void setOffYearTotal(float offYearTotal) {
		this.offYearTotal = offYearTotal;
	}
	public float getOffMonthTotal() {
		return offMonthTotal;
	}
	public void setOffMonthTotal(float offMonthTotal) {
		this.offMonthTotal = offMonthTotal;
	}
	public float getExamResultTotal() {
		return examResultTotal;
	}
	public void setExamResultTotal(float examResultTotal) {
		this.examResultTotal = examResultTotal;
	}
	public float getExamResultYearTotal() {
		return examResultYearTotal;
	}
	public void setExamResultYearTotal(float examResultYearTotal) {
		this.examResultYearTotal = examResultYearTotal;
	}
	public float getExamResultMonthTotal() {
		return examResultMonthTotal;
	}
	public void setExamResultMonthTotal(float examResultMonthTotal) {
		this.examResultMonthTotal = examResultMonthTotal;
	}
	
	
	
}
