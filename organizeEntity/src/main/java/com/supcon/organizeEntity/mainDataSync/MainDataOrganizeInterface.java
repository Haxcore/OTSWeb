package com.supcon.organizeEntity.mainDataSync;

import com.supcon.organizeEntity.Department;

public interface MainDataOrganizeInterface {
	
	public String getCode();
	public String getName();
	public String getFatherCode();
	public Department createDepartment(Department depart);
	public default String getUUID() {
		
		return "";
	}
}
