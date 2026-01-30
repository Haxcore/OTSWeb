package com.supcon.organizeEntity.mainDataSync.TPT;

import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.Employee.EmployeeSex;

public class RoleFeignResp {

    private String adminId;
    private String username;
    private String nickName;
	public String getAdminId() {
		return adminId;
	}
	public void setAdminId(String adminId) {
		this.adminId = adminId;
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public String getNickName() {
		return nickName;
	}
	public void setNickName(String nickName) {
		this.nickName = nickName;
	}
	public Employee  createEmployee(Employee e) {
		
		if(e==null) {
			e=new Employee();
		}
		e.setUserName(this.username);

		e.setName(this.nickName);

		e.setnSex(EmployeeSex.MAN);

		e.setPassword(this.username);

		e.setCode(this.adminId);

		e.setnState( EmployeeState.WORK);

		e.setCreateTime(System.currentTimeMillis());

		e.setDeleted(false);
		
		return e;

	}
    
    
    
    
}
