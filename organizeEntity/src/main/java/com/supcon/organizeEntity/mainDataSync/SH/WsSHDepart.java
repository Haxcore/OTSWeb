package com.supcon.organizeEntity.mainDataSync.SH;

import java.util.Date;

import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.mainDataSync.MainDataOrganizeInterface;

public class WsSHDepart implements MainDataOrganizeInterface{

    /**
     * 主数据id
     */
    private String id;
    /**
     * 单位代码
     */
    private String code;
    /**
     * 数据状态
     */
    private String state;
    /**
     * 单位全称
     */
    private String fullname;
    /**
     * 单位简称
     */
    private String shortname;
    /**
     * 英文全称
     */
    private String enfullname;
    /**
     * 英文简称
     */
    private String enshortname;
    /**
     * 单位性质
     */
    private String unittype;
    /**
     * 企业类型
     */
    private String companytype;
    /**
     * 法定代表人
     */
    private String legalrepresentative;
    /**
     * 注册资本
     */
    private String registeredcapital;
    /**
     * 币种
     */
    private String currencytype;
    /**
     * 成立日期
     */
    private Date funddate;
    /**
     * 营业期限至
     */
    private Date duedate;
    /**
     * 统一社会信用代码
     */
    private String uscc;
    /**
     * 工商注册号
     */
    private String bussinessnum;
    /**
     * 税务登记证号
     */
    private String taxnum;
    /**
     * 组织机构代码
     */
    private String orgcodenum;
    /**
     * 国家
     */
    private String country;
    /**
     * 城市
     */
    private String city;
    /**
     * 省份
     */
    private String province;
    /**
     * 地区
     */
    private String area;
    /**
     * 通讯地址
     */
    private String address;
    /**
     * 邮政编码
     */
    private String postcode;
    /**
     * 办公电话号码
     */
    private String telnum;
    /**
     * 办公电话分机号
     */
    private String telbranchnum;
    /**
     * 传真号码
     */
    private String faxnum;
    /**
     * 传真分机号
     */
    private String faxbranchnum;
    /**
     * 电子邮箱
     */
    private String email;
    /**
     * 网址
     */
    private String website;
    /**
     * 备注
     */
    private String remark;
    /**
     * 是否独立核算单元
     */
    private String isindependentaccountingunit;
    /**
     * 是否人事视图
     */
    private String ishrview;
    /**
     * 是否财务视图
     */
    private String isfinancialview;
    /**
     * 是否股权关系视图
     */
    private String isownershipview;
    /**
     * 人事隶属上级单位ID
     */
    private String upperhrunitid;
    /**
     * 人事隶属上级单位名称
     */
    private String upperhrunitname;
    /**
     * 财务隶属上级单位ID
     */
    private String upperfinancialunitid;
    /**
     * 财务隶属上级单位名称
     */
    private String upperfinancialunitname;
    /**
     * 人事单位层级
     */
    private String admunitlevel;
    /**
     * 财务单位层级
     */
    private String financialunitlevel;
    /**
     * 普通单位层级
     */
    private String remark5;
    
    private String upperadmunitcode;
    
