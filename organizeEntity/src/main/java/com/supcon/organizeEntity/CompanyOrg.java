package com.supcon.organizeEntity;

import java.sql.Date;
import java.util.HashSet;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Cascade;

/*
 * 人事档案中人员所属的公司类
 */
@Entity 
@Table
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
public class CompanyOrg  extends Department{
	
	public static String RootId="comORGRoot";
	
	public CompanyOrg(){
		setSaasApplications(new HashSet<SaasApplication>());
	}
	
	//授权数
	@Column
	private	Integer authorize;

//	//saass化专用属性，到期时间
//	@Column
//	private	String validTime;

	//saass化专用属性，未使用数量
	@Column
	private	String num;

	//saass化专用属性，管理员名称
	@Column
	private	String adminName;
	
	@OneToMany(fetch = FetchType.LAZY, targetEntity=SaasApplication.class)
	@JoinColumn(name="company_id") 
	@Cascade(value=org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private Set<SaasApplication>  saasApplications;

	//saass化专用属性，管理员手机号
	@Column
	private	String mobile;
	
	public Integer getAuthorize() {
		return authorize;
	}
	public void setAuthorize(Integer authorize) {
		this.authorize = authorize;
	}
//	public String getValidTime() {
//		return validTime;
//	}
//	public void setValidTime(String validTime) {
//		this.validTime = validTime;
//	}
	public String getNum() {
		return num;
	}
	public void setNum(String num) {
		this.num = num;
	}
	public String getAdminName() {
		return adminName;
	}
	public void setAdminName(String adminName) {
		this.adminName = adminName;
	}
	public String getMobile() {
		return mobile;
	}
	public void setMobile(String mobile) {
		this.mobile = mobile;
	}
	public Set<SaasApplication> getSaasApplications() {
		return saasApplications;
	}
	public void setSaasApplications(Set<SaasApplication> saasApplications) {
		this.saasApplications = saasApplications;
	}
	@Override
	public Set<String> getValidSaasApplications() {
		Set<String> sets =new HashSet<String>(); 
		if(getSaasApplications() != null) {
			for(SaasApplication application : getSaasApplications()) {
				if(application.valid()) {
					sets.add(application.getCode()); 
				}
			}
		}
		return sets;
	}
}
