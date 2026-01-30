package com.supcon.organizeEntity.mainDataSync.SINOPEC;

import java.sql.Date;

import org.jivesoftware.smack.util.StringUtils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.Employee.EmployeeSex;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.mainDataSync.MainDataEmployeeInterface;

public class WsSinopecEntity implements MainDataEmployeeInterface{

	private String account_uid;//应用账号标识
	private String uid;//用户账号
	private String cn;//姓名
	private String appFullName;//应用账号名称
	private String spemployeehrnumber;//HR 用工编号
	private String spgender;//性别 1:男 2:女
	private String employeenumber;//员工编号
	private String CorpemployeeNumber;//企业员工编码（按需可配）
	private String mail;//自设邮箱
	private String spentrystatus;//账号状态
	private String spnation;//民族
	private String c;//国家代码
	private String spupdatedate;//最后更新时间
	private String spemployeesubtype;//员工子类型
	private String employeetype;//HR 员工类型
	private String usertype;//HR 人员：person 非 HR 人员：spExternalPerson 临时用户：spTemporaryPerson 海外非 HR 用户：spForeignExternalPerson
	private String spcountry;//国籍
	private String telephonenumber;//工作电话
	private String workmail;//办公邮箱

	private String ou;//部门名称
	private String departmentnumber;//所属部门编码
	private String sporgnumber;//直属单位编码
	private String sporgnamepath;//机构名 path
	private String sporgcodepath;//机构 codePath

	private String spemployeelevel;//职位序列层级(1：管理序列 2：专业技术序列 3：技能操作序列)

	private String sppositionstatus;//岗位状态
	private String sppositionname;//岗位名称
	private String sppositionnumber;//岗位编号

	private String sptitlelevel;//主要职务级别
	private String sppluralitytitles;//兼任职务名称
	private String sptitlenumber;//职务编码
	private String sptitlecategory;//职务分类

