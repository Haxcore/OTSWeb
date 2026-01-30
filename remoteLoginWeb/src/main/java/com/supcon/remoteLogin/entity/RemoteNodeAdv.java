package com.supcon.remoteLogin.entity;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.annotations.GenericGenerator;

/**
 * 云培训节点高级设置
 * */ 

@Entity 
@Table(name="RemoteNodeAdv")
public class RemoteNodeAdv {

	public static String nodeSttingId="RemoteNodeAdvSetting";

	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private String id;
	
	//是否启用云培训在线检测功能
	@Column(nullable = true)
	private Boolean openOnlineCheck;
	
	//最大空闲状态的提醒时间
	@Column(nullable = true)
	private Double maxReminderTime;
	
	//最大提醒无响应时间
	@Column(nullable = true)
	private Double maxNoResponseTime;
		
	public String getId() {
		return id; 
	}
	 
	public void setId(String id) {
		this.id = id;
	}
	
	public Boolean getOpenOnlineCheck() {
		return openOnlineCheck;
	}

	public void setOpenOnlineCheck(Boolean openOnlineCheck) {
		this.openOnlineCheck = openOnlineCheck;
	}

	public Double getMaxReminderTime() {
		return maxReminderTime;
	}

	public void setMaxReminderTime(Double maxReminderTime) {
		this.maxReminderTime = maxReminderTime;
	}

	public Double getMaxNoResponseTime() {
		return maxNoResponseTime;
	}

	public void setMaxNoResponseTime(Double maxNoResponseTime) {
		this.maxNoResponseTime = maxNoResponseTime;
	}

	@Override
	public int hashCode() {//注意，这里重写与否决定于结果
		return id.hashCode();
	}
 
	@Override
	public boolean equals(Object obj) {
		if (obj == null){
			return false;
		}
		RemoteNodeAdv other = (RemoteNodeAdv) obj;
		return	 (id.equals(other.getId()));
	}
	
	
}
