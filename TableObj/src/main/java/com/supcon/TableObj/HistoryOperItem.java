package com.supcon.TableObj;

import java.sql.Time;
import java.sql.Timestamp;
import java.util.UUID;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.annotations.GenericGenerator;
import com.supcon.commonResource.CommonHelper;

 

@Entity
@Table
public class HistoryOperItem {
	public HistoryOperItem()
    {
		 
        setResortTime(CommonHelper.getNew());
        setDealTime(CommonHelper.getNew());
        setResortTime(CommonHelper.getNew());
    }
	
	@Id
	@Column(name="id")
	 
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	 
	
	@Version
    public   int version;
	@Column
	private   Timestamp dealTime ; //处理时间
	@Column
	private   Timestamp resortTime ;//滞留时间
	@Column
	private   TableOperType tableNeedType; //处理类型1:审批任务， 2：知会任务 3：委托任务
	@Column
    public   String operType;//待处理的操作
	@Column(name="dealDescex")
	@Lob
	private   String dealDes ;//处理描述
   
	@Column
	private   String dealResult ;//处理的操作
	
	@Column
	private   String dealEmployeeID ; //处理人
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ownertable", nullable = true)
	private   TableBasic table;


    @Override
    public  boolean equals(Object obj)
    {
    	if (this == obj)
			return true;
		if (obj == null)
			return false; 
		HistoryOperItem other = (HistoryOperItem) obj;
		return (getId().equals(other.getId())); 
    }

    @Override
    public   int hashCode()
    {
        return getId().hashCode();
    }

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Timestamp getDealTime() {
		return dealTime;
	}

	public void setDealTime(Timestamp dealTime) {
		this.dealTime = dealTime;
	}

	public Timestamp getResortTime() {
		return resortTime;
	}

	public void setResortTime(Timestamp resortTime) {
		this.resortTime = resortTime;
	}

	public TableOperType getTableNeedType() {
		return tableNeedType;
	}

	public void setTableNeedType(TableOperType tableNeedType) {
		this.tableNeedType = tableNeedType;
	}

	public String getDealDes() {
		return dealDes;
	}

	public void setDealDes(String dealDes) {
		this.dealDes = dealDes;
	}

	public String getDealResult() {
		return dealResult;
	}

	public void setDealResult(String dealResult) {
		this.dealResult = dealResult;
	}

	public String getDealEmployeeID() {
		return dealEmployeeID;
	}

	public void setDealEmployeeID(String dealEmployeeID) {
		this.dealEmployeeID = dealEmployeeID;
	}

	public TableBasic getTable() {
		return table;
	}

	public void setTable(TableBasic table) {
		this.table = table;
	}
     

}
