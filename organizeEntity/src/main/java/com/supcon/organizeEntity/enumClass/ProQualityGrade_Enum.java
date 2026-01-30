package com.supcon.organizeEntity.enumClass;

import com.supcon.commonResource.LangHelper;

/**
 * 职业资格级别枚举
 * @author lijiaxin
 *
 */
public enum ProQualityGrade_Enum {

	superior_technician("x_0038"),    // 一级/高级技师
	technician("x_0039"),    // 二级/技师
	superior_technique("x_0040"),    // 三级/高级技能
	intermediate_technique("x_0041"),    // 四级/中级技能
	primary_technique("x_0042");    // 五级/初级技能
	
	private String state;
	
	ProQualityGrade_Enum(String state) {
		this.state = (state);
	}

	public String getState() {
		return LangHelper.getMessage(state);
	}

	public void setState(String state) {
		this.state = state;
	}
	
}