	public String getAccount_uid() {
		return account_uid;
	}
	public void setAccount_uid(String account_uid) {
		this.account_uid = account_uid;
	}
	public String getUid() {
		return uid;
	}
	public void setUid(String uid) {
		this.uid = uid;
	}
	public String getCn() {
		return cn;
	}
	public void setCn(String cn) {
		this.cn = cn;
	}
	public String getAppFullName() {
		return cn;
	}
	public void setAppFullName(String appFullName) {
		this.appFullName = appFullName;
	}
	public String getSpemployeehrnumber() {
		return spemployeehrnumber;
	}
	public void setSpemployeehrnumber(String spemployeehrnumber) {
		this.spemployeehrnumber = spemployeehrnumber;
	}
	public String getSpgender() {
		return spgender;
	}
	public void setSpgender(String spgender) {
		this.spgender = spgender;
	}
	public String getEmployeenumber() {
		return employeenumber;
	}
	public void setEmployeenumber(String employeenumber) {
		this.employeenumber = employeenumber;
	}
	public String getCorpemployeeNumber() {
		return CorpemployeeNumber;
	}
	public void setCorpemployeeNumber(String corpemployeeNumber) {
		CorpemployeeNumber = corpemployeeNumber;
	}
	public String getMail() {
		return mail;
	}
	public void setMail(String mail) {
		this.mail = mail;
	}
	public String getSpentrystatus() {
		return spentrystatus;
	}
	public void setSpentrystatus(String spentrystatus) {
		this.spentrystatus = spentrystatus;
	}
	public String getSpnation() {
		return spnation;
	}
	public void setSpnation(String spnation) {
		this.spnation = spnation;
	}
	public String getC() {
		return c;
	}
	public void setC(String c) {
		this.c = c;
	}
	public String getSpupdatedate() {
		return spupdatedate;
	}
	public void setSpupdatedate(String spupdatedate) {
		this.spupdatedate = spupdatedate;
	}
	public String getSpemployeesubtype() {
		return spemployeesubtype;
	}
	public void setSpemployeesubtype(String spemployeesubtype) {
		this.spemployeesubtype = spemployeesubtype;
	}
	public String getEmployeetype() {
		return employeetype;
	}
	public void setEmployeetype(String employeetype) {
		this.employeetype = employeetype;
	}
	public String getUsertype() {
		return usertype;
	}
	public void setUsertype(String usertype) {
		this.usertype = usertype;
	}
	public String getSpcountry() {
		return spcountry;
	}
	public void setSpcountry(String spcountry) {
		this.spcountry = spcountry;
	}
	public String getTelephonenumber() {
		return telephonenumber;
	}
	public void setTelephonenumber(String telephonenumber) {
		this.telephonenumber = telephonenumber;
	}
	public String getWorkmail() {
		return workmail;
	}
	public void setWorkmail(String workmail) {
		this.workmail = workmail;
	}
	public String getOu() {
		return ou;
	}
	public void setOu(String ou) {
		this.ou = ou;
	}
	public String getDepartmentnumber() {
		return departmentnumber;
	}
	public void setDepartmentnumber(String departmentnumber) {
		this.departmentnumber = departmentnumber;
	}
	public String getSporgnumber() {
		return sporgnumber;
	}
	public void setSporgnumber(String sporgnumber) {
		this.sporgnumber = sporgnumber;
	}
	public String getSporgnamepath() {
		return sporgnamepath;
	}
	public void setSporgnamepath(String sporgnamepath) {
		this.sporgnamepath = sporgnamepath;
	}
	public String getSporgcodepath() {
		return sporgcodepath;
	}
	public void setSporgcodepath(String sporgcodepath) {
		this.sporgcodepath = sporgcodepath;
	}
	public String getSpemployeelevel() {
		return spemployeelevel;
	}
	public void setSpemployeelevel(String spemployeelevel) {
		this.spemployeelevel = spemployeelevel;
	}
	public String getSppositionstatus() {
		return sppositionstatus;
	}
	public void setSppositionstatus(String sppositionstatus) {
		this.sppositionstatus = sppositionstatus;
	}
	public String getSppositionname() {
		return sppositionname;
	}
	public void setSppositionname(String sppositionname) {
		this.sppositionname = sppositionname;
	}
	public String getSppositionnumber() {
		return sppositionnumber;
	}
	public void setSppositionnumber(String sppositionnumber) {
		this.sppositionnumber = sppositionnumber;
	}
	public String getSptitlelevel() {
		return sptitlelevel;
	}
	public void setSptitlelevel(String sptitlelevel) {
		this.sptitlelevel = sptitlelevel;
	}
	public String getSppluralitytitles() {
		return sppluralitytitles;
	}
	public void setSppluralitytitles(String sppluralitytitles) {
		this.sppluralitytitles = sppluralitytitles;
	}
	public String getSptitlenumber() {
		return sptitlenumber;
	}
	public void setSptitlenumber(String sptitlenumber) {
		this.sptitlenumber = sptitlenumber;
	}
	public String getSptitlecategory() {
		return sptitlecategory;
	}
	public void setSptitlecategory(String sptitlecategory) {
		this.sptitlecategory = sptitlecategory;
	}
	@Override
	public Employee createEmployee(Employee e) {

		if(e==null) {
			e=new Employee();
			e.setPassword(this.getAccount_uid());
		}

		e.setClerkcode(this.getUid());//每个用户唯一的编码
		
		e.setUserName(this.getAccount_uid());//每个用户唯一的编码
		
		e.setName(this.getAppFullName());

		e.setnSex(EmployeeSex.MAN);

		if(this.getSpgender()!=null && !this.getSpgender().equals("0")) {
			if(getSpgender().equals("1"))
				e.setnSex(EmployeeSex.MAN);
			else
				e.setnSex(EmployeeSex.WOMAN);
		}

		e.setPassword(this.getAccount_uid());

		e.setCode(this.getEmployeenumber());//用户编码,可能会有重复，后面会对编码进行重复性检测
		
		e.setClerkNumber(this.getUid());//记录用户uid，可能会有重复
		
		e.setOfficePhone(this.getTelephonenumber());

		e.setEmail(this.getMail());
		
		e.setnState( EmployeeState.WORK);

		e.setCreateTime(System.currentTimeMillis());

		return e;
	}
	@Override
	public String getCode() {
		// TODO Auto-generated method stub
		return this.uid;
	}
	@Override
	public String getDepartCode() {
		// TODO Auto-generated method stub
		return this.ou;
	}
	@Override
	public String getPostCode() {
		// TODO Auto-generated method stub
		return this.sppositionnumber;
	}
	@Override
	public Boolean get_status() {
		// TODO Auto-generated method stub
		return true;
	}

	public JSONArray geAllParentDepArr() {
		JSONArray arr= new JSONArray();
		String[] codeArr = this.getSporgcodepath()!= null ? this.getSporgcodepath().split("/") : new String[] {};
		String[] nameArr = this.getSporgnamepath()!= null ? this.getSporgnamepath().split("/") : new String[] {};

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
