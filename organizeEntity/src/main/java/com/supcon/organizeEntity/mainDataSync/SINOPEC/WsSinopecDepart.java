package com.supcon.organizeEntity.mainDataSync.SINOPEC;

import java.util.Date;

import org.jivesoftware.smack.util.StringUtils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.mainDataSync.MainDataOrganizeInterface;

public class WsSinopecDepart implements MainDataOrganizeInterface{

	private String ou;//组织编号
	private String cn;//组织名称
	private String spOuType;//组织类别 0:HR 机构、1 非 HR 机构
	private String spOrgNamePath;//组织名称全路径
	private String spOrgCodePath;//组织编码全路径
	private String spSupervisoryDepartment;//组织上级编码
	private String spPublicCompany;//所属公司编码
	private String spOrgLevel;//组织层级
	private String spEntryStatus;//组织状态
	private String spOrgNumber;//组织机构编码
	private String spAllowShow;//是否显示	

	private String spfullname;//组织全名
	private String spManagerNumber;//组织领导编号
	private String spOrder;//组织排序号
	private String spReportingdepartment;//上级业务组织编码
	private String businessCategory;//单位业务类别
	private String postalCode;//单位邮编
	private String postalAddress;//单位地址
	private String spOrgLevelNumber;//部门级别编码
	private String spIsleaf;//
	private String spparents;//上级节点



	public String getOu() {
		return ou;
	}
	public void setOu(String ou) {
		this.ou = ou;
	}
	public String getCn() {
		return cn;
	}
	public void setCn(String cn) {
		this.cn = cn;
	}
	public String getSpfullname() {
		return spfullname;
	}
	public void setSpfullname(String spfullname) {
		this.spfullname = spfullname;
	}
	public String getSpOuType() {
		return spOuType;
	}
	public void setSpOuType(String spOuType) {
		this.spOuType = spOuType;
	}
	public String getSpOrgLevel() {
		return spOrgLevel;
	}
	public void setSpOrgLevel(String spOrgLevel) {
		this.spOrgLevel = spOrgLevel;
	}
	public String getSpOrgNamePath() {
		return spOrgNamePath;
	}
	public void setSpOrgNamePath(String spOrgNamePath) {
		this.spOrgNamePath = spOrgNamePath;
	}
	public String getSpOrgCodePath() {
		return spOrgCodePath;
	}
	public void setSpOrgCodePath(String spOrgCodePath) {
		this.spOrgCodePath = spOrgCodePath;
	}
	public String getSpSupervisoryDepartment() {
		return spSupervisoryDepartment;
	}
	public void setSpSupervisoryDepartment(String spSupervisoryDepartment) {
		this.spSupervisoryDepartment = spSupervisoryDepartment;
	}
	public String getSpEntryStatus() {
		return spEntryStatus;
	}
	public void setSpEntryStatus(String spEntryStatus) {
		this.spEntryStatus = spEntryStatus;
	}
	public String getBusinessCategory() {
		return businessCategory;
	}
	public void setBusinessCategory(String businessCategory) {
		this.businessCategory = businessCategory;
	}
	public String getPostalCode() {
		return postalCode;
	}
	public void setPostalCode(String postalCode) {
		this.postalCode = postalCode;
	}
	public String getSpOrgLevelNumber() {
		return spOrgLevelNumber;
	}
	public void setSpOrgLevelNumber(String spOrgLevelNumber) {
		this.spOrgLevelNumber = spOrgLevelNumber;
	}
	public String getPostalAddress() {
		return postalAddress;
	}
	public void setPostalAddress(String postalAddress) {
		this.postalAddress = postalAddress;
	}
	public String getSpIsleaf() {
		return spIsleaf;
	}
	public void setSpIsleaf(String spIsleaf) {
		this.spIsleaf = spIsleaf;
	}
	public String getSpparents() {
		return spparents;
	}
	public void setSpparents(String spparents) {
		this.spparents = spparents;
	}
	public String getSpPublicCompany() {
		return spPublicCompany;
	}
	public void setSpPublicCompany(String spPublicCompany) {
		this.spPublicCompany = spPublicCompany;
	}
	public String getSpOrgNumber() {
		return spOrgNumber;
	}
	public void setSpOrgNumber(String spOrgNumber) {
		this.spOrgNumber = spOrgNumber;
	}
	public String getSpManagerNumber() {
		return spManagerNumber;
	}
	public void setSpManagerNumber(String spManagerNumber) {
		this.spManagerNumber = spManagerNumber;
	}
	public String getSpOrder() {
		return spOrder;
	}
	public void setSpOrder(String spOrder) {
		this.spOrder = spOrder;
	}
	public String getSpReportingdepartment() {
		return spReportingdepartment;
	}
	public void setSpReportingdepartment(String spReportingdepartment) {
		this.spReportingdepartment = spReportingdepartment;
	}
	public String getSpAllowShow() {
		return spAllowShow;
	}
	public void setSpAllowShow(String spAllowShow) {
		this.spAllowShow = spAllowShow;
	}
	public Department createDepartment(Department de) {

		if(de==null) {

			de=new Department();
		}

		de.setCode(this.getCode());

		de.setName(this.getName());

		return de;
	}
	@Override
	public String getName() {

		return this.cn;
	}
	@Override
	public String getFatherCode() {

		return this.spSupervisoryDepartment;
	}
	@Override
	public String getCode() {
		return this.ou;
	}
	
	public JSONArray geAllParentDepArr() {
		JSONArray arr= new JSONArray();
		String[] codeArr = this.getSpOrgCodePath()!= null ? this.getSpOrgCodePath().split("/") : new String[] {};
		String[] nameArr = this.getSpOrgNamePath()!= null ? this.getSpOrgNamePath().split("/") : new String[] {};

		if(codeArr.length == nameArr.length && codeArr.length >0) {
			for(int i = 0 ;i< codeArr.length -1; i++) {
				if(StringUtils.isEmpty(codeArr[i])) {
					continue;
				}
				JSONObject msg = new JSONObject();
				msg.put("code", codeArr[i]);
				msg.put("name", nameArr[i]);
				arr.add(msg);
			}
		}
		
		return arr;
	}


}
