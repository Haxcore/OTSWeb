package com.supcon.trainWeb.Entity;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.OTSTrainBase_enum;
import com.supcon.trainWeb.Entity.enumClass.OTSTrainLearningState_enum;
import com.supcon.trainWeb.Entity.enumClass.OTSTrainPState_enum;
 /**
 * 
 * @author chenzhuo
 *  OTS培训任务学员培训配置信息
 */
@Entity
@Table
public class CourseOTSTrainMemberCfg {
	
	public CourseOTSTrainMemberCfg()
	{
		setId(UUID.randomUUID().toString());	 
		setOtsTrainCfgSet(new HashSet<OTSTrainCfg>()); 
	}
		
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
	
	
	
    //获取配置信息
	public void getJsonData(JSONObject temp)
	{
		
		Set<OTSTrainCfg> setBase= getOtsTrainCfgSet() != null ? getOtsTrainCfgSet() : new HashSet<OTSTrainCfg>();
		
		String  conditionArr= "";
		String standardFaultArr= "";	
		
		for(OTSTrainCfg trainBase : setBase) {
			
			JSONObject obj =new JSONObject();
			trainBase.getJSON(obj);
			if(trainBase.getTrainType() == null) {
				continue;
			}
			
			if(trainBase.getTrainType().equals(OTSTrainBase_enum.condition)) {
				
				if(conditionArr.isEmpty()) {
					conditionArr=obj.getString("name");
				}else {
					conditionArr +=","+obj.getString("name");
				}
				
			}else {
				if(standardFaultArr.isEmpty()) {
					standardFaultArr=obj.getString("name");
				}else {
					standardFaultArr +=","+obj.getString("name");
				}
			}
		}
 
		temp.put("conditionArr", conditionArr);
		temp.put("mulfunctionArr", standardFaultArr);
		
		//IP
		temp.put("ip", this.getIp());
		temp.put("examstate", this.getExamState() != null ? this.getExamState().toString() : OTSTrainLearningState_enum.nostart);
		temp.put("examPublishState", this.getExamPublishState() != null ? this.getExamPublishState().toString() : OTSTrainPState_enum.nopublish);
		temp.put("eid", this.getEmployee().getId());
		temp.put("ecode", this.getEmployee().getCode());
		temp.put("ename", this.getEmployee().getName());
	}
	
	@Version
	private int version; 
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false; 
		CourseOTSTrainMemberCfg other = (CourseOTSTrainMemberCfg) obj;
		 return	 (id.equals(other.getId())); 
	}

	public int getVersion() {
		return version;
	}
	public void setVersion(int version) {
		this.version = version;
	}
 
  
   //关联学员
	@ManyToOne(fetch = FetchType.LAZY )
    @JoinColumn(name="employee")
	private Employee employee;
	
    //关联任务
	@ManyToOne(fetch = FetchType.LAZY )
    @JoinColumn(name="courseTaskOTSTrain_id")
	private  CourseTaskOTSTrain  courseTaskBase;
	
	//工况/故障集合	
	@OneToMany(fetch = FetchType.LAZY)
	@JoinColumn(name="otsTrainMemberCfg")
	@OrderColumn(name="otsTrainMemberCfgIndex")
	@Cascade(value=org.hibernate.annotations.CascadeType.ALL) 
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE) 
	private Set<OTSTrainCfg> otsTrainCfgSet;
	
	//考试状态
	@Column(name="examState")
	private OTSTrainLearningState_enum examState;
	
	//上一次的考试状态
	@Column(name="lastExamState",nullable = true)
	private OTSTrainLearningState_enum lastExamState;
	
	//考试发布状态
	@Column(name="examPublishState")
	private OTSTrainPState_enum examPublishState;

	//ip地址
	@Column
	private String  ip;

	public Employee getEmployee() {
		return employee;
	}
	public void setEmployee(Employee employee) {
		this.employee = employee;
	}
	public CourseTaskOTSTrain getCourseTaskBase() {
		return courseTaskBase;
	}
	public void setCourseTaskBase(CourseTaskOTSTrain courseTaskBase) {
		this.courseTaskBase = courseTaskBase;
	}
	public String getIp() {
		return ip;
	}
	public void setIp(String ip) {
		this.ip = ip;
	}
	public OTSTrainLearningState_enum getExamState() {
		return examState;
	}
	public void setExamState(OTSTrainLearningState_enum examState) {
		if(this.lastExamState == null ||  !this.lastExamState.equals(OTSTrainLearningState_enum.overcome)) {
			this.lastExamState=this.examState;
		}
		this.examState = examState;
	}
	public OTSTrainPState_enum getExamPublishState() {
		return examPublishState;
	}
	public void setExamPublishState(OTSTrainPState_enum examPublishState) {
		this.examPublishState = examPublishState;
	}
	public Set<OTSTrainCfg> getOtsTrainCfgSet() {
		return otsTrainCfgSet;
	}
	public void setOtsTrainCfgSet(Set<OTSTrainCfg> otsTrainCfgSet) {
		this.otsTrainCfgSet = otsTrainCfgSet;
	}	
	
	public OTSTrainLearningState_enum getLastExamState() {
		return lastExamState;
	}
	public void setLastExamState(OTSTrainLearningState_enum lastExamState) {
		this.lastExamState = lastExamState;
	}
	/*
	 *判断是否包含特定的工况或故障
	 * */
	public OTSTrainCfg  hasOTSTrainBase(OTSTrainBase base) {
		OTSTrainCfg otsCfg=null;
		Set<OTSTrainCfg> cfgSet = this.getOtsTrainCfgSet();
		if(cfgSet == null) {
			return null;
		}
		for(OTSTrainCfg cfg : cfgSet) {
			if(cfg.getOtsTrainBase().equals(base)) {
				otsCfg=cfg;
				break;
			}
		}
		return otsCfg;
	}

	
}
