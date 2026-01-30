package com.supcon.organizeEntity.mainDataSync.SAAS;

import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;

import com.supcon.commonResource.CommonHelper;
import com.supcon.organizeEntity.CompanyOrg;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.SaasApplication;
import com.supcon.organizeEntity.mainDataSync.MainDataOrganizeInterface;

public class WsSaasCompany implements MainDataOrganizeInterface{

	private String entName;//企业名称
	private String entCode;//统一社会信用代码
	private Integer authorize;//授权数
	private String validTime;//到期时间
	private String num;//未使用数量
	private String adminName;//管理员名称
	private String mobile;//管理员手机号 
	private String appCode;//应用编码
	 
	public String getEntName() {
		return entName;
	}
	public void setEntName(String entName) {
		this.entName = entName;
	}
	public String getEntCode() {
		return entCode;
	}
	public void setEntCode(String entCode) {
		this.entCode = entCode;
	}
	public Integer getAuthorize() {
		return authorize;
	}
	public void setAuthorize(Integer authorize) {
		this.authorize = authorize;
	}
	public String getValidTime() {
		return validTime;
	}
	public void setValidTime(String validTime) {
		this.validTime = validTime;
	}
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
	public Department createDepartment(Department dep) {

		CompanyOrg companyOrg = (CompanyOrg) dep;
		
		if(companyOrg == null) {
			companyOrg = new CompanyOrg();
		}

//		companyOrg.setCode(null);
		companyOrg.setName(this.getName());
		companyOrg.setCompanyCertCode(this.getEntCode());
		companyOrg.setAuthorize(this.getAuthorize());

		companyOrg.setNum(this.getNum());
		companyOrg.setAdminName(this.getAdminName());
		companyOrg.setMobile(this.getMobile());	

		return companyOrg;
	}
	@Override
	public String getName() {

		return this.entName;
	}
	@Override
	public String getCode() {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public String getFatherCode() {
		// TODO Auto-generated method stub
		return null;
	}
	public String getAppCode() {
		return appCode;
	}
	public void setAppCode(String appCode) {
		this.appCode = appCode;
	}
	
	
	 
}
