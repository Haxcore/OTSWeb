package com.supcon.organizeEntity.mainDataSync.HSGY;

import java.util.Date;

import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.mainDataSync.MainDataOrganizeInterface;

public class WsHSGYDepart extends Department implements MainDataOrganizeInterface{

    /**
     * 单位代码
     */
    private String code;
    /**
     * 单位全称
     */
    private String name;
    /**
     * 上级部门编码
     */
    private String fatherorgcode;
    /**
     * 所属业务单元编码
     */
    private String orgcode;
    
    public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}



	public String getName() {
		return name;
	}



	public void setName(String name) {
		this.name = name;
	}



	public String getFatherorgcode() {
		return fatherorgcode;
	}



	public void setFatherorgcode(String fatherorgcode) {
		this.fatherorgcode = fatherorgcode;
	}



	public String getOrgcode() {
		return orgcode;
	}



	public void setOrgcode(String orgcode) {
		this.orgcode = orgcode;
	}



	@Override
    public Department createDepartment(Department de) {
        
        if(de==null) {
            
            de=new Department();
        }
        
        de.setCode(this.code);
        
        de.setName(this.name);
        
        return de;
    }

	@Override
	public String getFatherCode() {
		//合盛业务逻辑，组织与部门分开，判断当前上级部门是否为空来进行判断
		if(fatherorgcode==null) {
			return orgcode;
		}
		return fatherorgcode;
	}

	private String uuid;
	@Override
	public String getUUID() {
		return uuid;
	}

	public void setUUID(String uuid) {
		this.uuid = uuid;
	}
    
}
