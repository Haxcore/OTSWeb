package com.supcon.trainWeb.Entity;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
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

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.trainWeb.Entity.enumClass.Difficult;

 

@Entity 
@Table
public class SelectItem {
	@Override
	public int hashCode() {//注意，这里重写与否决定于结果
	   
		return getId().hashCode();
	}
 
 
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false; 
		SelectItem other = (SelectItem) obj;
		 return	 (getId().equals(other.getId())); 
	}
	
	public SelectItem()
	{
		setId(UUID.randomUUID().toString());
		picked = false;
	}
	
	public String getId() {
		return id;
	}


	public void setId(String id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}


	public void setTitle(String title) {
		this.title = title;
	}

	public String getItemNo() {
		return itemNo;
	}


	public void setItemNo(String itemNo) {
		this.itemNo = itemNo;
	}

	@Version
	private int version; 
	  
	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private String id;
	
	@Column(name="itemNo")
	private String itemNo;
	
 
	@Column(name="titleex")
	@Lob
	private String title;

	@Column
	private boolean picked; //标准答案

	public boolean isPicked() {
		return picked;
	}

	public int getVersion() {
		return version;
	}


	public void setVersion(int version) {
		this.version = version;
	}
	public void setPicked(boolean picked) {
		this.picked = picked;
	}
	public boolean getPicked() {
		return picked;
	}
	@ManyToOne(  fetch = FetchType.LAZY)
	@JoinColumn(name="SelectQuestion")
	private SelectQuestion question;
	
	public SelectQuestion getQuestion() {
		return question;
	}

	public void setQuestion(SelectQuestion question) {
		this.question = question;
	}
	
	public SelectItem clone() {
		SelectItem selectItem= new SelectItem();
		selectItem.setId(this.getId());
		selectItem.setItemNo(this.getItemNo());
		selectItem.setTitle(this.getTitle());
		selectItem.setPicked(this.getPicked());
		selectItem.setQuestion(this.getQuestion());	
		return selectItem;
	}
	
	public JSONObject getJsonData() {
		
		JSONObject ret =   new JSONObject();
		ret.put("id", this.getId());
		return ret;
	}
	
	
}
