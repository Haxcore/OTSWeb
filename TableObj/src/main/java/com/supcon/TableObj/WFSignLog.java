package com.supcon.TableObj;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.annotations.GenericGenerator;

import com.supcon.commonResource.CommonHelper;

@Entity
@Table
public class WFSignLog {
	@Id
	@Column(name = "id")

	@GeneratedValue(generator = "uuid")
	@GenericGenerator(name = "uuid", strategy = "uuid")
	private String id;

	@Version
	private int version;

	public int getVersion() {
		return version;
	}

	public WFSignLog() {
		this.setSigntime(CommonHelper.getNew());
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

	public String getActionNodeTitle() {
		return actionNodeTitle;
	}

	public void setActionNodeTitle(String actionNodeTitle) {
		this.actionNodeTitle = actionNodeTitle;
	}

	public String getSignEmployeeId() {
		return signEmployeeId;
	}

	public void setSignEmployeeId(String signEmployeeId) {
		this.signEmployeeId = signEmployeeId;
	}

	public String getSignUrl() {
		return signUrl;
	}

	public void setSignUrl(String signUrl) {
		this.signUrl = signUrl;
	}

	public Timestamp getSigntime() {
		return signtime;
	}

	public void setSigntime(Timestamp signtime) {
		this.signtime = signtime;
	}
	
	

	public String getDealResult() {
		return dealResult;
	}

	public void setDealResult(String dealResult) {
		this.dealResult = dealResult;
	}




	@Column
	private Timestamp signtime;
	@Column
	private String actionNodeTitle;
	@Column
	private String signEmployeeId;
	@Column
	private String signUrl;
	@Column
	private   String dealResult ;//处理的操作

}
