package com.supcon.organizeEntity.mainDataSync.YSY;

import java.util.Date;

import org.jivesoftware.smack.util.StringUtils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.mainDataSync.MainDataOrganizeInterface;

public class WsYSYDepart implements MainDataOrganizeInterface{

	private String companyId;//部门编码
	private String companyName;//部门名称
	private String parentId;//父级部门编码
	private String state;//部门状态，0：正常	1：禁用	-1：删除（仅实时推送时使用此状态）

	public String getCompanyId() {
		return companyId;
	}
	public void setCompanyId(String companyId) {
		this.companyId = companyId;
	}
	public String getCompanyName() {
		return companyName;
	}
	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}
	public String getParentId() {
		return parentId;
	}
	public void setParentId(String parentId) {
		this.parentId = parentId;
	}
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	
	public Department createDepartment(Department de) {

		if(de==null) {

			de=new Department();
		}

		de.setCode(this.getCompanyId());

		de.setName(this.getCompanyName());

		String nstate = this.getState();
		if(nstate != null ){
			if(nstate.equals("0")){
				de.setDeleted(false);
			}else  if(nstate.equals("1") || nstate.equals("-1")){
				de.setDeleted(true);
			}
		}

		return de;
	}
	@Override
	public String getName() {

		return this.getCompanyName();
	}
	@Override
	public String getFatherCode() {

		return this.getParentId();
	}
	@Override
	public String getCode() {
		return this.getCompanyId();
	}


}
