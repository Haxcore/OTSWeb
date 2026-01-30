package com.supcon.organizeEntity.mainDataSync.YSY;

import java.sql.Date;

import org.jivesoftware.smack.util.StringUtils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.Employee.EmployeeSex;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.mainDataSync.MainDataEmployeeInterface;

public class WsYSYEntity implements MainDataEmployeeInterface{

	private String userId;//用户Id，唯一标识用户
	private String username;//用户名
	private String realname;//姓名
	private String companyId;//所属机构
	private String state;//状态 0：正常 	1：离职	2：退休	3：禁用	-1：删除（仅实时推送时使用此状态）
	
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public String getRealname() {
		return realname;
	}
	public void setRealname(String realname) {
		this.realname = realname;
	}
	public String getCompanyId() {
		return companyId;
	}
	public void setCompanyId(String companyId) {
		this.companyId = companyId;
	}
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	
	@Override
	public Employee createEmployee(Employee e) {

		if(e==null) {
			e=new Employee();
			e.setPassword(this.getUsername());
			e.setUserName(this.getRealname());//同一用户名
 		}

		e.setClerkcode(this.getUserId());//每个用户唯一的编码
		
		e.setName(this.getRealname());

		e.setnSex(EmployeeSex.MAN);
		
		e.setCode(this.getUsername());//设置编码为用户名

		String nstate = this.getState();
		
		if(nstate != null ){
            if(nstate.equals("0")){
        		e.setnState( EmployeeState.WORK);
        		e.setDeleted(false);
            }	else  if(nstate.equals("1") || nstate.equals("2")){
        		e.setnState( EmployeeState.LEAVE);
        		e.setDeleted(false);
            }	else  if(nstate.equals("3") || nstate.equals("-1")){
        		e.setDeleted(true);
            }
		}
		
		e.setCreateTime(System.currentTimeMillis());

		return e;
	}
	
	@Override
	public String getCode() {
		return null;
	}
	@Override
	public String getDepartCode() {
		return this.getCompanyId();
	}
	@Override
	public String getPostCode() {
		return null;
	}
	@Override
	public Boolean get_status() {
		return true;
	}

}
