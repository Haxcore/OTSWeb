package com.supcon.trainWeb.Entity;

import java.io.File;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.Date;
import java.util.UUID;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.util.DistributionBaseMgr;

/**
 * 记录培训节点下人员的答题情况
 * @author chenzhuo
 * @date 2023年4月25日
 *
 */
@Entity
@Table
public class PanoNodeEmployeeState  {
	
	public PanoNodeEmployeeState() {
		setId(UUID.randomUUID().toString());
	}

	// 信息点id
	@Id
	@Column(name="id")
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
		
	
	//关联实训id
	@Column
	private String panoTrainId;
	
	//关联节点id
	@Column
	private String panoNodeId;
	
	//关联的人员id
	@Column
	private String employeeId;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getPanoTrainId() {
		return panoTrainId;
	}

	public void setPanoTrainId(String panoTrainId) {
		this.panoTrainId = panoTrainId;
	}

	public String getEmployeeId() {
		return employeeId;
	}

	public void setEmployeeId(String employeeId) {
		this.employeeId = employeeId;
	}
	
	
}
