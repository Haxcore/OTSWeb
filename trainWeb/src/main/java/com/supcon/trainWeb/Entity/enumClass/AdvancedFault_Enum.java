package com.supcon.trainWeb.Entity.enumClass;

import com.supcon.commonResource.LangHelper;

/**
 * @author chenzhuo
 * 高级故障故障类型
 */
public enum AdvancedFault_Enum {
	specific_fault("z_0523"),/*特定故障*/
	equipment_failure("z_0524"),/*设备故障*/
	instrument_failure("z_0525"),/*仪表故障*/
	boundary_abnormality("z_0526"),/*边界异常*/
	fault_set("z_0527"),/*故障集合*/
	controller_failure("z_0528")/*控制器故障*/;
	
    private String paperType;

    AdvancedFault_Enum(String paperType) {
        this.setpaperType(paperType);
    }
	
	public String getpaperType() {
		return LangHelper.getMessage(paperType);
	}

	public void setpaperType(String paperType) {
		this.paperType = paperType;
	}
}
