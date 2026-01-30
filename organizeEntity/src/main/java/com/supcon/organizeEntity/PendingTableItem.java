package com.supcon.organizeEntity;

import com.supcon.TableObj.TableBasic;
import com.supcon.TableObj.TableOperType;
import com.supcon.commonResource.Time;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Version;
import java.sql.Timestamp;

@Entity
@Table
public class PendingTableItem {

	public PendingTableItem() {

		 

		setAchieveTime(Time.initTime);
	}

	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name = "refTable", nullable = true)
	private TableBasic table;
	
	@Column
	private Timestamp achieveTime; // 到达时间

	@Id
	@Column(name="id")
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	
	@Version
	private int version;

	@Column
	private String pendingOperType; // 待处理的工作流活动名称
	
	@Column
	private TableOperType tableNeedType; // 待办类型

	@ManyToOne(fetch = FetchType.LAZY )
	@JoinColumn(name = "pendingEmployee", nullable = true)
	private Employee pendingEmployee;

	@Override
	public int hashCode() {// 注意，这里重写与否决定于结果

		return getId().hashCode();
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;

		PendingTableItem other = (PendingTableItem) obj;
		return (getId().equals(other.getId()));

	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getPendingOperType() {
		return pendingOperType;
	}

	public void setPendingOperType(String pendingOperType) {
		this.pendingOperType = pendingOperType;
	}

	public TableOperType getTableNeedType() {
		return tableNeedType;
	}

	public void setTableNeedType(TableOperType tableNeedType) {
		this.tableNeedType = tableNeedType;
	}

	public Employee getPendingEmployee() {
		return pendingEmployee;
	}

	public void setPendingEmployee(Employee pendingEmployee) {
		this.pendingEmployee = pendingEmployee;
	}

	public TableBasic getTable() {
		return table;
	}

	public void setTable(TableBasic table) {
		this.table = table;
	}

	public Timestamp getAchieveTime() {
		return achieveTime;
	}

	public void setAchieveTime(Timestamp achieveTime) {
		this.achieveTime = achieveTime;
	}

	public int getVersion() {
		return version;
	}

	public void setVersion(int version) {
		this.version = version;
	}
}