    public String getUpperadmunitcode() {
        return upperadmunitcode;
    }
    public void setUpperadmunitcode(String upperadmunitcode) {
        this.upperadmunitcode = upperadmunitcode;
    }
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getCode() {
        return code;
    }
    public void setCode(String code) {
        this.code = code;
    }
    public String getState() {
        return state;
    }
    public void setState(String state) {
        this.state = state;
    }
    public String getFullname() {
        return fullname;
    }
    public void setFullname(String fullname) {
        this.fullname = fullname;
    }
    public String getShortname() {
        return shortname;
    }
    public void setShortname(String shortname) {
        this.shortname = shortname;
    }
    public String getEnfullname() {
        return enfullname;
    }
    public void setEnfullname(String enfullname) {
        this.enfullname = enfullname;
    }
    public String getEnshortname() {
        return enshortname;
    }
    public void setEnshortname(String enshortname) {
        this.enshortname = enshortname;
    }
    public String getUnittype() {
        return unittype;
    }
    public void setUnittype(String unittype) {
        this.unittype = unittype;
    }
    public String getCompanytype() {
        return companytype;
    }
    public void setCompanytype(String companytype) {
        this.companytype = companytype;
    }
    public String getLegalrepresentative() {
        return legalrepresentative;
    }
    public void setLegalrepresentative(String legalrepresentative) {
        this.legalrepresentative = legalrepresentative;
    }
    public String getRegisteredcapital() {
        return registeredcapital;
    }
    public void setRegisteredcapital(String registeredcapital) {
        this.registeredcapital = registeredcapital;
    }
    public String getCurrencytype() {
        return currencytype;
    }
    public void setCurrencytype(String currencytype) {
        this.currencytype = currencytype;
    }
    public Date getFunddate() {
        return funddate;
    }
    public void setFunddate(Date funddate) {
        this.funddate = funddate;
    }
    public Date getDuedate() {
        return duedate;
    }
    public void setDuedate(Date duedate) {
        this.duedate = duedate;
    }
    public String getUscc() {
        return uscc;
    }
    public void setUscc(String uscc) {
        this.uscc = uscc;
    }
    public String getBussinessnum() {
        return bussinessnum;
    }
    public void setBussinessnum(String bussinessnum) {
        this.bussinessnum = bussinessnum;
    }
    public String getTaxnum() {
        return taxnum;
    }
    public void setTaxnum(String taxnum) {
        this.taxnum = taxnum;
    }
    public String getOrgcodenum() {
        return orgcodenum;
    }
    public void setOrgcodenum(String orgcodenum) {
        this.orgcodenum = orgcodenum;
    }
    public String getCountry() {
        return country;
    }
    public void setCountry(String country) {
        this.country = country;
    }
    public String getCity() {
        return city;
    }
    public void setCity(String city) {
        this.city = city;
    }
    public String getProvince() {
        return province;
    }
    public void setProvince(String province) {
        this.province = province;
    }
    public String getArea() {
        return area;
    }
    public void setArea(String area) {
        this.area = area;
    }
    public String getAddress() {
        return address;
    }
    public void setAddress(String address) {
        this.address = address;
    }
    public String getPostcode() {
        return postcode;
    }
    public void setPostcode(String postcode) {
        this.postcode = postcode;
    }
    public String getTelnum() {
        return telnum;
    }
    public void setTelnum(String telnum) {
        this.telnum = telnum;
    }
    public String getTelbranchnum() {
        return telbranchnum;
    }
    public void setTelbranchnum(String telbranchnum) {
        this.telbranchnum = telbranchnum;
    }
    public String getFaxnum() {
        return faxnum;
    }
    public void setFaxnum(String faxnum) {
        this.faxnum = faxnum;
    }
    public String getFaxbranchnum() {
        return faxbranchnum;
    }
    public void setFaxbranchnum(String faxbranchnum) {
        this.faxbranchnum = faxbranchnum;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getWebsite() {
        return website;
    }
    public void setWebsite(String website) {
        this.website = website;
    }
    public String getRemark() {
        return remark;
    }
    public void setRemark(String remark) {
        this.remark = remark;
    }
    public String getIsindependentaccountingunit() {
        return isindependentaccountingunit;
    }
    public void setIsindependentaccountingunit(String isindependentaccountingunit) {
        this.isindependentaccountingunit = isindependentaccountingunit;
    }
    public String getIshrview() {
        return ishrview;
    }
    public void setIshrview(String ishrview) {
        this.ishrview = ishrview;
    }
    public String getIsfinancialview() {
        return isfinancialview;
    }
    public void setIsfinancialview(String isfinancialview) {
        this.isfinancialview = isfinancialview;
    }
    public String getIsownershipview() {
        return isownershipview;
    }
    public void setIsownershipview(String isownershipview) {
        this.isownershipview = isownershipview;
    }
    public String getUpperhrunitid() {
        return upperhrunitid;
    }
    public void setUpperhrunitid(String upperhrunitid) {
        this.upperhrunitid = upperhrunitid;
    }
    public String getUpperhrunitname() {
        return upperhrunitname;
    }
    public void setUpperhrunitname(String upperhrunitname) {
        this.upperhrunitname = upperhrunitname;
    }
    public String getUpperfinancialunitid() {
        return upperfinancialunitid;
    }
    public void setUpperfinancialunitid(String upperfinancialunitid) {
        this.upperfinancialunitid = upperfinancialunitid;
    }
    public String getUpperfinancialunitname() {
        return upperfinancialunitname;
    }
    public void setUpperfinancialunitname(String upperfinancialunitname) {
        this.upperfinancialunitname = upperfinancialunitname;
    }
    public String getAdmunitlevel() {
        return admunitlevel;
    }
    public void setAdmunitlevel(String admunitlevel) {
        this.admunitlevel = admunitlevel;
    }
    public String getFinancialunitlevel() {
        return financialunitlevel;
    }
    public void setFinancialunitlevel(String financialunitlevel) {
        this.financialunitlevel = financialunitlevel;
    }
    public String getRemark5() {
        return remark5;
    }
    public void setRemark5(String remark5) {
        this.remark5 = remark5;
    }
    public Department createDepartment(Department de) {
        
        if(de==null) {
            
            de=new Department();
        }
        
        de.setCode(this.getCode());
        
        de.setName(this.getShortname());
        
        return de;
    }
	@Override
	public String getName() {
		
		return this.fullname;
	}
	@Override
	public String getFatherCode() {
		
		return this.upperadmunitcode;
	}
    
    
}
