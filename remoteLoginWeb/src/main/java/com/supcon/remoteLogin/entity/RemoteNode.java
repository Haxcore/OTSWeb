package com.supcon.remoteLogin.entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Version;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


@Entity 
@Table(name="RemoteNode")
public class RemoteNode {

	public RemoteNode() {
		setReserveList(new ArrayList<>());
	}

	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private String id;

	  @Version
	private int version; 
	 @Column(name="nodeType")
	  private int nodeType;
	  
	 
	public int getVersion() {
		return version;
	}
	@Column(name="code")
	private String code;
	
	private Boolean activityState=false;
	
	public Boolean getActivityState() {
		return activityState;
	}

	public void setActivityState(Boolean activityState) {
		this.activityState = activityState;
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
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
	@Column(name="name")
	private String name;

	
	@Lob
	private String url;

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}
	

	@Column(name="remark")
	private String remark;
	
	//虚拟机变成非活跃状态的时间
	@Column(name="timeout")
	private Double timeout;
	
	
	//心跳服务更新时间
	@Column(name="updateTime"  )
	private	Timestamp lastUpdateTime;
	
	
	@Column(name="studentIP"  )
	private	String studentIP;
	
	//是否自动关闭仿真软件
	@Column(name="autoCloseOTS",nullable=false)
	private Boolean autoCloseOTS;

	// 预约记录
	@OneToMany(fetch = FetchType.LAZY)
	@JoinColumn(name = "RemoteNode_id")
	@Cascade(value = org.hibernate.annotations.CascadeType.ALL)
	private List<RemoteNodeReserve> reserveList;

	public Double getTimeout() {
		return timeout != null ? timeout : 0;
	}

	public void setTimeout(Double timeout) {
		this.timeout = timeout;
	}
	
	

	public Timestamp getLastUpdateTime() {
		return lastUpdateTime;
	}

	public void setLastUpdateTime(Timestamp lastUpdateTime) {
		this.lastUpdateTime = lastUpdateTime;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}
	
	public String getStudentIP() {
		return studentIP;
	}

	public void setStudentIP(String studentIP) {
		this.studentIP = studentIP;
	}

	public Boolean getAutoCloseOTS() {
		return autoCloseOTS != null ? autoCloseOTS : false;
	}

	public void setAutoCloseOTS(Boolean autoCloseOTS) {
		this.autoCloseOTS = autoCloseOTS;
	}

	public List<RemoteNodeReserve> getReserveList() {
		return reserveList == null ? new ArrayList<>() : reserveList;
	}

	public void setReserveList(List<RemoteNodeReserve> reserveList) {
		this.reserveList = reserveList;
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
	 
		RemoteNode other = (RemoteNode) obj;
		 return	 (id.equals(other.getId()));
		 
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public int getNodeType() {
		return nodeType;
	}

	public void setNodeType(int nodeType) {
		this.nodeType = nodeType;
	}

	public JSONObject getJSONData() {
		JSONObject jsonObject = new JSONObject();
		jsonObject.put("id", this.getId());
		jsonObject.put("code", this.getCode() != null ? this.getCode() : "");
		jsonObject.put("name", this.getName() != null ? this.getName() : "");
		jsonObject.put("nodeType", this.getNodeType());
		jsonObject.put("studentIP", this.getStudentIP() != null ? this.getStudentIP() : "");
		jsonObject.put("url", this.getUrl() != null ? this.getUrl() : "");
		jsonObject.put("remark", this.getRemark() != null ? this.getRemark() : "");
		jsonObject.put("activityState", this.getActivityState());
		jsonObject.put("timeout", this.getTimeout());
		jsonObject.put("lastUpdateTime", this.getLastUpdateTime() != null ? this.getLastUpdateTime() : "");
		jsonObject.put("autoCloseOTS", this.getAutoCloseOTS());
		JSONArray reserveArray = new JSONArray();
		for (RemoteNodeReserve remoteNodeReserve : this.getReserveList()) {
			JSONObject reserveObject = remoteNodeReserve.getJSONData();
			reserveArray.add(reserveObject);
		}
		jsonObject.put("reserveArray", reserveArray);

		return jsonObject;
	}

	/**
	 * 当前时间是否被对应人员预约
	 * @param employeeId 人员id
	 */
	public boolean reservedByEmployee(String employeeId) {
		if (this.getReserveList().isEmpty()) {
			return false;
		}
		Date currentTime = new Date();
		for (RemoteNodeReserve remoteNodeReserve : this.getReserveList()) {
			if (currentTime.compareTo(remoteNodeReserve.getReserveStartTime()) > 0 &&
				currentTime.compareTo(remoteNodeReserve.getReserveEndTime()) < 0 &&
				employeeId.equals(remoteNodeReserve.getEmployeeId())) {
				return true;
			}
		}

		return false;
	}
	
	
}
