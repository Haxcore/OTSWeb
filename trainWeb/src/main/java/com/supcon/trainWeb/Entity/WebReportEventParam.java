package com.supcon.trainWeb.Entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;
import javax.persistence.Lob;
import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSONObject;
@Table
@Entity
public class WebReportEventParam {
	@Column
	private WebReportEvent event;
	@Column(name="param")
	//@Lob
	private String param;

	public String getId() {
		return id; 
	}
	 
	public void setId(String id) {
		this.id = id;
	}
	@Id
	@Column(name="id")
	 
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	@Override
	public int hashCode() {//注意，这里重写与否决定于结果
	   
		return id.hashCode();
	}
	public void setVersion(int version) {
		this.version = version;
	}
	@Version
	private int version; 

	public int getVersion() {
		return version;
	}
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
	 
		ExamReportItem other = (ExamReportItem) obj;
		 return	 (id.equals(other.getId()));
		 
	}
	public WebReportEventParam( )
	{ 
	}
	public WebReportEventParam(WebReportEvent e, String param)
	{
		this.setEvent(e);
		this.setParam(param);
	}
	public String getParam() {
		return param;
	}
	public void setParam(String param) {
		this.param = param;
	}
	public WebReportEvent getEvent() {
		return event;
	}
	public void setEvent(WebReportEvent event) {
		this.event = event;
	}
}
