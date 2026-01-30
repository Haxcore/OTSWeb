package com.supcon.organizeEntity.mainDataSync.HSGY;

import java.util.Date;

import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.mainDataSync.MainDataOrganizeInterface;

public class WsHSGYOrgnize extends Department implements MainDataOrganizeInterface{

    /**
     * 单位代码
     */
    private String code;
    /**
     * 单位全称
     */
    private String name;
    /**
     * 上级组织编码
     */
    private String fatherorgcode;

    @Override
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
		
		return fatherorgcode;
	}

    
    
}
