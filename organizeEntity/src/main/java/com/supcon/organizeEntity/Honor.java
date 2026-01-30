package com.supcon.organizeEntity;

import java.sql.Timestamp;

import javax.persistence.CascadeType;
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

import com.supcon.commonResource.Entity.DataDictionaryItem;

//荣誉信息类
@Entity 
@Table
public class Honor {
	
	@Id
	@Column(name = "id")
	@GeneratedValue(generator = "uuid")
	@GenericGenerator(name = "uuid", strategy = "uuid")
	private String id;//ID
	
	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="Owner_ID") 
    private Employee owner;//荣誉人
	
	@Column
	private String honerName;//获奖名称
	
	@Column
	private Timestamp honerTime;//获奖时间
		
	@Column
	private String honerLevel;//获奖级次
	
	@Column
	private String issuer;//颁发单位
	
	@Column
	private String cefNumber;//文号
	
	@Column
	private Timestamp honorYear;//获奖年度
	

	@ManyToOne(cascade=CascadeType.DETACH, fetch = FetchType.LAZY)//删除时撤销所有的外键关联  fetch = FetchType.LAZY
    @JoinColumn(name="honorCef",nullable=true)
	private EmployeeCef honorCef;//荣誉证书附件
	
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="honerLevelDicItem") 
    private DataDictionaryItem honerLevelDicItem;//获奖级次字典项
	
	
	public Employee getOwner() {
		return owner;
	}

	public void setOwner(Employee owner) {
		this.owner = owner;
	}

	public String getHonerName() {
		return honerName;
	}

	public void setHonerName(String honerName) {
		this.honerName = honerName;
	}

	public Timestamp getHonerTime() {
		return honerTime;
	}

	public void setHonerTime(Timestamp honerTime) {
		this.honerTime = honerTime;
	}

	public String getHonerLevel() {
		return honerLevel;
	}

	public void setHonerLevel(String honerLevel) {
		this.honerLevel = honerLevel;
	}
	
	

	public String getIssuer() {
		return issuer;
	}

	public DataDictionaryItem getHonerLevelDicItem() {
		return honerLevelDicItem;
	}

	public void setHonerLevelDicItem(DataDictionaryItem honerLevelDicItem) {
		this.honerLevelDicItem = honerLevelDicItem;
	}

	public void setIssuer(String issuer) {
		this.issuer = issuer;
	}

	public String getCefNumber() {
		return cefNumber;
	}

	public void setCefNumber(String cefNumber) {
		this.cefNumber = cefNumber;
	}

	public Timestamp getHonorYear() {
		return honorYear;
	}

	public void setHonorYear(Timestamp honorYear) {
		this.honorYear = honorYear;
	}

	public EmployeeCef getHonorCef() {
		return honorCef;
	}

	public void setHonorCef(EmployeeCef honorCef) {
		this.honorCef = honorCef;
	}


	
	@Column(name="code")
	private String code;
	
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	
	@Override
	public int hashCode() {//注意，这里重写与否决定于结果
	   
		return this.getId().hashCode();
	}
  
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
	 
		Honor other = (Honor) obj;
		 return	 (id.equals(other.getId()));
		 
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}
	
	@Version
	private int version;
	
	public int getVersion() {
		return version;
	}

	public void setVersion(int version) {
		this.version = version;
	}
	
}
