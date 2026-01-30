package com.supcon.organizeEntity.mainDataSync.SAAS;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.Employee.EmployeeSex;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.mainDataSync.MainDataEmployeeInterface;

public class WsSaasEntity implements MainDataEmployeeInterface{

	private String userId;//用户ID
	private String name;//姓名
	private String entCode;//统一社会信用代码
	private String mobile;//手机号
	private String appList;//云培训编码
	
	//通过手机号来识别人员
	public String getUserId() {
		return mobile;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getEntCode() {
		return entCode;
	}
	public void setEntCode(String entCode) {
		this.entCode = entCode;
	}
	public String getMobile() {
		return mobile;
	}
	public void setMobile(String mobile) {
		this.mobile = mobile;
	}
	public String getAppList() {
		return appList;
	}
	public void setAppList(String appList) {
		this.appList = appList;
	}
	@Override
	public Employee createEmployee(Employee e) {

		if(e==null) {
			e=new Employee();
		}

		e.setClerkcode(this.getUserId());
		
		e.setUserName(this.getName());
		
		e.setName(this.getName());

		e.setnSex(EmployeeSex.MAN);

		e.setPassword(this.mobile);

//		e.setCode(null);
		
		e.setPhone(this.mobile);

		e.setnState( EmployeeState.WORK);

		e.setCreateTime(System.currentTimeMillis());
		
		e.setDeleted(false);
		
		e.setnState(EmployeeState.WORK);

		return e;
	}
	
	
	@Override
	public String getCode() {
		return null;
	}
	@Override
	public String getDepartCode() {
		return null;
	}
	@Override
	public String getPostCode() {
		return null;
	}
	@Override
	public Boolean get_status() {
		return true;
	}
	
	public  List<String> getAllCompanyCode(){
		List<String> codes= new ArrayList<String>();
		String[] codeArr = StringUtils.isNotBlank(this.getEntCode()) ? this.getEntCode().split(","): new String[] {}; 
		for(String code : codeArr) {
			if(StringUtils.isNotBlank(code)) {
				codes.add(code);
			}
		}
		return codes;
	}
	

}
