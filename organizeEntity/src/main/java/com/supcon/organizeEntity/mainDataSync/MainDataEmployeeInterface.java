package com.supcon.organizeEntity.mainDataSync;

import com.supcon.organizeEntity.Employee;

public interface MainDataEmployeeInterface {
	
    public String getCode();
    public String getDepartCode();
    public String getPostCode();
    public Boolean get_status();
	public Employee createEmployee(Employee e);
	public default String getUUID() {
		
		return "";
	}
}
