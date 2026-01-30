package com.supcon.trainPano.Entity;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.trainWeb.Entity.PanoNode;
import com.supcon.trainWeb.Entity.PanoramicTrain;

/**
 * 现场站报警配置项
 */
@Entity
@Table
public class PanoAlarm{
	
	public PanoAlarm() {
		super();
	}

	@Id
	@Column(name="id")
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	
	@Column
	private String panoid;
	@Column(name="hight3",nullable = true)
	private Double hhh;
	@Column(name="hight2",nullable = true)
	private Double hh;
	@Column(name="hight1",nullable = true)
	private Double h;
	@Column(name="low1",nullable = true)
	private Double l;
	@Column(name="low2",nullable = true)
	private Double ll;
	@Column(name="low3",nullable = true)
	private Double lll;
	@Column
	private String device;
	@Column
	private String tag;
	@Column(name="valueon")
	private Boolean on;
	@Column(name="valueoff")
	private Boolean off;
	@Column(name="valueType")
	private String type;
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public Double getHhh() {
		return hhh;
	}
	public void setHhh(Double hhh) {
		this.hhh = hhh;
	}
	public Double getHh() {
		return hh;
	}
	public void setHh(Double hh) {
		this.hh = hh;
	}
	public Double getH() {
		return h;
	}
	public void setH(Double h) {
		this.h = h;
	}
	public Double getL() {
		return l;
	}
	public void setL(Double l) {
		this.l = l;
	}
	public Double getLl() {
		return ll;
	}
	public void setLl(Double ll) {
		this.ll = ll;
	}
	public Double getLll() {
		return lll;
	}
	public void setLll(Double lll) {
		this.lll = lll;
	}
	public String getDevice() {
		return device;
	}
	public void setDevice(String device) {
		this.device = device;
	}
	public String getTag() {
		return tag;
	}
	public void setTag(String tag) {
		this.tag = tag;
	}

	public String getPanoid() {
		return panoid;
	}
	public void setPanoid(String panoid) {
		this.panoid = panoid;
	}
	public Boolean getOn() {
		return on;
	}
	public void setOn(Boolean on) {
		this.on = on;
	}
	public Boolean getOff() {
		return off;
	}
	public void setOff(Boolean off) {
		this.off = off;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	
}
