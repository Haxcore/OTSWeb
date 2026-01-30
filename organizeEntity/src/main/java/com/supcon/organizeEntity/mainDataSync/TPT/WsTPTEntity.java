package com.supcon.organizeEntity.mainDataSync.TPT;

import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.Employee.EmployeeSex;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.mainDataSync.MainDataEmployeeInterface;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * TPT成员
 * "id": 126,
 * "username": "刘义淑",
 * "code": "刘义淑",
 * "nickName": "刘义淑",
 * "gender": 0,
 * "phone": "15900000101",
 * "email": "liusyi@supcon.com",
 * "status": 0,
 * "type": 1,
 * "icon": "",
 * "loginTime": "2024-09-04 13:26:17"
 */
public class WsTPTEntity implements MainDataEmployeeInterface{

	private String id;//用户ID
	private String username;//姓名
	private String code;//编码
	private String nickName;//别名
	private int gender;//性别
	private String phone;//电话
	private String email;//电话
	private String status;//电话
	private String type;//电话
	private String icon;//电话
	private String loginTime;//电话

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getNickName() {
		return nickName;
	}

	public void setNickName(String nickName) {
		this.nickName = nickName;
	}

	public int getGender() {
		return gender;
	}

	public void setGender(int gender) {
		this.gender = gender;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getIcon() {
		return icon;
	}

	public void setIcon(String icon) {
		this.icon = icon;
	}

	public String getLoginTime() {
		return loginTime;
	}

	public void setLoginTime(String loginTime) {
		this.loginTime = loginTime;
	}

	@Override
	public Employee createEmployee(Employee e) {

		if(e==null) {
			e=new Employee();
		}
		e.setUserName(this.username);
		
		e.setName(this.nickName);

		e.setnSex(EmployeeSex.MAN);

		e.setPassword(this.username);

		e.setCode(this.id);
		
		e.setPhone(this.phone);

		e.setnState( EmployeeState.WORK);

		e.setCreateTime(System.currentTimeMillis());
		
		e.setDeleted(false);
		
		return e;
	}
	
	
	@Override
	public String getCode() {
		return id;
	}
	@Override
	public String getDepartCode() {
		return "root";
	}
	@Override
	public String getPostCode() {
		return "root";
	}
	@Override
	public Boolean get_status() {
		return true;
	}
}
