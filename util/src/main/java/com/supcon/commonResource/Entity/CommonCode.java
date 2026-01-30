package com.supcon.commonResource.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Stack;
import java.util.UUID;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
 

 

 
/*
 * 公共编号类
 * */
@Entity 
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name="ComonCode")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
public class CommonCode {
	 
	public CommonCode()
	{
		setId(UUID.randomUUID().toString());
	}
	
	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private String id;
	

	@Version
	private int version; 

	public int getVersion() {
		return version;
	}
	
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
 
 
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
	 
		CommonCode other = (CommonCode) obj;
		return (id.equals(other.getId()));
		 
	}
	
	@Column
	private String name;
	
	@Column(name = "codeTypeEx")
	private  SystemCodeType_Enum codeType;
	
	@Column
	private String prefix;
	
	@Column
	private String suffix;
	
	//编码格式
	@Column
	private String fomartExpress;
	
	@Lob
	private String remark;
	
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public SystemCodeType_Enum getCodeType() {
		return codeType;
	}

	public void setCodeType(SystemCodeType_Enum codeType) {
		this.codeType = codeType;
	}

	public String getPrefix() {
		return prefix;
	}

	public void setPrefix(String prefix) {
		this.prefix = prefix;
	}

	public String getSuffix() {
		return suffix;
	}

	public void setSuffix(String suffix) {
		this.suffix = suffix;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getFomartExpress() {
		return fomartExpress;
	}

	public void setFomartExpress(String fomartExpress) {
		this.fomartExpress = fomartExpress;
	}
	
	
	
	
}
