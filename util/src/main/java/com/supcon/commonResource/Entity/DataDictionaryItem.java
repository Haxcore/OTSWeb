package com.supcon.commonResource.Entity;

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
@Entity 
@Table
public class DataDictionaryItem {
	public DataDictionaryItem() {
		setId(UUID.randomUUID().toString());
		setSystemItem(false);
		setBeenDeleted(false);
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	@Id
	@Column(name = "id")
	@GeneratedValue(generator = "paymentableGenerator")
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private String id;

	@ManyToOne( fetch = FetchType.LAZY)
	@JoinColumn(name = "Owner" )
	public DataDictionaryClass oParent;
	public DataDictionaryClass getoParent() {
		return oParent;
	}

	public void setoParent(DataDictionaryClass oParent) {
		this.oParent = oParent;
	}

	@Version
	public int version;
	@Column
	private String name;
	
	@Column
	private String code;

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	@Column
	private boolean isSystemItem;// 系统内置项
	
	
	public boolean isSystemItem() {
		return isSystemItem;
	}

	public void setSystemItem(boolean isSystemItem) {
		this.isSystemItem = isSystemItem;
	}

	@Column(name="strDescEx")
	@Lob
	private String strDesc;// 字典描述

	public String getStrDesc() {
		return strDesc;
	}

	public void setStrDesc(String strDesc) {
		this.strDesc = strDesc;
	}
	
	@Column
	private boolean beenDeleted;// 系统内置项是否删除标志
	
	public boolean isBeenDeleted() {
		return beenDeleted;
	}

	public void setBeenDeleted(boolean beenDeleted) {
		this.beenDeleted = beenDeleted;
	}

	@Override
	public int hashCode() {// 注意，这里重写与否决定于结果

		return id.hashCode();
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;

		DataDictionaryItem other = (DataDictionaryItem) obj;
		return (id.equals(other.getId()));

	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

}
