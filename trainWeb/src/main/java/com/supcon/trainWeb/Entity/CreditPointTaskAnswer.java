package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Version;
import javax.servlet.http.HttpServletRequest;

import org.hibernate.Session;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.validator.constraints.Currency;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.CreditRecordState_Enum;
import com.supcon.trainWeb.Entity.enumClass.Question_Enum;
import com.supcon.trainWeb.Server.CourseServer;

/**
 * 积分学习记录类
 * */
@Entity 
@Table
@Inheritance(strategy = InheritanceType.JOINED)
public class CreditPointTaskAnswer {
	
	//完成进度
	@Column
	private Double process;
	
	//用时
	@Column
	private Integer useTime;
	
	//积分规则类
	@ManyToOne(cascade=CascadeType.ALL)//删除时撤销所有的外键关联
    @JoinColumn(name="CreditPointTask_ID",nullable=true)
	private CreditPointTask  creditPointTask;
	
	//完成时间
	@Column
	private Timestamp overTime;
	
	//获取积分
	@Column
	private Double acquireScore;
	
	//关联的培训内容id
	@Column
  	private String  refTrainId;
	
	//关联的培训内容的学习状态
	@Column
  	private CreditRecordState_Enum  creditRecordState_Enum;
	
	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private String id;
	
	@Version
	private int version;
	
	//关联学员记录类
	@ManyToOne(cascade=CascadeType.DETACH)//删除时撤销所有的外键关联
    @JoinColumn(name="CreditTaskMemberAnswer_id",nullable=true) 
	public CreditTaskMemberAnswer creditTaskMemberAnswer;

	public boolean isPass()
	{
		return (process == 100);
	}

	
	public Timestamp getOverTime() {
		return overTime;
	}

	public void setOverTime(Timestamp overTime) {
		this.overTime = overTime;
	}

	public CreditPointTaskAnswer()
	{
		useTime = 0;
		process = 0d;
		acquireScore = 0d;
		setId(UUID.randomUUID().toString());
		setOverTime(new Timestamp(System.currentTimeMillis()));
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public int getVersion() {
		return version;
	}

	public void setVersion(int version) {
		this.version = version;
	}
	
	
	
	public String getRefTrainId() {
		return refTrainId;
	}


	public void setRefTrainId(String refTrainId) {
		this.refTrainId = refTrainId;
	}


	public CreditRecordState_Enum getCreditRecordState_Enum() {
		return creditRecordState_Enum;
	}


	public void setCreditRecordState_Enum(CreditRecordState_Enum creditRecordState_Enum) {
		this.creditRecordState_Enum = creditRecordState_Enum;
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
	 
		CreditPointTaskAnswer other = (CreditPointTaskAnswer) obj;
		 return	 (id.equals(other.getId()));
		 
	}
	

	public void update(Map<String, String[] > request, BaseDaoNoGenericsImp baseDaoNoGenerics, Session session) {
		
	}

	public int getUseTime() {
		return useTime;
	}

	public void setUseTime(int useTime) {
		this.useTime = useTime;
	}
	
	public Double getProcess() {
		return process;
	}

	public void setProcess(Double process) {
		this.process = process;
	}

	public CreditPointTask getCreditPointTask() {
		return creditPointTask;
	}



	public void setCreditPointTask(CreditPointTask creditPointTask) {
		this.creditPointTask = creditPointTask;
	}



	public Double getAcquireScore() {
		return acquireScore;
	}



	public void setAcquireScore(Double acquireScore) {
		this.acquireScore = acquireScore;
	}



	public CreditTaskMemberAnswer getCreditTaskMemberAnswer() {
		return creditTaskMemberAnswer;
	}



	public void setCreditTaskMemberAnswer(CreditTaskMemberAnswer creditTaskMemberAnswer) {
		this.creditTaskMemberAnswer = creditTaskMemberAnswer;
	}



	public void setUseTime(Integer useTime) {
		this.useTime = useTime;
	}



	public void setJsonData(JSONObject temp) {
			
	}
	

	public JSONObject getJSONData() {
		
		JSONObject obj=new JSONObject();
		obj.put("overTime", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(this.getOverTime()));
		obj.put("acquireScore", this.getAcquireScore());
		if(this.getCreditPointTask() != null){
			JSONObject task = new JSONObject();
			this.getCreditPointTask().getJsonData(task, false);
			obj.put("task", task);
			
			if(this.getCreditPointTask().getOwner() != null){
				JSONObject credit = this.getCreditPointTask().getOwner().getJSONData();
				obj.put("credit", credit);
			}
		}		
		return obj;
	}

	
}
