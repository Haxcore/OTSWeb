package com.supcon.trainWeb.Entity;

import java.util.UUID;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
 import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Version;
import org.hibernate.annotations.GenericGenerator;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;

//班级任务内容评价
@Entity
@Table
public class TrainClassTaskComment implements Cloneable{
	
	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private	String id;
	 
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	 
	@Override
	public int hashCode() {//注意，这里重写与否决定于结果 
		return id.hashCode();
	}
	
	public TrainClassTaskComment()
	{
		setId(UUID.randomUUID().toString());
	 }

	public void getJsonData(JSONObject temp)
	{
		temp.put("id",  getId());
 		temp.put("necessityRate",  getNecessityRate());
		temp.put("pertinenceRate", getPertinenceRate());
		temp.put("processRate",  getProcessRate());
		temp.put("taskId", getTrainClassTask() !=null ? getTrainClassTask().getId() : "");
		temp.put("taskName",  getTrainClassTask() !=null ? getTrainClassTask().getName() : "");
		temp.put("taskType",  getTrainClassTask() !=null ? getTrainClassTask().getTaskType() : "");
		
		//计算加权评分
		JSONObject  courseFilterEvaluateCfgMap= CommonHelper.getTrainClassFilterEvaluateCfgMap().getJSONObject("classContent");
		
		double necessity =1;
		double pertinence =1;
		double increase =1;
		
		if(courseFilterEvaluateCfgMap.get("necessity") != null) {
			necessity = courseFilterEvaluateCfgMap.getDoubleValue("necessity");
		}
		
		if(courseFilterEvaluateCfgMap.get("pertinence") != null) {
			pertinence = courseFilterEvaluateCfgMap.getDoubleValue("pertinence");
		}
		
		if(courseFilterEvaluateCfgMap.get("increase") != null) {
			increase = courseFilterEvaluateCfgMap.getDoubleValue("increase");
		}
		
		double sum=getNecessityRate()*necessity+getPertinenceRate()*pertinence+getProcessRate()*increase;
		double base =necessity + pertinence+ increase;
		double avg=sum/base;
		temp.put("avgTaskContentRateSum",  sum);
		temp.put("avgTaskContentRateBase",  base);
		temp.put("avgTaskContentRate", Double.parseDouble((String.format("%.1f", avg))));
  		
	}
	
	@Version
	private int version; 
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false; 
		TrainClassTaskComment other = (TrainClassTaskComment) obj;
		 return	 (id.equals(other.getId())); 
	}
    		
	//必要性评分
	@Column
	private Double necessityRate;

	//针对性评分
	@Column
	private Double pertinenceRate;

	//提高程度评分
	@Column
	private Double processRate;
	
	//所属任务
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name="trainClassTask_comment")
	private  TrainClassTask  trainClassTask;
	
 
	
	public int getVersion() {
		return version;
	}
	public void setVersion(int version) {
		this.version = version;
	}	
 
	
	
	public Double getNecessityRate() {
		return necessityRate;
	}
	public void setNecessityRate(Double necessityRate) {
		this.necessityRate = necessityRate;
	}
	public Double getPertinenceRate() {
		return pertinenceRate;
	}
	public void setPertinenceRate(Double pertinenceRate) {
		this.pertinenceRate = pertinenceRate;
	}
	public Double getProcessRate() {
		return processRate;
	}
	public void setProcessRate(Double processRate) {
		this.processRate = processRate;
	}
	
	public TrainClassTask getTrainClassTask() {
		return trainClassTask;
	}
	public void setTrainClassTask(TrainClassTask trainClassTask) {
		this.trainClassTask = trainClassTask;
	}
	
	@Override
	public TrainClassTaskComment clone() throws CloneNotSupportedException {
		TrainClassTaskComment courseTaskMark=(TrainClassTaskComment)super.clone();
		return courseTaskMark;
	}
	
}
